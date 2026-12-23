package com.cysarnujon.droidstore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.graphics.PathParser
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

// Módulo de ícones: ícones vetoriais desenhados (barra inferior, robozinho
// da DroidStore) e o ícone real de cada aplicativo — do aparelho quando
// instalado, do repositório quando não está. Nada de letra no lugar.

class IconeVetor(context: Context, private val tipo: String, private val cor: Int) : View(context) {
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val preenchimento = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = width / 24f
        pincel.strokeWidth = 1.9f * s
        fun linha(x1: Float, y1: Float, x2: Float, y2: Float) =
            canvas.drawLine(x1 * s, y1 * s, x2 * s, y2 * s, pincel)
        fun circulo(cx: Float, cy: Float, r: Float, cheio: Boolean = false) =
            canvas.drawCircle(cx * s, cy * s, r * s, if (cheio) preenchimento else pincel)
        fun retangulo(x: Float, y: Float, w: Float, h: Float, raio: Float, cheio: Boolean = false) =
            canvas.drawRoundRect(RectF(x * s, y * s, (x + w) * s, (y + h) * s), raio * s, raio * s,
                if (cheio) preenchimento else pincel)
        when (tipo) {
            "inicio" -> {
                linha(4f, 11f, 12f, 4f); linha(12f, 4f, 20f, 11f)
                linha(6f, 9.5f, 6f, 20f); linha(18f, 9.5f, 18f, 20f); linha(6f, 20f, 18f, 20f)
                retangulo(10f, 14f, 4f, 6f, 0.5f)
            }
            "downloads" -> {
                linha(12f, 4f, 12f, 15f); linha(7f, 10.5f, 12f, 15.5f); linha(17f, 10.5f, 12f, 15.5f)
                linha(5f, 19f, 5f, 20.5f); linha(19f, 19f, 19f, 20.5f); linha(5f, 20.5f, 19f, 20.5f)
            }
            "configuracoes" -> {
                circulo(12f, 12f, 3.2f)
                for (i in 0 until 8) {
                    val ang = Math.toRadians((i * 45).toDouble())
                    val x1 = 12f + (5.6 * Math.cos(ang)).toFloat()
                    val y1 = 12f + (5.6 * Math.sin(ang)).toFloat()
                    val x2 = 12f + (8.4 * Math.cos(ang)).toFloat()
                    val y2 = 12f + (8.4 * Math.sin(ang)).toFloat()
                    linha(x1, y1, x2, y2)
                }
            }
            "robo" -> {
                // robozinho Android desenhado: antenas, cabeça, olhos, corpo
                linha(8.5f, 6.5f, 6.8f, 3.8f); linha(15.5f, 6.5f, 17.2f, 3.8f)
                val cabeca = RectF(5.5f * s, 6f * s, 18.5f * s, 13f * s)
                canvas.drawArc(cabeca, 180f, 180f, true, preenchimento)
                circulo(9.3f, 9.6f, 0.9f, cheio = true)
                circulo(14.7f, 9.6f, 0.9f, cheio = true)
                // olhos na cor do fundo aparecem melhor vazados: redesenha claros
                val olho = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
                canvas.drawCircle(9.3f * s, 9.6f * s, 0.85f * s, olho)
                canvas.drawCircle(14.7f * s, 9.6f * s, 0.85f * s, olho)
                retangulo(5.5f, 13.6f, 13f, 6.4f, 1.6f, cheio = true)
                retangulo(2.8f, 13.8f, 2f, 5.4f, 1f, cheio = true)
                retangulo(19.2f, 13.8f, 2f, 5.4f, 1f, cheio = true)
                retangulo(8f, 20.4f, 2.2f, 2.6f, 1f, cheio = true)
                retangulo(13.8f, 20.4f, 2.2f, 2.6f, 1f, cheio = true)
            }
            "app" -> {
                retangulo(4f, 4f, 7f, 7f, 2f); retangulo(13f, 4f, 7f, 7f, 2f)
                retangulo(4f, 13f, 7f, 7f, 2f); retangulo(13f, 13f, 7f, 7f, 2f)
            }
            "menu" -> {
                linha(5f, 7f, 19f, 7f); linha(5f, 12f, 19f, 12f); linha(5f, 17f, 19f, 17f)
            }
            "mais" -> {
                linha(12f, 6f, 12f, 18f); linha(6f, 12f, 18f, 12f)
            }
            "estrela" -> {
                val caminho = android.graphics.Path()
                for (i in 0 until 10) {
                    val raio = if (i % 2 == 0) 8.6f else 3.6f
                    val ang = Math.toRadians((-90 + i * 36).toDouble())
                    val x = (12f + raio * Math.cos(ang)).toFloat() * s
                    val y = (12f + raio * Math.sin(ang)).toFloat() * s
                    if (i == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
                }
                caminho.close()
                canvas.drawPath(caminho, preenchimento)
            }
            else -> circulo(12f, 12f, 7f)
        }
    }
}

