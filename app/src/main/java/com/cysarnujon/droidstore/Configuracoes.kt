package com.cysarnujon.droidstore

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import java.io.File
import kotlin.concurrent.thread

// Módulo de configurações, na ordem da pesquisa das lojas:
// Atualizações → Downloads → Personalização → Fontes → Notificações → Backup → Sobre.
// Bloco só com o título; detalhe só dentro da opção aberta.

const val CODIGO_ESCOLHER_PASTA = 4102

fun MainActivity.prefBool(chave: String, padrao: Boolean): Boolean =
    getSharedPreferences("loja", Context.MODE_PRIVATE).getBoolean(chave, padrao)

fun MainActivity.salvarPrefBool(chave: String, valor: Boolean) {
    getSharedPreferences("loja", Context.MODE_PRIVATE).edit().putBoolean(chave, valor).apply()
}

fun MainActivity.itemConfiguracao(titulo: String, acao: () -> Unit): View {
    val cartao = LinearLayout(this)
    cartao.orientation = LinearLayout.HORIZONTAL
    cartao.gravity = Gravity.CENTER_VERTICAL
    cartao.background = fundoArredondado(superficie, 16)
    cartao.setPadding(dp(16), dp(15), dp(16), dp(15))
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lp.topMargin = dp(8)
    cartao.layoutParams = lp
    val rotulo = textoView(titulo, 16f, texto, true)
    rotulo.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    rotulo.maxLines = 1
    cartao.addView(rotulo)
    cartao.addView(textoView("›", 22f, textoFraco, true))
    cartao.setOnClickListener { acao() }
    return cartao
}

fun MainActivity.linhaInterruptor(titulo: String, chave: String, padrao: Boolean, aoMudar: () -> Unit = {}): View {
    val linha = LinearLayout(this)
    linha.orientation = LinearLayout.HORIZONTAL
    linha.gravity = Gravity.CENTER_VERTICAL
    linha.background = fundoArredondado(superficie, 14)
    linha.setPadding(dp(14), dp(10), dp(10), dp(10))
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lp.topMargin = dp(8)
    linha.layoutParams = lp
    val rotulo = textoView(titulo, 14.5f, texto)
    rotulo.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    linha.addView(rotulo)
    val ligado = prefBool(chave, padrao)
    val btn = botao(
        if (ligado) "Ligado" else "Desligado",
        if (ligado) verde else superficie2,
        if (ligado) android.graphics.Color.WHITE else texto
    )
    btn.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34))
    btn.setOnClickListener {
        salvarPrefBool(chave, !ligado)
        aoMudar()
    }
    linha.addView(btn)
    return linha
}

fun MainActivity.mostrarConfiguracoes() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Configurações", "configuracoes")
    coluna.addView(itemConfiguracao("Atualizações") { mostrarAtualizacoes() })
    coluna.addView(itemConfiguracao("Downloads") { mostrarConfigDownloads() })
    coluna.addView(itemConfiguracao("Personalização") { mostrarPersonalizacao() })
    coluna.addView(itemConfiguracao("Fontes") { mostrarFontes() })
    coluna.addView(itemConfiguracao("Notificações") { mostrarNotificacoes() })
    coluna.addView(itemConfiguracao("Backup") { mostrarBackup() })
    coluna.addView(itemConfiguracao("Sobre") { mostrarSobre() })
}

fun MainActivity.botaoVoltarConfiguracoes(): View {
    val voltar = botao("‹ Configurações", superficie, texto)
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36))
    lp.topMargin = dp(12)
    voltar.layoutParams = lp
    voltar.setOnClickListener { mostrarConfiguracoes() }
    val linha = LinearLayout(this)
    linha.addView(voltar)
    return linha
}

fun MainActivity.versaoAtual(): String =
    try { packageManager.getPackageInfo(packageName, 0).versionName ?: "1.4" } catch (e: Exception) { "1.4" }

