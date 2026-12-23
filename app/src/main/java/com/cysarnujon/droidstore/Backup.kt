package com.cysarnujon.droidstore

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.concurrent.thread

// Módulo de backup: exporta/importa os dados da loja num arquivo .zip
// (backup.json + APKs). Entram favoritos/avaliações, comentários,
// aplicativos adicionados, configurações e a lista de APKs enviados
// (com os arquivos). No backup completo entram também os APKs dos
// aplicativos do catálogo instalados no aparelho, quando legíveis.

const val CODIGO_EXPORTAR_BACKUP = 4104
const val CODIGO_IMPORTAR_BACKUP = 4105

private var exportarComApksInstalados = true

fun MainActivity.mostrarBackup() {
    emDetalhe = false
    telaAtual = "configuracoes"
    val coluna = telaSimples("Backup", "configuracoes")
    coluna.addView(botaoVoltarConfiguracoes())
    coluna.addView(
        textoVazio(
            "Exporta favoritos e avaliações, comentários, aplicativos adicionados, " +
                "configurações e os APKs enviados pelo botão +, num arquivo .zip " +
                "que você guarda onde quiser. Importar traz tudo de volta."
        )
    )
    if (mensagemBackup.isNotEmpty()) {
        val aviso = textoView(mensagemBackup, 14f, verde, true)
        aviso.setPadding(0, dp(6), 0, dp(6))
        coluna.addView(aviso)
    }

    fun botaoBackup(rotulo: String, cor: Int, corTexto: Int, acao: () -> Unit) {
        val b = botao(rotulo, cor, corTexto)
        b.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
        ).apply { topMargin = dp(10) }
        b.setOnClickListener { acao() }
        coluna.addView(b)
    }

    coluna.addView(rotuloSecao("Exportar"))
    botaoBackup("Exportar backup completo", destaque, android.graphics.Color.WHITE) {
        exportarComApksInstalados = true
        escolherDestinoBackup()
    }
    coluna.addView(
        textoVazio(
            "Completo: dados da loja, APKs enviados e também o APK dos " +
                "aplicativos do catálogo instalados neste aparelho (pode ficar grande)."
        )
    )
    botaoBackup("Exportar só os dados da loja", superficie2, texto) {
        exportarComApksInstalados = false
        escolherDestinoBackup()
    }

    coluna.addView(rotuloSecao("Importar"))
    botaoBackup("Importar backup", superficie2, texto) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "*/*"
        intent.putExtra(
            Intent.EXTRA_MIME_TYPES,
            arrayOf("application/zip", "application/json", "application/octet-stream")
        )
        try {
            startActivityForResult(intent, CODIGO_IMPORTAR_BACKUP)
        } catch (e: Exception) {
            Toast.makeText(this, "Não consegui abrir o seletor de arquivos.", Toast.LENGTH_LONG).show()
        }
    }
    coluna.addView(
        textoVazio(
            "Importar substitui os dados atuais da loja pelos do backup. " +
                "A pasta de destino não vem junto: escolha de novo em Downloads, se quiser."
        )
    )

    // APKs de aplicativos instalados guardados de um backup importado.
    val pastaInstalados = File(filesDir, "backup-apks-instalados")
    val guardados = pastaInstalados.listFiles()
        ?.filter { it.isFile && it.name.endsWith(".apk") }
        ?.sortedBy { it.name } ?: emptyList()
    if (guardados.isNotEmpty()) {
        coluna.addView(rotuloSecao("APKs guardados do backup"))
        for (arquivo in guardados) {
            val linha = LinearLayout(this)
            linha.orientation = LinearLayout.HORIZONTAL
            linha.gravity = android.view.Gravity.CENTER_VERTICAL
            linha.background = fundoArredondado(superficie, 14)
            linha.setPadding(dp(14), dp(10), dp(10), dp(10))
            linha.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            val nome = textoView(
                "${arquivo.name} · ${formatarTamanho(arquivo.length())}", 13.5f, texto
            )
            nome.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            linha.addView(nome)
            val btnInstalar = botao("Instalar", destaque)
            btnInstalar.layoutParams =
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36))
            btnInstalar.setOnClickListener { instalarArquivoApk(arquivo) }
            linha.addView(btnInstalar)
            coluna.addView(linha)
        }
    }
}

private fun MainActivity.escolherDestinoBackup() {
    val data = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
    val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
    intent.addCategory(Intent.CATEGORY_OPENABLE)
    intent.type = "application/zip"
    intent.putExtra(Intent.EXTRA_TITLE, "droidstore-backup-$data.zip")
    try {
        startActivityForResult(intent, CODIGO_EXPORTAR_BACKUP)
    } catch (e: Exception) {
        Toast.makeText(this, "Não consegui abrir o seletor de destino.", Toast.LENGTH_LONG).show()
    }
}

// ---------- montar o backup.json ----------