fun MainActivity.iconeVetor(tipo: String, cor: Int, tamanhoDp: Int): IconeVetor {
    val v = IconeVetor(this, tipo, cor)
    v.layoutParams = LinearLayout.LayoutParams(dp(tamanhoDp), dp(tamanhoDp))
    return v
}

// Ícone real do aplicativo, do tamanho pedido em dp.
fun MainActivity.iconeApp(app: AppDroidStore, tamanho: Int): View {
    val caixa = FrameLayout(this)
    caixa.layoutParams = LinearLayout.LayoutParams(dp(tamanho), dp(tamanho))
    caixa.background = fundoArredondado(app.cor, (tamanho * 0.24f).toInt())
    caixa.clipToOutline = true
    val generico = IconeVetor(this, "app", Color.WHITE)
    val margem = dp((tamanho * 0.26f).toInt())
    val lpGenerico = FrameLayout.LayoutParams(dp(tamanho) - margem * 2, dp(tamanho) - margem * 2)
    lpGenerico.setMargins(margem, margem, margem, margem)
    generico.layoutParams = lpGenerico
    caixa.addView(generico)
    val imagem = ImageView(this)
    imagem.layoutParams = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
    )
    imagem.scaleType = ImageView.ScaleType.CENTER_CROP
    caixa.addView(imagem)

    // 1) instalado no aparelho: ícone real direto do sistema
    val pacote = app.pacote
    if (pacote != null) {
        try {
            imagem.setImageDrawable(packageManager.getApplicationIcon(pacote))
            generico.visibility = View.GONE
            return caixa
        } catch (e: Exception) { }
    }
    // 2) APK enviado do aparelho: ícone de dentro do arquivo
    if (app.caminhoApk != null) {
        try {
            val info = packageManager.getPackageArchiveInfo(app.caminhoApk, 0)
            if (info != null) {
                info.applicationInfo?.sourceDir = app.caminhoApk
                info.applicationInfo?.publicSourceDir = app.caminhoApk
                val icone = info.applicationInfo?.loadIcon(packageManager)
                if (icone != null) {
                    imagem.setImageDrawable(icone)
                    generico.visibility = View.GONE
                    return caixa
                }
            }
        } catch (e: Exception) { }
    }
    // 3) cache local do ícone baixado do repositório
    val cache = File(filesDir, "icones/${app.repo.replace("/", "_")}.png")
    if (cache.exists()) {
        val bmp = BitmapFactory.decodeFile(cache.absolutePath)
        if (bmp != null) {
            imagem.setImageBitmap(bmp)
            generico.visibility = View.GONE
            return caixa
        }
    }
    // 4) busca o ícone real no repositório, em segundo plano
    if (!app.ehLocal) {
        thread {
            val bmp = baixarIconeDoRepo(app.repo)
            if (bmp != null) {
                try {
                    cache.parentFile?.mkdirs()
                    cache.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                } catch (e: Exception) { }
                runOnUiThread {
                    imagem.setImageBitmap(bmp)
                    generico.visibility = View.GONE
                }
            }
        }
    }
    return caixa
}

private fun baixarBytes(url: String): ByteArray? {
    var conexao: HttpURLConnection? = null
    return try {
        conexao = URL(url).openConnection() as HttpURLConnection
        conexao.setRequestProperty("User-Agent", "DroidStore-Fernando")
        conexao.connectTimeout = 8000
        conexao.readTimeout = 8000
        if (conexao.responseCode != 200) return null
        conexao.inputStream.readBytes()
    } catch (e: Exception) {
        null
    } finally {
        conexao?.disconnect()
    }
}