fun MainActivity.estaNoWifi(): Boolean {
    return try {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val rede = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(rede) ?: return false
        capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    } catch (e: Exception) {
        false
    }
}

// ---------- Atualizações ----------

fun MainActivity.mostrarAtualizacoes() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Atualizações", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    val info = textoView("Versão instalada da DroidStore: ${versaoAtual()}", 15f, texto, true)
    info.setPadding(0, dp(18), 0, 0)
    coluna.addView(info)
    val status = textoView("Toque em verificar para procurar uma versão nova da loja no GitHub.", 13.5f, textoFraco)
    status.setPadding(0, dp(8), 0, 0)
    coluna.addView(status)
    val barra = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
    barra.max = 100
    barra.visibility = View.GONE
    val lpBarra = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lpBarra.topMargin = dp(12)
    barra.layoutParams = lpBarra
    coluna.addView(barra)
    val btnLoja = botao("Atualizar a DroidStore", destaque)
    val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44))
    lpBtn.topMargin = dp(14)
    btnLoja.layoutParams = lpBtn
    coluna.addView(btnLoja)
    btnLoja.setOnClickListener {
        val loja = catalogoBase().first { it.repo == "DroidStore" }
        btnLoja.isEnabled = false
        status.text = "Procurando versão nova…"
        thread {
            val release = buscarRelease("DroidStore")
            runOnUiThread {
                btnLoja.isEnabled = true
                when {
                    release?.apkUrl == null -> status.text = "Nenhuma versão nova publicada ainda."
                    release.tag.removePrefix("v") == versaoAtual() ->
                        status.text = "Você já está na versão mais recente (${versaoAtual()})."
                    else -> {
                        status.text = "Versão ${release.tag} disponível. Baixando…"
                        baixarEInstalar(loja, btnLoja, status, barra, release)
                    }
                }
            }
        }
    }

    val btnApps = botao("Verificar atualizações dos aplicativos", superficie2, texto)
    val lpApps = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44))
    lpApps.topMargin = dp(8)
    btnApps.layoutParams = lpApps
    coluna.addView(btnApps)
    val resultadoApps = textoView("", 13.5f, textoFraco)
    resultadoApps.setPadding(0, dp(10), 0, 0)
    resultadoApps.setLineSpacing(0f, 1.3f)
    coluna.addView(resultadoApps)
    btnApps.setOnClickListener {
        btnApps.isEnabled = false
        resultadoApps.text = "Consultando as releases dos aplicativos instalados…"
        thread {
            val linhas = mutableListOf<String>()
            for (app in catalogo().filter { !it.ehLocal && instalado(it) }) {
                val release = buscarRelease(app.repo) ?: continue
                val instalada = versaoInstalada(app) ?: continue
                if (release.tag.removePrefix("v") != instalada) {
                    linhas.add("${app.nome}: instalada $instalada, na loja ${release.tag}")
                }
            }
            runOnUiThread {
                btnApps.isEnabled = true
                resultadoApps.text = if (linhas.isEmpty())
                    "Nenhum aplicativo instalado com atualização esperando."
                else linhas.joinToString("\n")
            }
        }
    }

    coluna.addView(rotuloSecao("Automático"))
    coluna.addView(linhaInterruptor("Verificar atualizações automaticamente", "auto_verificar", true) {
        mostrarAtualizacoes()
    })
    coluna.addView(linhaInterruptor("Só no Wi-Fi", "auto_so_wifi", false) {
        mostrarAtualizacoes()
    })
    coluna.addView(linhaInterruptor("Avisar quando tiver atualização", "auto_avisar", true) {
        mostrarAtualizacoes()
    })
}

// Compatibilidade: nome antigo usado na verificação silenciosa.
fun MainActivity.mostrarAtualizacao() = mostrarAtualizacoes()

