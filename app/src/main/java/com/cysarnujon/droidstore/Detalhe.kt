package com.cysarnujon.droidstore

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

// Módulo da página do aplicativo: capturas, descrição, novidades, tamanho,
// downloads, versões antigas, permissões, licença, código aberto e
// avaliações/comentários deste aparelho.

fun MainActivity.abrirApp(app: AppDroidStore) {
    val pacote = app.pacote ?: return
    val intent = packageManager.getLaunchIntentForPackage(pacote)
    if (intent != null) startActivity(intent)
    else Toast.makeText(this, "Não consegui abrir o ${app.nome}.", Toast.LENGTH_SHORT).show()
}

private fun MainActivity.celulaInfo(rotulo: String, valor: String): View {
    val bloco = LinearLayout(this)
    bloco.orientation = LinearLayout.VERTICAL
    bloco.gravity = Gravity.CENTER_HORIZONTAL
    bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    val v = textoView(valor, 14f, texto, true)
    v.gravity = Gravity.CENTER
    v.maxLines = 1
    bloco.addView(v)
    val r = textoView(rotulo, 11.5f, textoFraco)
    r.gravity = Gravity.CENTER
    r.maxLines = 1
    bloco.addView(r)
    return bloco
}

fun MainActivity.mostrarDetalhe(app: AppDroidStore) {
    emDetalhe = true
    telaAtual = "detalhe"
    raiz.removeAllViews()
    val rolagem = ScrollView(this)
    val coluna = LinearLayout(this)
    coluna.orientation = LinearLayout.VERTICAL
    coluna.setPadding(dp(16), dp(14), dp(16), dp(28))
    rolagem.addView(coluna)

    val voltar = botao("‹ Voltar", superficie, texto)
    voltar.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34))
    voltar.setOnClickListener { mostrarInicio() }
    val linhaVoltar = LinearLayout(this)
    linhaVoltar.addView(voltar)
    coluna.addView(linhaVoltar)

    val topo = LinearLayout(this)
    topo.orientation = LinearLayout.HORIZONTAL
    topo.gravity = Gravity.CENTER_VERTICAL
    topo.setPadding(0, dp(18), 0, 0)
    topo.addView(iconeApp(app, 76))
    val bloco = LinearLayout(this)
    bloco.orientation = LinearLayout.VERTICAL
    bloco.setPadding(dp(16), 0, 0, 0)
    bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    bloco.addView(textoView(app.nome, 23f, texto, true))
    bloco.addView(textoView("Fernando", 13.5f, textoFraco))
    val caminho = if (app.subcategoria.isEmpty()) app.categoria else "${app.categoria} › ${app.subcategoria}"
    bloco.addView(textoView(caminho, 13.5f, verde))
    val versao = versaoInstalada(app)
    if (versao != null) {
        val v = textoView("Instalado · versão $versao", 12.5f, verde)
        v.setPadding(0, dp(3), 0, 0)
        bloco.addView(v)
    }
    topo.addView(bloco)
    coluna.addView(topo)

    // Linha de informações reais (preenchida com os dados do GitHub)
    val linhaInfo = LinearLayout(this)
    linhaInfo.orientation = LinearLayout.HORIZONTAL
    linhaInfo.background = fundoArredondado(superficie, 16)
    linhaInfo.setPadding(dp(8), dp(12), dp(8), dp(12))
    val lpInfo = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lpInfo.topMargin = dp(18)
    linhaInfo.layoutParams = lpInfo
    val notaLocal = avaliacaoLocal(app)
    linhaInfo.addView(celulaInfo("Sua nota", if (notaLocal > 0) "$notaLocal ★" else "—"))
    val celulaDownloads = celulaInfo("Downloads", "…")
    val celulaTamanho = celulaInfo("Tamanho", "…")
    val celulaVersao = celulaInfo("Versão", app.versaoLocal?.ifEmpty { "…" } ?: "…")
    linhaInfo.addView(celulaDownloads)
    linhaInfo.addView(celulaTamanho)
    linhaInfo.addView(celulaVersao)
    coluna.addView(linhaInfo)
    fun atualizarCelula(celula: View, valor: String) {
        ((celula as LinearLayout).getChildAt(0) as android.widget.TextView).text = valor
    }

    val btnPrincipal = botao(
        when {
            app.ehLocal -> "Instalar APK"
            instalado(app) -> "Atualizar"
            else -> "Instalar"
        }, destaque
    )
    val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44))
    lpBtn.topMargin = dp(16)
    btnPrincipal.layoutParams = lpBtn
    coluna.addView(btnPrincipal)

    val status = textoView("", 13.5f, textoFraco)
    status.setPadding(0, dp(8), 0, 0)
    coluna.addView(status)
    val barra = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
    barra.max = 100
    barra.visibility = View.GONE
    val lpBarra = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lpBarra.topMargin = dp(6)
    barra.layoutParams = lpBarra
    coluna.addView(barra)

    if (instalado(app)) {
        val btnAbrir = botao("Abrir aplicativo", superficie2, texto)
        val lpAbrir = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40))
        lpAbrir.topMargin = dp(8)
        btnAbrir.layoutParams = lpAbrir
        btnAbrir.setOnClickListener { abrirApp(app) }
        coluna.addView(btnAbrir)
    }
    btnPrincipal.setOnClickListener { baixarEInstalar(app, btnPrincipal, status, barra) }

    // Capturas de tela do README do repositório
    coluna.addView(rotuloSecao("Capturas de tela"))
    val faixaCapturas = HorizontalScrollView(this)
    faixaCapturas.isHorizontalScrollBarEnabled = false
    val linhaCapturas = LinearLayout(this)
    linhaCapturas.orientation = LinearLayout.HORIZONTAL
    faixaCapturas.addView(linhaCapturas)
    coluna.addView(faixaCapturas)
    val avisoCapturas = textoVazio(
        if (app.ehLocal) "APK enviado do aparelho: sem capturas no repositório."
        else "Procurando capturas no repositório…"
    )
    coluna.addView(avisoCapturas)

    coluna.addView(rotuloSecao("Sobre este aplicativo"))
    val desc = textoView(app.descricao, 14.5f, texto)
    desc.setLineSpacing(0f, 1.25f)
    coluna.addView(desc)
    val selos = LinearLayout(this)
    selos.orientation = LinearLayout.HORIZONTAL
    selos.setPadding(0, dp(12), 0, 0)
    for (selo in listOf(app.tipo, "Código aberto", app.categoria)) {
        val t = textoView(selo, 12f, verde, true)
        t.background = fundoArredondado(superficie, 999)
        t.setPadding(dp(10), dp(4), dp(10), dp(4))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.rightMargin = dp(8)
        t.layoutParams = lp
        selos.addView(t)
    }
    coluna.addView(selos)

    // Novidades da versão mais recente
    coluna.addView(rotuloSecao("Novidades"))
    val novidades = textoView(
        if (app.ehLocal) "Versão enviada do aparelho${app.versaoLocal?.let { ": $it" } ?: ""}."
        else "Consultando a release mais recente…",
        14f, textoFraco
    )
    novidades.setLineSpacing(0f, 1.25f)
    coluna.addView(novidades)

    // Permissões e licença
    coluna.addView(rotuloSecao("Permissões"))
    val permissoes = textoView("Consultando…", 13.5f, textoFraco)
    permissoes.setLineSpacing(0f, 1.3f)
    coluna.addView(permissoes)

    coluna.addView(rotuloSecao("Código aberto"))
    val codigo = textoView(
        if (app.ehLocal) "APK guardado neste aparelho, sem repositório."
        else "Repositório: ${repoRef(app.repo)}\nConsultando licença…",
        13.5f, textoFraco
    )
    codigo.setLineSpacing(0f, 1.3f)
    coluna.addView(codigo)
    if (!app.ehLocal) {
        val btnGitHub = botao("Ver no GitHub", superficie2, texto)
        val lpGh = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38))
        lpGh.topMargin = dp(12)
        btnGitHub.layoutParams = lpGh
        btnGitHub.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${repoRef(app.repo)}")))
        }
        coluna.addView(btnGitHub)
    }

    // Versões antigas (releases publicadas)
    val tituloVersoes = rotuloSecao("Versões")
    coluna.addView(tituloVersoes)
    val listaVersoes = LinearLayout(this)
    listaVersoes.orientation = LinearLayout.VERTICAL
    coluna.addView(listaVersoes)
    if (app.ehLocal) {
        listaVersoes.addView(textoVazio("Só a versão enviada do aparelho${app.versaoLocal?.let { " ($it)" } ?: ""}."))
    } else {
        listaVersoes.addView(textoVazio("Consultando versões publicadas…"))
    }

    // Avaliação e comentários deste aparelho
    coluna.addView(rotuloSecao("Avaliações e comentários"))
    coluna.addView(textoVazio("Ficam salvos neste aparelho, sem servidor."))
    val linhaEstrelas = LinearLayout(this)
    linhaEstrelas.orientation = LinearLayout.HORIZONTAL
    linhaEstrelas.gravity = Gravity.CENTER_VERTICAL
    fun desenharEstrelas() {
        linhaEstrelas.removeAllViews()
        val nota = avaliacaoLocal(app)
        for (i in 1..5) {
            val estrela = iconeVetor("estrela", if (i <= nota) Color.parseColor("#F5B301") else textoFraco, 30)
            val lp = LinearLayout.LayoutParams(dp(36), dp(36))
            estrela.layoutParams = lp
            estrela.setPadding(dp(3), dp(3), dp(3), dp(3))
            estrela.setOnClickListener {
                salvarAvaliacaoLocal(app, i)
                desenharEstrelas()
                atualizarCelula(linhaInfo.getChildAt(0), "$i ★")
            }
            linhaEstrelas.addView(estrela)
        }
        val rotulo = textoView(
            if (avaliacaoLocal(app) > 0) "Sua nota: ${avaliacaoLocal(app)} de 5" else "Toque para avaliar",
            13f, textoFraco
        )
        rotulo.setPadding(dp(10), 0, 0, 0)
        linhaEstrelas.addView(rotulo)
    }
    desenharEstrelas()
    coluna.addView(linhaEstrelas)

    val campoComentario = EditText(this)
    campoComentario.hint = "Escreva um comentário…"
    campoComentario.setHintTextColor(textoFraco)
    campoComentario.setTextColor(texto)
    campoComentario.textSize = 14f
    campoComentario.typeface = fonte(false)
    campoComentario.background = fundoArredondado(superficie, 14)
    campoComentario.setPadding(dp(14), dp(10), dp(14), dp(10))
    val lpCampo = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lpCampo.topMargin = dp(12)
    campoComentario.layoutParams = lpCampo
    coluna.addView(campoComentario)
    val btnComentar = botao("Comentar", destaque)
    val lpComentar = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36))
    lpComentar.topMargin = dp(8)
    btnComentar.layoutParams = lpComentar
    coluna.addView(btnComentar)
    val listaComentarios = LinearLayout(this)
    listaComentarios.orientation = LinearLayout.VERTICAL
    coluna.addView(listaComentarios)
    fun desenharComentarios() {
        listaComentarios.removeAllViews()
        val meus = comentariosLocais().filter { it.repo == app.repo }
        if (meus.isEmpty()) {
            listaComentarios.addView(textoVazio("Nenhum comentário ainda."))
        }
        for (c in meus) listaComentarios.addView(cartaoComentario(c))
    }
    desenharComentarios()
    btnComentar.setOnClickListener {
        val textoComentario = campoComentario.text.toString().trim()
        if (textoComentario.isEmpty()) return@setOnClickListener
        salvarComentarioLocal(app, textoComentario)
        campoComentario.setText("")
        desenharComentarios()
    }

    if (app.adicionado) {
        val btnRemover = botao("Remover da loja", superficie2, Color.parseColor("#F87171"))
        val lpRem = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38))
        lpRem.topMargin = dp(20)
        btnRemover.layoutParams = lpRem
        btnRemover.setOnClickListener {
            removerAdicionado(app)
            Toast.makeText(this, "${app.nome} removido da loja.", Toast.LENGTH_SHORT).show()
            mostrarInicio()
        }
        coluna.addView(btnRemover)
    }

    raiz.addView(estrutura(rolagem, "inicio"))

    if (!app.ehLocal) {
        thread {
            val releases = buscarReleases(app.repo)
            val ultima = releases.firstOrNull()
            val repoInfo = buscarRepoInfo(app.repo)
            val capturas = buscarCapturas(app.repo)
            val permissoesRepo = permissoesDoAparelho(app) ?: buscarPermissoesDoRepo(app.repo)
            runOnUiThread {
                if (telaAtual != "detalhe") return@runOnUiThread
                atualizarCelula(celulaDownloads, if (ultima == null) "—" else "${releases.sumOf { it.downloads }}")
                atualizarCelula(celulaTamanho, ultima?.let { formatarTamanho(it.tamanhoBytes) }?.ifEmpty { "—" } ?: "—")
                atualizarCelula(celulaVersao, ultima?.tag ?: "—")
                novidades.text = when {
                    ultima == null -> "Nenhuma release publicada ainda."
                    ultima.novidades.isNotEmpty() ->
                        "${ultima.tag}${if (ultima.publicadaEm.isNotEmpty()) " · ${ultima.publicadaEm}" else ""}\n${ultima.novidades}"
                    else -> "${ultima.tag}${if (ultima.publicadaEm.isNotEmpty()) " · ${ultima.publicadaEm}" else ""}\nSem texto de novidades nesta release."
                }
                permissoes.text = if (permissoesRepo.isEmpty())
                    "Nenhuma permissão declarada encontrada."
                else permissoesRepo.joinToString("\n") { "• $it" }
                codigo.text = buildString {
                    append("Repositório: ${repoRef(app.repo)}")
                    repoInfo?.linguagem?.let { append("\nLinguagem: $it") }
                    append("\nLicença: ${repoInfo?.licenca ?: "sem licença declarada no GitHub"}")
                    repoInfo?.atualizadoEm?.takeIf { it.isNotEmpty() }?.let { append("\nAtualizado em: $it") }
                }
                listaVersoes.removeAllViews()
                if (releases.isEmpty()) {
                    listaVersoes.addView(textoVazio("Nenhuma versão publicada em release ainda."))
                }
                for ((indice, release) in releases.withIndex()) {
                    listaVersoes.addView(linhaVersao(app, release, indice == 0, btnPrincipal, status, barra))
                }
                if (capturas.isEmpty()) {
                    avisoCapturas.text = "Sem capturas no README do repositório ainda."
                } else {
                    avisoCapturas.visibility = View.GONE
                    for (url in capturas) {
                        val imagem = ImageView(this)
                        imagem.background = fundoArredondado(superficie, 14)
                        imagem.scaleType = ImageView.ScaleType.CENTER_CROP
                        val lp = LinearLayout.LayoutParams(dp(150), dp(270))
                        lp.rightMargin = dp(10)
                        imagem.layoutParams = lp
                        linhaCapturas.addView(imagem)
                        carregarImagem(url, imagem)
                    }
                }
            }
        }
    } else {
        val doAparelho = permissoesDoAparelho(app)
        permissoes.text = if (doAparelho.isNullOrEmpty()) "Nenhuma permissão declarada encontrada."
        else doAparelho.joinToString("\n") { "• $it" }
        atualizarCelula(celulaDownloads, "—")
        atualizarCelula(
            celulaTamanho,
            app.caminhoApk?.let { formatarTamanho(java.io.File(it).length()) }?.ifEmpty { "—" } ?: "—"
        )
    }
}