private fun baixarIconeDoRepo(repo: String): Bitmap? {
    val base = "https://raw.githubusercontent.com/${repoRef(repo)}/main"
    // PNGs comuns de ícone
    val pngs = listOf(
        "app/src/main/res/mipmap-xxxhdpi/ic_launcher.png",
        "app/src/main/res/mipmap-xxhdpi/ic_launcher.png",
        "app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png",
        "app/src/main/res/drawable/ic_launcher.png",
        "app/src/main/res/drawable-xxxhdpi/ic_launcher.png",
        "icon.png", "app/icon.png"
    )
    for (caminho in pngs) {
        val bytes = baixarBytes("$base/$caminho") ?: continue
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (bmp != null && bmp.width >= 48) return bmp
    }
    // Ícone adaptativo: lê o XML, acha fundo e frente, desenha o vetor real
    val adaptativo = baixarBytes("$base/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml")
        ?.toString(Charsets.UTF_8)
    if (adaptativo != null) {
        val frente = Regex("""<foreground[^>]*android:drawable="@drawable/([^"]+)"""")
            .find(adaptativo)?.groupValues?.get(1)
        val fundoRef = Regex("""<background[^>]*android:drawable="@(?:color|drawable)/([^"]+)"""")
            .find(adaptativo)?.groupValues?.get(1)
        var corFundo = Color.WHITE
        if (fundoRef != null) {
            val xmlFundo = baixarBytes("$base/app/src/main/res/values/ic_launcher_background.xml")
                ?.toString(Charsets.UTF_8)
                ?: baixarBytes("$base/app/src/main/res/drawable/$fundoRef.xml")?.toString(Charsets.UTF_8)
            val hex = xmlFundo?.let { Regex("""#[0-9A-Fa-f]{6,8}""").find(it)?.value }
            if (hex != null) try { corFundo = Color.parseColor(hex) } catch (e: Exception) { }
        }
        if (frente != null) {
            val xmlFrente = baixarBytes("$base/app/src/main/res/drawable/$frente.xml")
                ?.toString(Charsets.UTF_8)
            if (xmlFrente != null) {
                desenharVetorXml(xmlFrente, corFundo, margemAdaptativa = true)?.let { return it }
            }
        }
    }
    // Vetor direto do ícone
    for (caminho in listOf(
        "app/src/main/res/drawable/ic_launcher_foreground.xml",
        "app/src/main/res/drawable/ic_launcher.xml"
    )) {
        val xml = baixarBytes("$base/$caminho")?.toString(Charsets.UTF_8) ?: continue
        if (xml.contains("<vector")) {
            desenharVetorXml(xml, Color.WHITE, margemAdaptativa = false)?.let { return it }
        }
    }
    return null
}

// Desenha um vector drawable do repositório num bitmap.
private fun desenharVetorXml(xml: String, corFundo: Int, margemAdaptativa: Boolean): Bitmap? {
    return try {
        val larguraView = Regex("""android:viewportWidth="([\d.]+)"""").find(xml)
            ?.groupValues?.get(1)?.toFloatOrNull() ?: 108f
        val alturaView = Regex("""android:viewportHeight="([\d.]+)"""").find(xml)
            ?.groupValues?.get(1)?.toFloatOrNull() ?: 108f
        val tamanho = 216
        val bmp = Bitmap.createBitmap(tamanho, tamanho, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(corFundo)
        val margem = if (margemAdaptativa) tamanho * 0.10f else 0f
        val escala = (tamanho - margem * 2) / maxOf(larguraView, alturaView)
        canvas.translate(margem, margem)
        canvas.scale(escala, escala)
        val padraoPath = Regex("""<path([^>]*)/>""", RegexOption.DOT_MATCHES_ALL)
        var desenhou = false
        for (m in padraoPath.findAll(xml)) {
            val attrs = m.groupValues[1]
            val dados = Regex("""android:pathData="([^"]+)"""").find(attrs)?.groupValues?.get(1) ?: continue
            val caminho = PathParser.createPathFromPathData(dados) ?: continue
            val preenchimentoHex = Regex("""android:fillColor="([^"]+)"""").find(attrs)?.groupValues?.get(1)
            val tracoHex = Regex("""android:strokeColor="([^"]+)"""").find(attrs)?.groupValues?.get(1)
            val larguraTraco = Regex("""android:strokeWidth="([\d.]+)"""").find(attrs)
                ?.groupValues?.get(1)?.toFloatOrNull() ?: 1f
            if (preenchimentoHex != null && !preenchimentoHex.startsWith("@")) {
                val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = try { Color.parseColor(preenchimentoHex) } catch (e: Exception) { Color.BLACK }
                }
                if (pincel.color != Color.TRANSPARENT) {
                    canvas.drawPath(caminho, pincel)
                    desenhou = true
                }
            }
            if (tracoHex != null && !tracoHex.startsWith("@")) {
                val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = larguraTraco
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                    color = try { Color.parseColor(tracoHex) } catch (e: Exception) { Color.BLACK }
                }
                if (pincel.color != Color.TRANSPARENT) {
                    canvas.drawPath(caminho, pincel)
                    desenhou = true
                }
            }
        }
        if (desenhou) bmp else null
    } catch (e: Exception) {
        null
    }
}