fun MainActivity.verificarAtualizacaoSilenciosa() {
    if (!prefBool("auto_verificar", true)) return
    if (prefBool("auto_so_wifi", false) && !estaNoWifi()) return
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val agora = System.currentTimeMillis()
    if (agora - prefs.getLong("ultimaVerificacao", 0L) < 24L * 60 * 60 * 1000) return
    prefs.edit().putLong("ultimaVerificacao", agora).apply()
    thread {
        val release = buscarRelease("DroidStore")
        if (release?.apkUrl != null && release.tag.removePrefix("v") != versaoAtual()) {
            runOnUiThread {
                if (!prefBool("auto_avisar", true)) return@runOnUiThread
                if (prefBool("notif_atualizacao", false)) {
                    notificar("Atualização disponível", "DroidStore ${release.tag} está disponível.")
                } else {
                    android.app.AlertDialog.Builder(this)
                        .setTitle("Versão nova da DroidStore")
                        .setMessage("A versão ${release.tag} está disponível. Atualizar por dentro do aplicativo?")
                        .setPositiveButton("Atualizar") { _, _ -> mostrarAtualizacoes() }
                        .setNegativeButton("Depois", null)
                        .show()
                }
            }
        }
    }
}

// ---------- Downloads ----------

fun MainActivity.mostrarConfigDownloads() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Downloads", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())

    coluna.addView(rotuloSecao("Gerenciador de downloads"))
    val lista = downloadsRegistrados()
    if (lista.isEmpty()) coluna.addView(textoVazio("Nenhum download feito pela loja ainda."))
    for (registro in lista) {
        val cartao = cartaoDownload(registro)
        cartao.setOnClickListener(null)
        coluna.addView(cartao)
    }
    if (lista.isNotEmpty()) {
        val btnLimpar = botao("Limpar lista", superficie2, texto)
        btnLimpar.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)
        ).apply { topMargin = dp(6) }
        btnLimpar.setOnClickListener {
            getSharedPreferences("loja", Context.MODE_PRIVATE).edit().remove("downloads").apply()
            mostrarConfigDownloads()
        }
        coluna.addView(btnLimpar)
    }

    coluna.addView(rotuloSecao("Pasta de destino"))
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val pastaNome = prefs.getString("pasta_destino_nome", null)
    coluna.addView(
        textoVazio(
            if (pastaNome == null)
                "Sem pasta escolhida: o APK baixa para a loja e abre a instalação."
            else "Cópia do APK baixado também vai para: $pastaNome"
        )
    )
    val linhaPasta = LinearLayout(this)
    linhaPasta.orientation = LinearLayout.HORIZONTAL
    val btnPasta = botao("Escolher pasta", destaque)
    btnPasta.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)
    ).apply { rightMargin = dp(8) }
    btnPasta.setOnClickListener { escolherPastaDestino() }
    linhaPasta.addView(btnPasta)
    if (pastaNome != null) {
        val btnSemPasta = botao("Usar só a loja", superficie2, texto)
        btnSemPasta.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38))
        btnSemPasta.setOnClickListener {
            prefs.edit().remove("pasta_destino_uri").remove("pasta_destino_nome").apply()
            mostrarConfigDownloads()
        }
        linhaPasta.addView(btnSemPasta)
    }
    coluna.addView(linhaPasta)

    coluna.addView(rotuloSecao("Depois de instalar"))
    coluna.addView(
        linhaInterruptor("Apagar o APK baixado depois de abrir a instalação", "apagar_apk", false) {
            mostrarConfigDownloads()
        }
    )
    coluna.addView(
        textoVazio("Apaga só o arquivo baixado da release. APK enviado pelo botão + continua guardado na loja.")
    )

    coluna.addView(rotuloSecao("Armazenamento"))
    val livre = try {
        val stat = StatFs(filesDir.absolutePath)
        stat.availableBlocksLong * stat.blockSizeLong
    } catch (e: Exception) { 0L }
    coluna.addView(textoVazio("Espaço livre no aparelho: ${formatarTamanho(livre)}"))
    val cacheBytes = tamanhoPasta(File(cacheDir, "apks")) + tamanhoPasta(File(filesDir, "icones"))
    coluna.addView(textoVazio("Cache da loja (APKs baixados e ícones): ${formatarTamanho(cacheBytes)}"))
    val btnCache = botao("Limpar cache", superficie2, texto)
    btnCache.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38))
    btnCache.setOnClickListener {
        File(cacheDir, "apks").deleteRecursively()
        File(filesDir, "icones").deleteRecursively()
        mostrarConfigDownloads()
    }
    coluna.addView(btnCache)
}