private fun MainActivity.jsonDoBackup(incluirInstalados: Boolean): JSONObject {
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val preferencias = JSONObject()
    for ((chave, valor) in prefs.all) {
        val item = JSONObject()
        when (valor) {
            is String -> { item.put("tipo", "texto"); item.put("valor", valor) }
            is Boolean -> { item.put("tipo", "simnao"); item.put("valor", valor) }
            is Int -> { item.put("tipo", "inteiro"); item.put("valor", valor) }
            is Long -> { item.put("tipo", "longo"); item.put("valor", valor) }
            is Float -> { item.put("tipo", "decimal"); item.put("valor", valor.toDouble()) }
            is Set<*> -> {
                item.put("tipo", "conjunto")
                val arr = JSONArray()
                for (v in valor) arr.put(v.toString())
                item.put("valor", arr)
            }
            else -> continue
        }
        preferencias.put(chave, item)
    }

    val favoritos = JSONArray()
    val avaliacoes = JSONArray()
    for ((chave, valor) in prefs.all) {
        if (chave.startsWith("favorito") || chave.contains("favorit")) favoritos.put(chave)
        if (chave.startsWith("nota_") && valor is Int && valor > 0) {
            val o = JSONObject()
            o.put("repo", chave.removePrefix("nota_")); o.put("nota", valor)
            avaliacoes.put(o)
        }
    }

    val enviados = JSONArray()
    for (app in appsAdicionados().filter { it.ehLocal }) {
        val o = JSONObject()
        o.put("nome", app.nome); o.put("pacote", app.pacote ?: "")
        o.put("versao", app.versaoLocal ?: "")
        o.put("arquivoNoBackup", "apks-enviados/${app.pacote}.apk")
        enviados.put(o)
    }

    val instalados = JSONArray()
    if (incluirInstalados) {
        for (app in catalogo()) {
            val pacote = app.pacote ?: continue
            try {
                val info = packageManager.getApplicationInfo(pacote, 0)
                val base = File(info.sourceDir)
                if (!base.exists() || !base.canRead()) continue
                val o = JSONObject()
                o.put("nome", app.nome); o.put("pacote", pacote)
                o.put("versao", versaoInstalada(app) ?: "")
                o.put("arquivoNoBackup", "apks-instalados/$pacote.apk")
                val partes = JSONArray()
                info.splitSourceDirs?.forEachIndexed { i, caminho ->
                    partes.put("apks-instalados/$pacote-parte${i + 1}.apk")
                    o.put("origemParte${i + 1}", caminho)
                }
                if (partes.length() > 0) o.put("partesNoBackup", partes)
                instalados.put(o)
            } catch (e: Exception) { }
        }
    }

    val raiz = JSONObject()
    raiz.put("formato", "droidstore-backup")
    raiz.put("versaoFormato", 1)
    raiz.put("versaoLoja", versaoAtual())
    raiz.put("criadoEm", System.currentTimeMillis())
    raiz.put("preferencias", preferencias)
    raiz.put("favoritos", favoritos)
    raiz.put("avaliacoes", avaliacoes)
    raiz.put(
        "comentarios",
        try { JSONArray(prefs.getString("comentarios", "[]")) } catch (e: Exception) { JSONArray() }
    )
    raiz.put(
        "appsAdicionados",
        try { JSONArray(prefs.getString("apps", "[]")) } catch (e: Exception) { JSONArray() }
    )
    raiz.put("apksEnviados", enviados)
    raiz.put("apksInstalados", instalados)
    return raiz
}