fun MainActivity.permissoesDoAparelho(app: AppDroidStore): List<String>? {
    val pacote = app.pacote ?: return null
    return try {
        val info = packageManager.getPackageInfo(pacote, android.content.pm.PackageManager.GET_PERMISSIONS)
        info.requestedPermissions?.map { it.substringAfterLast(".") }?.distinct()
    } catch (e: Exception) {
        null
    }
}

fun MainActivity.linhaVersao(
    app: AppDroidStore, release: ReleaseInfo, ehUltima: Boolean,
    btnPrincipal: android.widget.Button, status: android.widget.TextView, barra: ProgressBar
): View {
    val linha = LinearLayout(this)
    linha.orientation = LinearLayout.HORIZONTAL
    linha.gravity = Gravity.CENTER_VERTICAL
    linha.background = fundoArredondado(superficie, 14)
    linha.setPadding(dp(14), dp(10), dp(10), dp(10))
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lp.bottomMargin = dp(8)
    linha.layoutParams = lp
    val bloco = LinearLayout(this)
    bloco.orientation = LinearLayout.VERTICAL
    bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    bloco.addView(textoView(release.tag + if (ehUltima) " · mais recente" else " · versão antiga", 14.5f, texto, true))
    val detalhes = listOf(
        release.publicadaEm,
        formatarTamanho(release.tamanhoBytes),
        if (release.downloads > 0) "${release.downloads} downloads" else ""
    ).filter { it.isNotEmpty() }.joinToString(" · ")
    if (detalhes.isNotEmpty()) bloco.addView(textoView(detalhes, 12f, textoFraco))
    linha.addView(bloco)
    if (release.apkUrl != null) {
        val btn = botao("Instalar", if (ehUltima) destaque else superficie2,
            if (ehUltima) Color.WHITE else texto)
        btn.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34))
        btn.setOnClickListener { baixarEInstalar(app, btnPrincipal, status, barra, release) }
        linha.addView(btn)
    } else {
        linha.addView(textoView("sem APK", 12f, textoFraco))
    }
    return linha
}