fun tamanhoPasta(pasta: File): Long {
    if (!pasta.exists()) return 0
    return pasta.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}

fun MainActivity.escolherPastaDestino() {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
    try {
        startActivityForResult(intent, CODIGO_ESCOLHER_PASTA)
    } catch (e: Exception) {
        android.widget.Toast.makeText(this, "Não consegui abrir o seletor de pasta.", android.widget.Toast.LENGTH_SHORT).show()
    }
}

fun MainActivity.processarPastaEscolhida(uri: Uri) {
    try {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
    } catch (e: Exception) { }
    val nome = uri.lastPathSegment?.substringAfterLast(":")?.ifEmpty { "Pasta escolhida" } ?: "Pasta escolhida"
    getSharedPreferences("loja", Context.MODE_PRIVATE).edit()
        .putString("pasta_destino_uri", uri.toString())
        .putString("pasta_destino_nome", nome)
        .apply()
    mostrarConfigDownloads()
}

// ---------- Personalização ----------

fun MainActivity.opcaoEscolha(rotulo: String, selecionada: Boolean, acao: () -> Unit): View {
    val b = botao(
        (if (selecionada) "● " else "○ ") + rotulo,
        if (selecionada) destaque else superficie,
        if (selecionada) android.graphics.Color.WHITE else texto
    )
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44))
    lp.topMargin = dp(8)
    b.layoutParams = lp
    b.gravity = Gravity.CENTER_VERTICAL or Gravity.START
    b.setPadding(dp(16), 0, dp(16), 0)
    b.setOnClickListener { acao() }
    return b
}

fun MainActivity.mostrarPersonalizacao() {
    emDetalhe = false
    telaAtual = "personalizacao"
    val coluna = telaSimples("Personalização", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    coluna.addView(rotuloSecao("Tema"))
    val temas = listOf(
        "branco" to "Branco", "escuro" to "Escuro", "automatico" to "Automático (segue o aparelho)"
    )
    for ((valor, rotulo) in temas) {
        coluna.addView(opcaoEscolha(rotulo, temaAtual == valor) {
            getSharedPreferences("loja", Context.MODE_PRIVATE).edit().putString("tema", valor).apply()
            aplicarAparencia()
        })
    }
    coluna.addView(rotuloSecao("Fonte"))
    val fontes = listOf(
        "bricolage" to "Bricolage Grotesque", "padrao" to "Padrão do aparelho"
    )
    for ((valor, rotulo) in fontes) {
        coluna.addView(opcaoEscolha(rotulo, fonteAtual == valor) {
            getSharedPreferences("loja", Context.MODE_PRIVATE).edit().putString("fonte", valor).apply()
            aplicarAparencia()
        })
    }
    val previa = textoView("Prévia: DroidStore — Descubra o melhor do Android", 16f, texto, true)
    previa.setPadding(0, dp(20), 0, 0)
    coluna.addView(previa)
}

// ---------- Fontes ----------

fun MainActivity.mostrarFontes() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Fontes", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    coluna.addView(rotuloSecao("Repositórios do GitHub"))
    coluna.addView(
        linhaInterruptor("Fonte padrão: repositórios do Fernando (Cysarnujon)", "fonte_cysarnujon", true) {
            mostrarFontes()
        }
    )
    coluna.addView(
        textoVazio("Desligando, os aplicativos da fonte padrão somem da vitrine. Os que você adicionou continuam.")
    )
    val donosAdicionados = appsAdicionados()
        .filter { !it.ehLocal && it.repo.contains("/") }
        .map { it.repo.substringBefore("/") }
        .distinct()
    if (donosAdicionados.isNotEmpty()) {
        coluna.addView(textoVazio("Outras fontes adicionadas: ${donosAdicionados.joinToString(", ")}"))
    }
    val btnAdicionar = botao("Adicionar aplicativo", destaque)
    btnAdicionar.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)
    ).apply { topMargin = dp(8) }
    btnAdicionar.setOnClickListener { dialogoAdicionarEscolha() }
    coluna.addView(btnAdicionar)

    coluna.addView(rotuloSecao("APKs enviados pelo botão +"))
    val enviados = appsAdicionados().filter { it.ehLocal }
    if (enviados.isEmpty()) {
        coluna.addView(textoVazio("Nenhum APK enviado do aparelho ainda."))
    }
    for (app in enviados) coluna.addView(linhaApp(app))
}

