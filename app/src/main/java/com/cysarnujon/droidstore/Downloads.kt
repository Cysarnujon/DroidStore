package com.cysarnujon.droidstore

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

// Módulo de downloads: baixar APK da release, instalar por cima, instalar
// APK local enviado do aparelho e o gerenciador de downloads.

fun MainActivity.instalarArquivoApk(arquivo: File) {
    val uri = FileProvider.getUriForFile(this, "com.cysarnujon.droidstore.fileprovider", arquivo)
    val intent = Intent(Intent.ACTION_VIEW)
    intent.setDataAndType(uri, "application/vnd.android.package-archive")
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

fun MainActivity.baixarEInstalar(
    app: AppDroidStore, btn: Button, status: TextView, barra: ProgressBar,
    releaseEscolhida: ReleaseInfo? = null
) {
    // APK enviado do aparelho: instala direto do arquivo guardado
    if (app.caminhoApk != null) {
        val arquivo = File(app.caminhoApk)
        if (arquivo.exists()) {
            status.text = "Abrindo a instalação do APK enviado."
            registrarDownload(app.nome, "APK do aparelho · aguardando instalação")
            instalarArquivoApk(arquivo)
        } else {
            status.text = "O arquivo deste APK não está mais no aparelho."
        }
        return
    }
    btn.isEnabled = false
    status.text = "Procurando a versão mais recente…"
    barra.visibility = View.VISIBLE
    barra.isIndeterminate = true
    thread {
        val release = releaseEscolhida ?: buscarRelease(app.repo)
        if (release?.apkUrl == null) {
            runOnUiThread {
                btn.isEnabled = true
                barra.visibility = View.GONE
                status.text = "Este aplicativo ainda não publica APK em release. Abrindo o repositório no GitHub."
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${repoRef(app.repo)}")))
            }
            return@thread
        }
        try {
            val pasta = File(cacheDir, "apks")
            pasta.mkdirs()
            val destino = File(pasta, release.nomeArquivo ?: "${app.repo}.apk")
            val conexao = URL(release.apkUrl).openConnection() as HttpURLConnection
            conexao.setRequestProperty("User-Agent", "DroidStore-Fernando")
            conexao.connectTimeout = 15000
            conexao.readTimeout = 30000
            val total = conexao.contentLengthLong
            var baixado = 0L
            conexao.inputStream.use { entrada ->
                destino.outputStream().use { saida ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val lidos = entrada.read(buffer)
                        if (lidos <= 0) break
                        saida.write(buffer, 0, lidos)
                        baixado += lidos
                        if (total > 0) {
                            val pct = (baixado * 100 / total).toInt()
                            runOnUiThread {
                                barra.isIndeterminate = false
                                barra.progress = pct
                                status.text = "Baixando ${release.tag}: $pct%"
                            }
                        }
                    }
                }
            }
            runOnUiThread {
                btn.isEnabled = true
                barra.visibility = View.GONE
                status.text = "Download pronto. Confirme a instalação."
                registrarDownload(app.nome, "Baixado · ${release.tag} · aguardando instalação")
                instalarArquivoApk(destino)
            }
        } catch (e: Exception) {
            runOnUiThread {
                btn.isEnabled = true
                barra.visibility = View.GONE
                status.text = "Não consegui baixar. Confira a internet e tente de novo."
                registrarDownload(app.nome, "Falhou · confira a internet")
            }
        }
    }
}

data class RegistroDownload(val nome: String, val estado: String, val quando: Long)

fun MainActivity.registrarDownload(nome: String, estado: String) {
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val arr = try { JSONArray(prefs.getString("downloads", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
    val novo = JSONArray()
    val o = JSONObject()
    o.put("nome", nome); o.put("estado", estado); o.put("quando", System.currentTimeMillis())
    novo.put(o)
    for (i in 0 until minOf(arr.length(), 19)) novo.put(arr.getJSONObject(i))
    prefs.edit().putString("downloads", novo.toString()).apply()
}

fun MainActivity.downloadsRegistrados(): List<RegistroDownload> {
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val lista = mutableListOf<RegistroDownload>()
    try {
        val arr = JSONArray(prefs.getString("downloads", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            lista.add(RegistroDownload(o.optString("nome"), o.optString("estado"), o.optLong("quando")))
        }
    } catch (e: Exception) { }
    return lista
}

fun MainActivity.ultimoDownload(): RegistroDownload? = downloadsRegistrados().firstOrNull()

fun MainActivity.cartaoDownload(registro: RegistroDownload): View {
    val cartao = LinearLayout(this)
    cartao.orientation = LinearLayout.HORIZONTAL
    cartao.gravity = android.view.Gravity.CENTER_VERTICAL
    cartao.background = fundoArredondado(superficie, 16)
    cartao.setPadding(dp(14), dp(11), dp(14), dp(11))
    val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    lp.bottomMargin = dp(8)
    cartao.layoutParams = lp
    cartao.addView(iconeVetor("downloads", verde, 22))
    val bloco = LinearLayout(this)
    bloco.orientation = LinearLayout.VERTICAL
    bloco.setPadding(dp(12), 0, 0, 0)
    bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    bloco.addView(textoView(registro.nome, 15f, texto, true))
    bloco.addView(textoView(registro.estado, 12.5f, textoFraco))
    cartao.addView(bloco)
    cartao.setOnClickListener { mostrarDownloads() }
    return cartao
}

fun MainActivity.mostrarDownloads() {
    emDetalhe = false
    telaAtual = "downloads"
    val coluna = telaSimples("Downloads", "downloads")
    val lista = downloadsRegistrados()
    if (lista.isEmpty()) {
        coluna.addView(textoVazio("Nenhum download feito pela loja ainda."))
    }
    for (registro in lista) {
        val cartao = cartaoDownload(registro)
        cartao.setOnClickListener(null)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(8)
        cartao.layoutParams = lp
        coluna.addView(cartao)
    }
    if (lista.isNotEmpty()) {
        val btnLimpar = botao("Limpar lista", superficie2, texto)
        val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36))
        lpBtn.topMargin = dp(12)
        btnLimpar.layoutParams = lpBtn
        btnLimpar.setOnClickListener {
            getSharedPreferences("loja", Context.MODE_PRIVATE).edit().remove("downloads").apply()
            mostrarDownloads()
        }
        coluna.addView(btnLimpar)
    }
}

// Copia o APK baixado para a pasta de destino escolhida, se houver.
fun MainActivity.copiarParaPastaDestino(arquivo: File) {
    val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
    val uriTexto = prefs.getString("pasta_destino_uri", null) ?: return
    try {
        val arvore = Uri.parse(uriTexto)
        val idPasta = android.provider.DocumentsContract.getTreeDocumentId(arvore)
        val uriPasta = android.provider.DocumentsContract.buildDocumentUriUsingTree(arvore, idPasta)
        val uriNovo = android.provider.DocumentsContract.createDocument(
            contentResolver, uriPasta, "application/vnd.android.package-archive", arquivo.name
        ) ?: return
        contentResolver.openOutputStream(uriNovo)?.use { saida ->
            arquivo.inputStream().use { entrada -> entrada.copyTo(saida) }
        }
    } catch (e: Exception) {
        // pasta indisponível: o download continua valendo na loja
    }
}