fun MainActivity.processarExportarBackup(uri: Uri) {
    val completo = exportarComApksInstalados
    mensagemBackup = "Gerando o backup…"
    mostrarBackup()
    thread {
        var resultado: String
        try {
            val json = jsonDoBackup(completo)
            var arquivos = 0
            val saida = contentResolver.openOutputStream(uri, "wt")
                ?: throw IllegalStateException("sem escrita")
            ZipOutputStream(saida).use { zip ->
                zip.putNextEntry(ZipEntry("backup.json"))
                zip.write(json.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                // APKs enviados pelo botão +
                for (app in appsAdicionados().filter { it.ehLocal }) {
                    val arquivo = app.caminhoApk?.let { File(it) } ?: continue
                    if (!arquivo.exists()) continue
                    zip.putNextEntry(ZipEntry("apks-enviados/${app.pacote}.apk"))
                    arquivo.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                    arquivos++
                }
                // APKs dos aplicativos instalados (só no completo)
                if (completo) {
                    val lista = json.optJSONArray("apksInstalados") ?: JSONArray()
                    for (i in 0 until lista.length()) {
                        val o = lista.getJSONObject(i)
                        val pacote = o.optString("pacote")
                        try {
                            val info = packageManager.getApplicationInfo(pacote, 0)
                            val base = File(info.sourceDir)
                            if (base.exists() && base.canRead()) {
                                zip.putNextEntry(ZipEntry("apks-instalados/$pacote.apk"))
                                base.inputStream().use { it.copyTo(zip) }
                                zip.closeEntry()
                                arquivos++
                            }
                            info.splitSourceDirs?.forEachIndexed { indice, caminho ->
                                val parte = File(caminho)
                                if (parte.exists() && parte.canRead()) {
                                    zip.putNextEntry(
                                        ZipEntry("apks-instalados/$pacote-parte${indice + 1}.apk")
                                    )
                                    parte.inputStream().use { it.copyTo(zip) }
                                    zip.closeEntry()
                                    arquivos++
                                }
                            }
                        } catch (e: Exception) { }
                    }
                }
            }
            resultado = "Backup exportado com $arquivos APK(s) junto."
        } catch (e: Exception) {
            resultado = "Não consegui exportar o backup."
        }
        runOnUiThread {
            mensagemBackup = resultado
            if (telaAtual == "configuracoes") mostrarBackup()
            Toast.makeText(this, resultado, Toast.LENGTH_LONG).show()
        }
    }
}

// ---------- importar ----------

fun MainActivity.processarImportarBackup(uri: Uri) {
    mensagemBackup = "Importando o backup…"
    mostrarBackup()
    thread {
        var resultado: String
        try {
            var textoJson: String? = null
            var apksRestaurados = 0
            var apksGuardados = 0
            val entrada = contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("sem leitura")
            val bytes = entrada.use { it.readBytes() }
            val ehZip = bytes.size > 4 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
            if (ehZip) {
                ZipInputStream(bytes.inputStream()).use { zip ->
                    var entradaZip = zip.nextEntry
                    while (entradaZip != null) {
                        val nome = entradaZip.name
                        when {
                            nome == "backup.json" ->
                                textoJson = zip.readBytes().toString(Charsets.UTF_8)
                            nome.startsWith("apks-enviados/") && nome.endsWith(".apk") -> {
                                val pasta = File(filesDir, "apks"); pasta.mkdirs()
                                val destino = File(pasta, File(nome).name)
                                destino.outputStream().use { zip.copyTo(it) }
                                apksRestaurados++
                            }
                            nome.startsWith("apks-instalados/") && nome.endsWith(".apk") -> {
                                val pasta = File(filesDir, "backup-apks-instalados"); pasta.mkdirs()
                                val destino = File(pasta, File(nome).name)
                                destino.outputStream().use { zip.copyTo(it) }
                                apksGuardados++
                            }
                            else -> zip.readBytes()
                        }
                        zip.closeEntry()
                        entradaZip = zip.nextEntry
                    }
                }
            } else {
                textoJson = bytes.toString(Charsets.UTF_8)
            }
            val json = JSONObject(textoJson ?: throw IllegalStateException("sem backup.json"))
            if (json.optString("formato") != "droidstore-backup") {
                throw IllegalStateException("formato diferente")
            }
            restaurarPreferencias(json)
            resultado = "Backup importado: dados da loja restaurados" +
                (if (apksRestaurados > 0) ", $apksRestaurados APK(s) enviado(s) de volta" else "") +
                (if (apksGuardados > 0) ", $apksGuardados APK(s) de aplicativos guardados abaixo" else "") +
                "."
        } catch (e: Exception) {
            resultado = "Esse arquivo não é um backup da DroidStore."
        }
        runOnUiThread {
            mensagemBackup = resultado
            carregarAparencia()
            if (telaAtual == "configuracoes") mostrarBackup()
            Toast.makeText(this, resultado, Toast.LENGTH_LONG).show()
        }
    }
}

private fun MainActivity.restaurarPreferencias(json: JSONObject) {
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val editor = prefs.edit()
    editor.clear()
    val preferencias = json.optJSONObject("preferencias")
    if (preferencias != null) {
        val chaves = preferencias.keys()
        while (chaves.hasNext()) {
            val chave = chaves.next()
            // Permissão de pasta é deste aparelho; não viaja no backup.
            if (chave == "pasta_destino_uri" || chave == "pasta_destino_nome") continue
            val item = preferencias.optJSONObject(chave) ?: continue
            when (item.optString("tipo")) {
                "texto" -> editor.putString(chave, item.optString("valor"))
                "simnao" -> editor.putBoolean(chave, item.optBoolean("valor"))
                "inteiro" -> editor.putInt(chave, item.optInt("valor"))
                "longo" -> editor.putLong(chave, item.optLong("valor"))
                "decimal" -> editor.putFloat(chave, item.optDouble("valor").toFloat())
                "conjunto" -> {
                    val arr = item.optJSONArray("valor") ?: JSONArray()
                    val conjunto = mutableSetOf<String>()
                    for (i in 0 until arr.length()) conjunto.add(arr.optString(i))
                    editor.putStringSet(chave, conjunto)
                }
            }
        }
    }
    editor.apply()

    // Aponta os APKs enviados para o arquivo restaurado neste aparelho.
    try {
        val arr = JSONArray(prefs.getString("apps", "[]") ?: "[]")
        var mudou = false
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val pacote = o.optString("pacote", "")
            if (pacote.isNotEmpty()) {
                val arquivo = File(File(filesDir, "apks"), "$pacote.apk")
                if (arquivo.exists() && o.optString("caminhoApk") != arquivo.absolutePath) {
                    o.put("caminhoApk", arquivo.absolutePath)
                    mudou = true
                }
            }
        }
        if (mudou) prefs.edit().putString("apps", arr.toString()).apply()
    } catch (e: Exception) { }
}