// ---------- Notificações ----------

fun MainActivity.mostrarNotificacoes() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Notificações", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    coluna.addView(textoVazio("Avisos separados por tipo, como nas lojas de referência."))
    fun interruptorNotificacao(titulo: String, chave: String): View =
        linhaInterruptor(titulo, chave, false) {
            if (prefBool(chave, false)) pedirPermissaoNotificacao()
            mostrarNotificacoes()
        }
    coluna.addView(interruptorNotificacao("Atualização disponível", "notif_atualizacao"))
    coluna.addView(interruptorNotificacao("Download concluído", "notif_download"))
    coluna.addView(interruptorNotificacao("Erro no download", "notif_erro"))
}

fun MainActivity.pedirPermissaoNotificacao() {
    if (Build.VERSION.SDK_INT >= 33) {
        try {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 4103)
        } catch (e: Exception) { }
    }
}

fun MainActivity.notificar(titulo: String, mensagem: String) {
    try {
        val gerente = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            gerente.createNotificationChannel(
                NotificationChannel("droidstore", "DroidStore", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val notificacao = android.app.Notification.Builder(this, "droidstore")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(titulo)
            .setContentText(mensagem)
            .setAutoCancel(true)
            .build()
        gerente.notify((System.currentTimeMillis() % 100000).toInt(), notificacao)
    } catch (e: Exception) { }
}

// ---------- Sobre ----------

fun MainActivity.mostrarSobre() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Sobre", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    val info = textoView(
        "DroidStore\nVersão instalada: ${versaoAtual()}\n\n" +
            "Os aplicativos do Fernando num lugar só, com instalação e atualização pelo GitHub.\n\n" +
            "Categorias no padrão da Play Store, do F-Droid e do TapTap. " +
            "Avaliações e comentários ficam neste aparelho.",
        15f, texto
    )
    info.setPadding(0, dp(18), 0, 0)
    info.setLineSpacing(0f, 1.3f)
    coluna.addView(info)
    val btnAtualizar = botao("Atualizar a DroidStore", destaque)
    btnAtualizar.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)
    ).apply { topMargin = dp(18) }
    btnAtualizar.setOnClickListener { mostrarAtualizacoes() }
    coluna.addView(btnAtualizar)
    val btnCodigo = botao("Código no GitHub", superficie2, texto)
    btnCodigo.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)
    ).apply { topMargin = dp(8) }
    btnCodigo.setOnClickListener {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Cysarnujon/DroidStore")))
    }
    coluna.addView(btnCodigo)
    val licenca = textoView(
        "Licença: sem licença declarada no repositório. Código aberto para ver no GitHub.",
        13f, textoFraco
    )
    licenca.setPadding(0, dp(16), 0, 0)
    coluna.addView(licenca)
}