fun MainActivity.cartaoComentario(comentario: ComentarioLocal): View {
    val cartao = LinearLayout(this)
    cartao.orientation = LinearLayout.VERTICAL
    cartao.background = fundoArredondado(superficie, 14)
    cartao.setPadding(dp(14), dp(11), dp(14), dp(11))
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lp.topMargin = dp(8)
    cartao.layoutParams = lp
    val cabecalho = if (comentario.nota > 0) "${comentario.appNome} · ${comentario.nota} ★" else comentario.appNome
    cartao.addView(textoView(cabecalho, 13f, verde, true))
    val corpo = textoView(comentario.texto, 14f, texto)
    corpo.setPadding(0, dp(3), 0, 0)
    cartao.addView(corpo)
    return cartao
}

fun MainActivity.carregarImagem(url: String, destino: ImageView) {
    thread {
        var conexao: HttpURLConnection? = null
        try {
            conexao = URL(url).openConnection() as HttpURLConnection
            conexao.setRequestProperty("User-Agent", "DroidStore-Fernando")
            conexao.connectTimeout = 10000
            conexao.readTimeout = 10000
            if (conexao.responseCode == 200) {
                val bmp = BitmapFactory.decodeStream(conexao.inputStream)
                if (bmp != null) runOnUiThread { destino.setImageBitmap(bmp) }
            }
        } catch (e: Exception) {
        } finally {
            conexao?.disconnect()
        }
    }
}
