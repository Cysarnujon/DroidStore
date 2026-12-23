package com.cysarnujon.droidstore

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class AppDroidStore(
    val nome: String,
    val repo: String,
    val categoria: String,
    val descricao: String,
    val pacote: String? = null,
    val cor: Int,
    val destaque: Boolean = false,
    val adicionado: Boolean = false
)

class MainActivity : Activity() {

    private val fundo = Color.parseColor("#0B0F14")
    private val superficie = Color.parseColor("#161D27")
    private val superficie2 = Color.parseColor("#1E2836")
    private val texto = Color.parseColor("#F2F5F9")
    private val textoFraco = Color.parseColor("#9AA7B8")
    private val destaque = Color.parseColor("#2E7CF6")
    private val verde = Color.parseColor("#21C17A")

    private lateinit var raiz: FrameLayout
    private var categoriaAtual = "Todos"
    private var buscaAtual = ""
    private var emDetalhe = false

    private val catalogoBase = listOf(
        AppDroidStore("Baixar", "Baixar-", "Ferramentas",
            "Baixa vídeo e música por link: MP4 e MP3, vários sites, histórico com player, temas e fontes, atualização por dentro do aplicativo.",
            "com.cysarnujon.baixar", Color.parseColor("#111111"), destaque = true),
        AppDroidStore("Nexa", "Nexa", "Assistente",
            "Assistente pessoal em português: comandos por regra sem depender de IA, autonomia nos aplicativos, rotinas e palavra de ativação local.",
            "com.nexus.nexa", Color.parseColor("#6C4CF1"), destaque = true),
        AppDroidStore("Teclado Barra Pro", "teclado", "Ferramentas",
            "Teclado com barra de comandos, categorias Unicode completas, bibliotecas de ícones, atalhos ao segurar a tecla e controle de TV.",
            "com.meueditor.app", Color.parseColor("#0E7490"), destaque = true),
        AppDroidStore("TutorialAI", "Tutorial", "Educação",
            "Tutorial com player direto do YouTube dentro do aplicativo, tópicos clicáveis, cursos por matéria e chatbot.",
            "com.nexus.tutorial", Color.parseColor("#B45309"), destaque = true),
        AppDroidStore("Nexus Music", "music-player-android", "Música",
            "Player de música do aparelho com biblioteca organizada e organizador inteligente.",
            "com.nexus.music", Color.parseColor("#BE185D"), destaque = true),
        AppDroidStore("DroidStore", "DroidStore", "Ferramentas",
            "Esta loja: os aplicativos do Fernando num lugar só, com instalação e atualização pelo GitHub.",
            "com.cysarnujon.droidstore", Color.parseColor("#2E7CF6"), destaque = true),
        AppDroidStore("Feedia", "Feedia", "Internet", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0369A1")),
        AppDroidStore("TV Canais", "tv-canais-apk", "Vídeo", "Canais de TV no celular.", null, Color.parseColor("#7C2D12")),
        AppDroidStore("Pocket Tube", "Pocket-tube-", "Vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#991B1B")),
        AppDroidStore("Pocket Tuber", "Pocket-tuber", "Vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#9F1239")),
        AppDroidStore("YouTube", "YouTube-", "Vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#DC2626")),
        AppDroidStore("Book Maker", "Book-maker", "Educação", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#854D0E")),
        AppDroidStore("miMind", "mimind-app", "Produtividade", "Mapa mental e organização de ideias.", null, Color.parseColor("#4D7C0F")),
        AppDroidStore("Meus Estudos", "meus-estudos-app", "Educação", "Aplicativo de estudos do Fernando.", null, Color.parseColor("#15803D")),
        AppDroidStore("Navegador 3D", "Cysarnujon-navegador3d", "Internet", "Navegador do Fernando.", null, Color.parseColor("#1D4ED8")),
        AppDroidStore("Produtividade Ecossistema", "produtividade-ecossistema", "Produtividade", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0F766E")),
        AppDroidStore("Nexus App", "nexus-app", "Produtividade", "Aplicativo de anotações do Fernando.", null, Color.parseColor("#4338CA")),
        AppDroidStore("Nexus Intelligence", "nexus-intelligence", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#7E22CE")),
        AppDroidStore("CentralIA", "CentralIA", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#6D28D9")),
        AppDroidStore("Gemini Pocket", "gemini-pocket", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#2563EB")),
        AppDroidStore("VAI", "VAI-", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0891B2")),
        AppDroidStore("Draw", "draw", "Edição", "Aplicativo de desenho do Fernando.", null, Color.parseColor("#C026D3")),
        AppDroidStore("Word", "word", "Produtividade", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#1E40AF")),
        AppDroidStore("Fluxograma", "Fluxograma-", "Produtividade", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0E7490")),
        AppDroidStore("5s", "5s", "Ferramentas", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#374151")),
        AppDroidStore("Teste", "teste", "Ferramentas", "Aplicativo de testes do Fernando.", null, Color.parseColor("#4B5563"))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        raiz = FrameLayout(this)
        raiz.setBackgroundColor(fundo)
        setContentView(raiz)
        mostrarInicio()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun fundoArredondado(cor: Int, raio: Int = 16, borda: Int? = null): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.RECTANGLE
        d.cornerRadius = dp(raio).toFloat()
        d.setColor(cor)
        if (borda != null) d.setStroke(dp(1), borda)
        return d
    }

    private fun textoView(txt: String, tamanho: Float, cor: Int = texto, negrito: Boolean = false): TextView {
        val t = TextView(this)
        t.text = txt
        t.textSize = tamanho
        t.setTextColor(cor)
        if (negrito) t.typeface = Typeface.DEFAULT_BOLD
        return t
    }

    private fun catalogo(): List<AppDroidStore> = catalogoBase + appsAdicionados()

    private fun appsAdicionados(): List<AppDroidStore> {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        val bruto = prefs.getString("apps", "[]") ?: "[]"
        val lista = mutableListOf<AppDroidStore>()
        try {
            val arr = JSONArray(bruto)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                lista.add(
                    AppDroidStore(
                        o.optString("nome"), o.optString("repo"), o.optString("categoria", "Ferramentas"),
                        o.optString("descricao", "Aplicativo adicionado por você."),
                        null, Color.parseColor("#2E7CF6"), adicionado = true
                    )
                )
            }
        } catch (e: Exception) {
            // lista salva ilegível: volta vazia, sem travar a loja
        }
        return lista
    }

    private fun salvarAdicionado(app: AppDroidStore) {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        val arr = try { JSONArray(prefs.getString("apps", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
        val o = JSONObject()
        o.put("nome", app.nome); o.put("repo", app.repo)
        o.put("categoria", app.categoria); o.put("descricao", app.descricao)
        arr.put(o)
        prefs.edit().putString("apps", arr.toString()).apply()
    }

    private fun removerAdicionado(app: AppDroidStore) {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        val arr = try { JSONArray(prefs.getString("apps", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
        val novo = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("repo") != app.repo) novo.put(o)
        }
        prefs.edit().putString("apps", novo.toString()).apply()
    }

    private fun instalado(app: AppDroidStore): Boolean {
        val pacote = app.pacote ?: return false
        return try {
            packageManager.getPackageInfo(pacote, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun versaoInstalada(app: AppDroidStore): String? {
        val pacote = app.pacote ?: return null
        return try {
            packageManager.getPackageInfo(pacote, 0).versionName
        } catch (e: Exception) {
            null
        }
    }

    private fun iconeApp(app: AppDroidStore, tamanho: Int): TextView {
        val t = TextView(this)
        t.text = app.nome.trim().firstOrNull()?.uppercase() ?: "A"
        t.textSize = tamanho * 0.42f
        t.setTextColor(Color.WHITE)
        t.typeface = Typeface.DEFAULT_BOLD
        t.gravity = Gravity.CENTER
        t.background = fundoArredondado(app.cor, 18)
        t.layoutParams = LinearLayout.LayoutParams(dp(tamanho), dp(tamanho))
        return t
    }

    private fun botao(txt: String, corFundo: Int, corTexto: Int = Color.WHITE): Button {
        val b = Button(this)
        b.text = txt
        b.textSize = 14f
        b.setTextColor(corTexto)
        b.typeface = Typeface.DEFAULT_BOLD
        b.background = fundoArredondado(corFundo, 999)
        b.isAllCaps = false
        b.setPadding(dp(18), dp(8), dp(18), dp(8))
        return b
    }

    private fun mostrarInicio() {
        emDetalhe = false
        raiz.removeAllViews()
        val rolagem = ScrollView(this)
        rolagem.isFillViewport = true
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(16), dp(20), dp(16), dp(28))
        rolagem.addView(coluna)

        val cabecalho = LinearLayout(this)
        cabecalho.orientation = LinearLayout.HORIZONTAL
        cabecalho.gravity = Gravity.CENTER_VERTICAL
        val tituloBloco = LinearLayout(this)
        tituloBloco.orientation = LinearLayout.VERTICAL
        tituloBloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        tituloBloco.addView(textoView("DroidStore", 30f, texto, true))
        tituloBloco.addView(textoView("Os aplicativos do Fernando", 14f, textoFraco))
        cabecalho.addView(tituloBloco)
        val btnAdicionar = botao("+ Adicionar", destaque)
        btnAdicionar.setOnClickListener { dialogoAdicionar() }
        cabecalho.addView(btnAdicionar)
        coluna.addView(cabecalho)

        val busca = EditText(this)
        busca.hint = "Buscar aplicativo"
        busca.setHintTextColor(textoFraco)
        busca.setTextColor(texto)
        busca.textSize = 16f
        busca.background = fundoArredondado(superficie, 999)
        busca.setPadding(dp(18), dp(12), dp(18), dp(12))
        busca.setSingleLine(true)
        val lpBusca = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpBusca.topMargin = dp(16)
        busca.layoutParams = lpBusca
        if (buscaAtual.isNotEmpty()) busca.setText(buscaAtual)
        coluna.addView(busca)

        val categorias = listOf("Todos") + catalogo().map { it.categoria }.distinct().sorted()
        val faixaCategorias = HorizontalScrollView(this)
        faixaCategorias.isHorizontalScrollBarEnabled = false
        val linhaCategorias = LinearLayout(this)
        linhaCategorias.orientation = LinearLayout.HORIZONTAL
        linhaCategorias.setPadding(0, dp(14), 0, dp(4))
        for (cat in categorias) {
            val chip = botao(cat, if (cat == categoriaAtual) destaque else superficie,
                if (cat == categoriaAtual) Color.WHITE else texto)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.rightMargin = dp(8)
            chip.layoutParams = lp
            chip.setOnClickListener {
                categoriaAtual = cat
                mostrarInicio()
            }
            linhaCategorias.addView(chip)
        }
        faixaCategorias.addView(linhaCategorias)
        coluna.addView(faixaCategorias)

        val listaContainer = LinearLayout(this)
        listaContainer.orientation = LinearLayout.VERTICAL
        coluna.addView(listaContainer)

        fun preencher() {
            listaContainer.removeAllViews()
            val filtrados = catalogo().filter {
                (categoriaAtual == "Todos" || it.categoria == categoriaAtual) &&
                    (buscaAtual.isBlank() || it.nome.contains(buscaAtual, true) ||
                        it.descricao.contains(buscaAtual, true))
            }
            if (categoriaAtual == "Todos" && buscaAtual.isBlank()) {
                val rotulo = textoView("Destaques", 19f, texto, true)
                rotulo.setPadding(0, dp(14), 0, dp(10))
                listaContainer.addView(rotulo)
                val faixa = HorizontalScrollView(this)
                faixa.isHorizontalScrollBarEnabled = false
                val linha = LinearLayout(this)
                linha.orientation = LinearLayout.HORIZONTAL
                for (app in filtrados.filter { it.destaque }) {
                    linha.addView(cartaoDestaque(app))
                }
                faixa.addView(linha)
                listaContainer.addView(faixa)
            }
            val rotulo2 = textoView(
                if (categoriaAtual == "Todos") "Todos os aplicativos" else categoriaAtual,
                19f, texto, true
            )
            rotulo2.setPadding(0, dp(20), 0, dp(6))
            listaContainer.addView(rotulo2)
            if (filtrados.isEmpty()) {
                val vazio = textoView("Nenhum aplicativo encontrado.", 15f, textoFraco)
                vazio.setPadding(0, dp(16), 0, dp(16))
                listaContainer.addView(vazio)
            }
            for (app in filtrados) {
                listaContainer.addView(linhaApp(app))
            }
        }
        preencher()

        busca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                buscaAtual = s?.toString() ?: ""
                preencher()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        raiz.addView(rolagem)
    }

    private fun cartaoDestaque(app: AppDroidStore): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.VERTICAL
        cartao.background = fundoArredondado(superficie, 20)
        cartao.setPadding(dp(16), dp(16), dp(16), dp(16))
        val lp = LinearLayout.LayoutParams(dp(150), ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.rightMargin = dp(12)
        cartao.layoutParams = lp
        cartao.addView(iconeApp(app, 56))
        val nome = textoView(app.nome, 16f, texto, true)
        nome.setPadding(0, dp(12), 0, dp(2))
        nome.maxLines = 1
        cartao.addView(nome)
        cartao.addView(textoView(app.categoria, 13f, textoFraco))
        val estado = textoView(if (instalado(app)) "Instalado" else "Instalar", 13f,
            if (instalado(app)) verde else destaque, true)
        estado.setPadding(0, dp(10), 0, 0)
        cartao.addView(estado)
        cartao.setOnClickListener { mostrarDetalhe(app) }
        return cartao
    }

    private fun linhaApp(app: AppDroidStore): View {
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.gravity = Gravity.CENTER_VERTICAL
        linha.setPadding(dp(6), dp(10), dp(6), dp(10))
        linha.addView(iconeApp(app, 52))
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.setPadding(dp(14), 0, dp(8), 0)
        bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        val nome = textoView(app.nome, 16f, texto, true)
        nome.maxLines = 1
        bloco.addView(nome)
        bloco.addView(textoView(app.categoria, 13f, textoFraco))
        val versao = versaoInstalada(app)
        if (versao != null) bloco.addView(textoView("Instalado · versão $versao", 12f, verde))
        linha.addView(bloco)
        val btn = botao(if (instalado(app)) "Abrir" else "Instalar",
            if (instalado(app)) superficie2 else destaque)
        btn.setOnClickListener {
            if (instalado(app)) abrirApp(app) else mostrarDetalhe(app)
        }
        linha.addView(btn)
        linha.setOnClickListener { mostrarDetalhe(app) }
        return linha
    }

    private fun abrirApp(app: AppDroidStore) {
        val pacote = app.pacote ?: return
        val intent = packageManager.getLaunchIntentForPackage(pacote)
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "Não consegui abrir o ${app.nome}.", Toast.LENGTH_SHORT).show()
    }

    private fun mostrarDetalhe(app: AppDroidStore) {
        emDetalhe = true
        raiz.removeAllViews()
        val rolagem = ScrollView(this)
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(16), dp(16), dp(16), dp(28))
        rolagem.addView(coluna)

        val voltar = botao("‹ Voltar", superficie)
        voltar.setOnClickListener { mostrarInicio() }
        val linhaVoltar = LinearLayout(this)
        linhaVoltar.addView(voltar)
        coluna.addView(linhaVoltar)

        val topo = LinearLayout(this)
        topo.orientation = LinearLayout.HORIZONTAL
        topo.gravity = Gravity.CENTER_VERTICAL
        topo.setPadding(0, dp(20), 0, 0)
        topo.addView(iconeApp(app, 84))
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.setPadding(dp(16), 0, 0, 0)
        bloco.addView(textoView(app.nome, 24f, texto, true))
        bloco.addView(textoView("Fernando · ${app.categoria}", 14f, textoFraco))
        val versao = versaoInstalada(app)
        if (versao != null) {
            val v = textoView("Instalado · versão $versao", 13f, verde)
            v.setPadding(0, dp(4), 0, 0)
            bloco.addView(v)
        }
        topo.addView(bloco)
        coluna.addView(topo)

        val btnPrincipal = botao(if (instalado(app)) "Atualizar" else "Instalar", destaque)
        val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
        lpBtn.topMargin = dp(22)
        btnPrincipal.layoutParams = lpBtn
        coluna.addView(btnPrincipal)

        val status = textoView("", 14f, textoFraco)
        status.setPadding(0, dp(10), 0, 0)
        coluna.addView(status)

        val barra = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        barra.max = 100
        barra.visibility = View.GONE
        val lpBarra = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpBarra.topMargin = dp(8)
        barra.layoutParams = lpBarra
        coluna.addView(barra)

        if (instalado(app)) {
            val btnAbrir = botao("Abrir aplicativo", superficie2)
            val lpAbrir = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
            lpAbrir.topMargin = dp(10)
            btnAbrir.layoutParams = lpAbrir
            btnAbrir.setOnClickListener { abrirApp(app) }
            coluna.addView(btnAbrir)
        }

        btnPrincipal.setOnClickListener {
            baixarEInstalar(app, btnPrincipal, status, barra)
        }

        val rotuloSobre = textoView("Sobre este aplicativo", 18f, texto, true)
        rotuloSobre.setPadding(0, dp(26), 0, dp(8))
        coluna.addView(rotuloSobre)
        val desc = textoView(app.descricao, 15f, texto)
        desc.setLineSpacing(0f, 1.25f)
        coluna.addView(desc)

        val rotuloInfo = textoView("Informações", 18f, texto, true)
        rotuloInfo.setPadding(0, dp(24), 0, dp(8))
        coluna.addView(rotuloInfo)
        coluna.addView(textoView("Repositório: Cysarnujon/${app.repo}", 14f, textoFraco))
        val versaoLoja = textoView("Versão na loja: consultando…", 14f, textoFraco)
        versaoLoja.setPadding(0, dp(4), 0, 0)
        coluna.addView(versaoLoja)

        val btnGitHub = botao("Ver no GitHub", superficie2)
        val lpGh = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
        lpGh.topMargin = dp(16)
        btnGitHub.layoutParams = lpGh
        btnGitHub.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Cysarnujon/${app.repo}")))
        }
        coluna.addView(btnGitHub)

        if (app.adicionado) {
            val btnRemover = botao("Remover da loja", superficie2, Color.parseColor("#F87171"))
            val lpRem = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
            lpRem.topMargin = dp(10)
            btnRemover.layoutParams = lpRem
            btnRemover.setOnClickListener {
                removerAdicionado(app)
                Toast.makeText(this, "${app.nome} removido da loja.", Toast.LENGTH_SHORT).show()
                mostrarInicio()
            }
            coluna.addView(btnRemover)
        }

        thread {
            val release = buscarRelease(app.repo)
            runOnUiThread {
                versaoLoja.text = when {
                    release == null -> "Versão na loja: sem release publicada ainda"
                    release.apkUrl == null -> "Versão na loja: ${release.tag} (sem APK na release)"
                    else -> "Versão na loja: ${release.tag}"
                }
            }
        }

        raiz.addView(rolagem)
    }

    private data class Release(val tag: String, val apkUrl: String?, val nomeArquivo: String?)

    private fun buscarRelease(repo: String): Release? {
        var conexao: HttpURLConnection? = null
        return try {
            val url = URL("https://api.github.com/repos/Cysarnujon/$repo/releases/latest")
            conexao = url.openConnection() as HttpURLConnection
            conexao.setRequestProperty("Accept", "application/vnd.github+json")
            conexao.setRequestProperty("User-Agent", "DroidStore-Fernando")
            conexao.connectTimeout = 12000
            conexao.readTimeout = 12000
            if (conexao.responseCode != 200) return null
            val corpo = conexao.inputStream.bufferedReader().readText()
            val json = JSONObject(corpo)
            val tag = json.optString("tag_name", "")
            var apkUrl: String? = null
            var nomeArquivo: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    val nome = a.optString("name", "")
                    if (nome.endsWith(".apk", true)) {
                        apkUrl = a.optString("browser_download_url")
                        nomeArquivo = nome
                        break
                    }
                }
            }
            Release(tag, apkUrl, nomeArquivo)
        } catch (e: Exception) {
            null
        } finally {
            conexao?.disconnect()
        }
    }

    private fun baixarEInstalar(app: AppDroidStore, btn: Button, status: TextView, barra: ProgressBar) {
        btn.isEnabled = false
        status.text = "Procurando a versão mais recente…"
        barra.visibility = View.VISIBLE
        barra.isIndeterminate = true
        thread {
            val release = buscarRelease(app.repo)
            if (release?.apkUrl == null) {
                runOnUiThread {
                    btn.isEnabled = true
                    barra.visibility = View.GONE
                    status.text = "Este aplicativo ainda não publica APK em release. Abrindo o repositório no GitHub."
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Cysarnujon/${app.repo}")))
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
                    val uri = FileProvider.getUriForFile(this, "com.cysarnujon.droidstore.fileprovider", destino)
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(uri, "application/vnd.android.package-archive")
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    btn.isEnabled = true
                    barra.visibility = View.GONE
                    status.text = "Não consegui baixar. Confira a internet e tente de novo."
                }
            }
        }
    }

    private fun dialogoAdicionar() {
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(20), dp(8), dp(20), 0)
        fun campo(rotulo: String): EditText {
            val e = EditText(this)
            e.hint = rotulo
            e.setSingleLine(true)
            coluna.addView(e)
            return e
        }
        val campoNome = campo("Nome do aplicativo")
        val campoRepo = campo("Repositório no GitHub (ex.: Baixar-)")
        val campoCategoria = campo("Categoria (ex.: Ferramentas)")
        val campoDescricao = campo("Descrição curta")
        AlertDialog.Builder(this)
            .setTitle("Adicionar aplicativo")
            .setView(coluna)
            .setPositiveButton("Adicionar") { _, _ ->
                val nome = campoNome.text.toString().trim()
                val repo = campoRepo.text.toString().trim().substringAfterLast("/")
                if (nome.isEmpty() || repo.isEmpty()) {
                    Toast.makeText(this, "Preencha nome e repositório.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val categoria = campoCategoria.text.toString().trim().ifEmpty { "Ferramentas" }
                val descricao = campoDescricao.text.toString().trim()
                    .ifEmpty { "Aplicativo adicionado por você." }
                salvarAdicionado(AppDroidStore(nome, repo, categoria, descricao, null, destaque, adicionado = true))
                categoriaAtual = "Todos"
                mostrarInicio()
                Toast.makeText(this, "$nome adicionado à loja.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onBackPressed() {
        // volta para a vitrine quando está numa página de aplicativo
        if (emDetalhe) {
            mostrarInicio()
        } else {
            super.onBackPressed()
        }
    }
}
