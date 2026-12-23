package com.cysarnujon.droidstore

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.Configuration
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

    private var fundo = Color.parseColor("#0B0F14")
    private var superficie = Color.parseColor("#161D27")
    private var superficie2 = Color.parseColor("#1E2836")
    private var texto = Color.parseColor("#F2F5F9")
    private var textoFraco = Color.parseColor("#9AA7B8")
    private val destaque = Color.parseColor("#2E7CF6")
    private val verde = Color.parseColor("#21C17A")
    private var temaAtual = "escuro"
    private var fonteAtual = "bricolage"
    private var fonteNormal: Typeface? = null
    private var fonteNegrito: Typeface? = null

    private lateinit var raiz: FrameLayout
    private var categoriaAtual = "Todos"
    private var buscaAtual = ""
    private var emDetalhe = false
    private var abaAtual = "Destaques"
    private var telaAtual = "inicio"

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
        carregarAparencia()
        raiz = FrameLayout(this)
        raiz.setBackgroundColor(fundo)
        setContentView(raiz)
        mostrarInicio()
        verificarAtualizacaoSilenciosa()
    }

    private fun carregarAparencia() {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        temaAtual = prefs.getString("tema", "escuro") ?: "escuro"
        fonteAtual = prefs.getString("fonte", "bricolage") ?: "bricolage"
        val escuro = when (temaAtual) {
            "branco" -> false
            "automatico" -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            else -> true
        }
        if (escuro) {
            fundo = Color.parseColor("#0B0F14"); superficie = Color.parseColor("#161D27")
            superficie2 = Color.parseColor("#1E2836"); texto = Color.parseColor("#F2F5F9")
            textoFraco = Color.parseColor("#9AA7B8")
        } else {
            fundo = Color.parseColor("#FFFFFF"); superficie = Color.parseColor("#F1F4F8")
            superficie2 = Color.parseColor("#E2E8F0"); texto = Color.parseColor("#0F172A")
            textoFraco = Color.parseColor("#5B6B7F")
        }
        fonteNormal = null; fonteNegrito = null
        if (fonteAtual == "bricolage") {
            try {
                fonteNormal = Typeface.createFromAsset(assets, "fonts/bricolage_400.ttf")
                fonteNegrito = Typeface.createFromAsset(assets, "fonts/bricolage_700.ttf")
            } catch (e: Exception) {
                fonteNormal = null; fonteNegrito = null
            }
        }
        try {
            window.statusBarColor = fundo
            window.navigationBarColor = fundo
        } catch (e: Exception) { }
    }

    private fun fonte(negrito: Boolean): Typeface =
        if (negrito) fonteNegrito ?: Typeface.DEFAULT_BOLD else fonteNormal ?: Typeface.DEFAULT

    private fun aplicarAparencia() {
        carregarAparencia()
        raiz.setBackgroundColor(fundo)
        when (telaAtual) {
            "configuracoes" -> mostrarConfiguracoes()
            "personalizacao" -> mostrarPersonalizacao()
            "downloads" -> mostrarDownloads()
            else -> mostrarInicio()
        }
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
        t.typeface = fonte(negrito)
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
        t.typeface = fonte(true)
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
        b.typeface = fonte(true)
        b.background = fundoArredondado(corFundo, 999)
        b.isAllCaps = false
        b.setPadding(dp(18), dp(8), dp(18), dp(8))
        return b
    }

    private fun estrutura(conteudo: View, abaInferior: String): View {
        val moldura = LinearLayout(this)
        moldura.orientation = LinearLayout.VERTICAL
        moldura.setBackgroundColor(fundo)
        val lpConteudo = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        conteudo.layoutParams = lpConteudo
        moldura.addView(conteudo)
        val barra = LinearLayout(this)
        barra.orientation = LinearLayout.HORIZONTAL
        barra.setBackgroundColor(superficie)
        barra.setPadding(dp(8), dp(8), dp(8), dp(10))
        val itens = listOf(
            "Início" to "inicio", "Downloads" to "downloads", "Configurações" to "configuracoes"
        )
        for ((rotulo, tela) in itens) {
            val b = botao(rotulo, if (tela == abaInferior) destaque else superficie,
                if (tela == abaInferior) Color.WHITE else texto)
            b.layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f)
            b.setOnClickListener {
                when (tela) {
                    "downloads" -> mostrarDownloads()
                    "configuracoes" -> mostrarConfiguracoes()
                    else -> mostrarInicio()
                }
            }
            barra.addView(b)
        }
        moldura.addView(barra)
        return moldura
    }

    private fun mostrarInicio() {
        emDetalhe = false
        telaAtual = "inicio"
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
        tituloBloco.addView(textoView("Descubra o melhor do Android", 14f, textoFraco))
        cabecalho.addView(tituloBloco)
        val btnAdicionar = botao("+ Adicionar", destaque)
        btnAdicionar.setOnClickListener { dialogoAdicionar() }
        cabecalho.addView(btnAdicionar)
        coluna.addView(cabecalho)

        val busca = EditText(this)
        busca.hint = "Buscar apps, jogos, mods e emuladores..."
        busca.setHintTextColor(textoFraco)
        busca.setTextColor(texto)
        busca.textSize = 15f
        busca.typeface = fonte(false)
        busca.background = fundoArredondado(superficie, 999)
        busca.setPadding(dp(18), dp(12), dp(18), dp(12))
        busca.setSingleLine(true)
        val lpBusca = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpBusca.topMargin = dp(16)
        busca.layoutParams = lpBusca
        if (buscaAtual.isNotEmpty()) busca.setText(buscaAtual)
        coluna.addView(busca)

        val abas = listOf("Destaques", "Jogos", "Apps", "Comunidade", "Mods", "Código")
        val faixaAbas = HorizontalScrollView(this)
        faixaAbas.isHorizontalScrollBarEnabled = false
        val linhaAbas = LinearLayout(this)
        linhaAbas.orientation = LinearLayout.HORIZONTAL
        linhaAbas.setPadding(0, dp(14), 0, dp(4))
        for (aba in abas) {
            val chip = botao(aba, if (aba == abaAtual) destaque else superficie,
                if (aba == abaAtual) Color.WHITE else texto)
            val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.rightMargin = dp(8)
            chip.layoutParams = lp
            chip.setOnClickListener {
                abaAtual = aba
                mostrarInicio()
            }
            linhaAbas.addView(chip)
        }
        faixaAbas.addView(linhaAbas)
        coluna.addView(faixaAbas)

        val listaContainer = LinearLayout(this)
        listaContainer.orientation = LinearLayout.VERTICAL
        coluna.addView(listaContainer)

        fun preencher() {
            listaContainer.removeAllViews()
            val todos = catalogo()
            val porBusca = todos.filter {
                buscaAtual.isBlank() || it.nome.contains(buscaAtual, true) ||
                    it.descricao.contains(buscaAtual, true) || it.categoria.contains(buscaAtual, true)
            }
            if (buscaAtual.isNotBlank()) {
                listaContainer.addView(rotuloSecao("Resultados"))
                if (porBusca.isEmpty()) listaContainer.addView(textoVazio("Nenhum aplicativo encontrado."))
                for (app in porBusca) listaContainer.addView(linhaApp(app))
                return
            }
            when (abaAtual) {
                "Jogos" -> {
                    listaContainer.addView(rotuloSecao("Jogos"))
                    val jogos = todos.filter { it.categoria == "Jogos" }
                    if (jogos.isEmpty()) {
                        listaContainer.addView(textoVazio("Nenhum jogo na loja ainda. Toque em + Adicionar para colocar o primeiro."))
                    }
                    for (app in jogos) listaContainer.addView(linhaApp(app))
                }
                "Mods" -> {
                    listaContainer.addView(rotuloSecao("Mods"))
                    val mods = todos.filter { it.categoria == "Mods" }
                    if (mods.isEmpty()) {
                        listaContainer.addView(textoVazio("Nenhum mod na loja ainda. Toque em + Adicionar para colocar o primeiro."))
                    }
                    for (app in mods) listaContainer.addView(linhaApp(app))
                }
                "Comunidade" -> {
                    listaContainer.addView(rotuloSecao("Comunidade"))
                    listaContainer.addView(textoVazio("Aplicativos escolhidos para a comunidade da DroidStore."))
                    for (app in todos.filter { it.destaque }) listaContainer.addView(cartaoComunidade(app))
                }
                "Código" -> {
                    listaContainer.addView(rotuloSecao("Código aberto"))
                    listaContainer.addView(textoVazio("Repositórios dos aplicativos no GitHub."))
                    for (app in todos) listaContainer.addView(linhaCodigo(app))
                }
                "Apps" -> {
                    val categorias = listOf("Todos") + todos.map { it.categoria }.distinct().sorted()
                    val faixa = HorizontalScrollView(this)
                    faixa.isHorizontalScrollBarEnabled = false
                    val linha = LinearLayout(this)
                    linha.orientation = LinearLayout.HORIZONTAL
                    linha.setPadding(0, dp(10), 0, dp(2))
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
                        linha.addView(chip)
                    }
                    faixa.addView(linha)
                    listaContainer.addView(faixa)
                    listaContainer.addView(rotuloSecao(if (categoriaAtual == "Todos") "Todos os aplicativos" else categoriaAtual))
                    val filtrados = todos.filter { categoriaAtual == "Todos" || it.categoria == categoriaAtual }
                    if (filtrados.isEmpty()) listaContainer.addView(textoVazio("Nenhum aplicativo encontrado."))
                    for (app in filtrados) listaContainer.addView(linhaApp(app))
                }
                else -> {
                    val destaques = todos.filter { it.destaque }
                    if (destaques.isNotEmpty()) listaContainer.addView(cartaoHeroi(destaques.first()))
                    listaContainer.addView(rotuloSecao("Tendências da Semana"))
                    val faixa = HorizontalScrollView(this)
                    faixa.isHorizontalScrollBarEnabled = false
                    val linha = LinearLayout(this)
                    linha.orientation = LinearLayout.HORIZONTAL
                    for (app in destaques.drop(1)) linha.addView(cartaoDestaque(app))
                    faixa.addView(linha)
                    listaContainer.addView(faixa)
                    listaContainer.addView(rotuloSecao("Comunidade"))
                    for (app in destaques.take(3)) listaContainer.addView(cartaoComunidade(app))
                    val ultimo = ultimoDownload()
                    if (ultimo != null) {
                        listaContainer.addView(rotuloSecao("Gerenciador de downloads"))
                        listaContainer.addView(cartaoDownload(ultimo))
                    }
                    listaContainer.addView(rotuloSecao("Todos os aplicativos"))
                    for (app in todos) listaContainer.addView(linhaApp(app))
                }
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

        raiz.addView(estrutura(rolagem, "inicio"))
    }

    private fun rotuloSecao(txt: String): TextView {
        val t = textoView(txt, 19f, texto, true)
        t.setPadding(0, dp(20), 0, dp(10))
        return t
    }

    private fun textoVazio(txt: String): TextView {
        val t = textoView(txt, 15f, textoFraco)
        t.setPadding(0, dp(6), 0, dp(14))
        t.setLineSpacing(0f, 1.25f)
        return t
    }

    private fun cartaoHeroi(app: AppDroidStore): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.VERTICAL
        val gradiente = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#123B2A"), Color.parseColor("#0E7490"), Color.parseColor("#1E3A5F"))
        )
        gradiente.cornerRadius = dp(22).toFloat()
        cartao.background = gradiente
        cartao.setPadding(dp(18), dp(16), dp(18), dp(18))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(14)
        cartao.layoutParams = lp
        val selo = textoView("Exclusivo DroidStore", 12f, Color.WHITE, true)
        selo.background = fundoArredondado(verde, 999)
        selo.setPadding(dp(10), dp(4), dp(10), dp(4))
        val linhaSelo = LinearLayout(this)
        linhaSelo.addView(selo)
        cartao.addView(linhaSelo)
        val nome = textoView(app.nome, 26f, Color.WHITE, true)
        nome.setPadding(0, dp(42), 0, dp(2))
        cartao.addView(nome)
        cartao.addView(textoView(app.categoria, 14f, Color.parseColor("#D7E3F4")))
        val btn = botao(if (instalado(app)) "Abrir" else "Instalar", destaque)
        val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44))
        lpBtn.topMargin = dp(14)
        btn.layoutParams = lpBtn
        btn.setOnClickListener { if (instalado(app)) abrirApp(app) else mostrarDetalhe(app) }
        cartao.addView(btn)
        cartao.setOnClickListener { mostrarDetalhe(app) }
        return cartao
    }

    private fun cartaoComunidade(app: AppDroidStore): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.HORIZONTAL
        cartao.gravity = Gravity.CENTER_VERTICAL
        cartao.background = fundoArredondado(superficie, 18)
        cartao.setPadding(dp(14), dp(12), dp(14), dp(12))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(10)
        cartao.layoutParams = lp
        cartao.addView(iconeApp(app, 48))
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.setPadding(dp(12), 0, dp(8), 0)
        bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        bloco.addView(textoView(app.nome, 16f, texto, true))
        val desc = textoView(app.descricao, 13f, textoFraco)
        desc.maxLines = 2
        bloco.addView(desc)
        cartao.addView(bloco)
        cartao.addView(botao(if (instalado(app)) "Abrir" else "Instalar",
            if (instalado(app)) superficie2 else destaque))
        cartao.setOnClickListener { mostrarDetalhe(app) }
        return cartao
    }

    private fun linhaCodigo(app: AppDroidStore): View {
        val linha = linhaApp(app)
        linha.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Cysarnujon/${app.repo}")))
        }
        return linha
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
        telaAtual = "detalhe"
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

        raiz.addView(estrutura(rolagem, "inicio"))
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
                    registrarDownload(app.nome, "Baixado · ${release.tag} · aguardando instalação")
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
                    registrarDownload(app.nome, "Falhou · confira a internet")
                }
            }
        }
    }

    private fun telaSimples(titulo: String, abaInferior: String): LinearLayout {
        raiz.removeAllViews()
        val rolagem = ScrollView(this)
        rolagem.isFillViewport = true
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(16), dp(20), dp(16), dp(28))
        rolagem.addView(coluna)
        coluna.addView(textoView(titulo, 28f, texto, true))
        raiz.addView(estrutura(rolagem, abaInferior))
        return coluna
    }

    private fun itemConfiguracao(
        titulo: String, subtitulo: String, acao: () -> Unit
    ): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.HORIZONTAL
        cartao.gravity = Gravity.CENTER_VERTICAL
        cartao.background = fundoArredondado(superficie, 18)
        cartao.setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(10)
        cartao.layoutParams = lp
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        bloco.addView(textoView(titulo, 17f, texto, true))
        if (subtitulo.isNotEmpty()) bloco.addView(textoView(subtitulo, 13f, textoFraco))
        cartao.addView(bloco)
        cartao.addView(textoView("›", 24f, textoFraco, true))
        cartao.setOnClickListener { acao() }
        return cartao
    }

    private fun mostrarConfiguracoes() {
        emDetalhe = false
        telaAtual = "configuracoes"
        val coluna = telaSimples("Configurações", "configuracoes")
        coluna.addView(itemConfiguracao("Personalização", "Tema branco ou escuro e fonte Bricolage Grotesque") {
            mostrarPersonalizacao()
        })
        coluna.addView(itemConfiguracao("Atualizar o aplicativo", "Versão instalada: ${versaoAtual()}") {
            mostrarAtualizacao()
        })
        coluna.addView(itemConfiguracao("Gerenciador de downloads", "Downloads feitos pela loja") {
            mostrarDownloads()
        })
        coluna.addView(itemConfiguracao("Adicionar aplicativo", "Colocar outro aplicativo seu na loja") {
            dialogoAdicionar()
        })
        coluna.addView(itemConfiguracao("Sobre a DroidStore", "A loja de aplicativos do Fernando") {
            AlertDialog.Builder(this)
                .setTitle("DroidStore")
                .setMessage("Versão ${versaoAtual()}\n\nOs aplicativos do Fernando num lugar só, com instalação e atualização pelo GitHub.")
                .setPositiveButton("Fechar", null)
                .show()
        })
    }

    private fun opcaoEscolha(rotulo: String, selecionada: Boolean, acao: () -> Unit): View {
        val b = botao((if (selecionada) "● " else "○ ") + rotulo,
            if (selecionada) destaque else superficie,
            if (selecionada) Color.WHITE else texto)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
        lp.topMargin = dp(10)
        b.layoutParams = lp
        b.gravity = Gravity.CENTER_VERTICAL
        b.setOnClickListener { acao() }
        return b
    }

    private fun mostrarPersonalizacao() {
        emDetalhe = false
        telaAtual = "personalizacao"
        val coluna = telaSimples("Personalização", "configuracoes")
        val voltar = botao("‹ Configurações", superficie, texto)
        val lpVoltar = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpVoltar.topMargin = dp(12)
        voltar.layoutParams = lpVoltar
        voltar.setOnClickListener { mostrarConfiguracoes() }
        val linhaVoltar = LinearLayout(this)
        linhaVoltar.addView(voltar)
        coluna.addView(linhaVoltar)

        coluna.addView(rotuloSecao("Tema"))
        val temas = listOf(
            "branco" to "Branco", "escuro" to "Escuro", "automatico" to "Automático (segue o aparelho)"
        )
        for ((valor, rotulo) in temas) {
            coluna.addView(opcaoEscolha(rotulo, temaAtual == valor) {
                getSharedPreferences("loja", MODE_PRIVATE).edit().putString("tema", valor).apply()
                aplicarAparencia()
            })
        }
        coluna.addView(rotuloSecao("Fonte"))
        val fontes = listOf(
            "bricolage" to "Bricolage Grotesque", "padrao" to "Padrão do aparelho"
        )
        for ((valor, rotulo) in fontes) {
            coluna.addView(opcaoEscolha(rotulo, fonteAtual == valor) {
                getSharedPreferences("loja", MODE_PRIVATE).edit().putString("fonte", valor).apply()
                aplicarAparencia()
            })
        }
        val previa = textoView("Prévia: DroidStore — Descubra o melhor do Android", 17f, texto, true)
        previa.setPadding(0, dp(22), 0, 0)
        coluna.addView(previa)
    }

    private fun versaoAtual(): String =
        try { packageManager.getPackageInfo(packageName, 0).versionName ?: "1.1" } catch (e: Exception) { "1.1" }

    private fun mostrarAtualizacao() {
        emDetalhe = false
        telaAtual = "configuracoes"
        val coluna = telaSimples("Atualizar o aplicativo", "configuracoes")
        val voltar = botao("‹ Configurações", superficie, texto)
        val lpVoltar = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpVoltar.topMargin = dp(12)
        voltar.layoutParams = lpVoltar
        voltar.setOnClickListener { mostrarConfiguracoes() }
        val linhaVoltar = LinearLayout(this)
        linhaVoltar.addView(voltar)
        coluna.addView(linhaVoltar)
        val info = textoView("Versão instalada: ${versaoAtual()}", 16f, texto)
        info.setPadding(0, dp(18), 0, 0)
        coluna.addView(info)
        val status = textoView("Toque em verificar para procurar uma versão nova no GitHub.", 14f, textoFraco)
        status.setPadding(0, dp(8), 0, 0)
        coluna.addView(status)
        val barra = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        barra.max = 100
        barra.visibility = View.GONE
        val lpBarra = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lpBarra.topMargin = dp(12)
        barra.layoutParams = lpBarra
        coluna.addView(barra)
        val btn = botao("Verificar atualização", destaque)
        val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
        lpBtn.topMargin = dp(16)
        btn.layoutParams = lpBtn
        coluna.addView(btn)
        btn.setOnClickListener {
            val loja = catalogoBase.first { it.repo == "DroidStore" }
            btn.isEnabled = false
            status.text = "Procurando versão nova…"
            thread {
                val release = buscarRelease("DroidStore")
                runOnUiThread {
                    btn.isEnabled = true
                    when {
                        release?.apkUrl == null ->
                            status.text = "Nenhuma versão nova publicada ainda."
                        release.tag.removePrefix("v") == versaoAtual() ->
                            status.text = "Você já está na versão mais recente (${versaoAtual()})."
                        else -> {
                            status.text = "Versão ${release.tag} disponível. Baixando…"
                            baixarEInstalar(loja, btn, status, barra)
                        }
                    }
                }
            }
        }
    }

    private fun verificarAtualizacaoSilenciosa() {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        val agora = System.currentTimeMillis()
        if (agora - prefs.getLong("ultimaVerificacao", 0L) < 24L * 60 * 60 * 1000) return
        prefs.edit().putLong("ultimaVerificacao", agora).apply()
        thread {
            val release = buscarRelease("DroidStore")
            if (release?.apkUrl != null && release.tag.removePrefix("v") != versaoAtual()) {
                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("Versão nova da DroidStore")
                        .setMessage("A versão ${release.tag} está disponível. Atualizar por dentro do aplicativo?")
                        .setPositiveButton("Atualizar") { _, _ -> mostrarAtualizacao() }
                        .setNegativeButton("Depois", null)
                        .show()
                }
            }
        }
    }

    private data class RegistroDownload(val nome: String, val estado: String, val quando: Long)

    private fun registrarDownload(nome: String, estado: String) {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
        val arr = try { JSONArray(prefs.getString("downloads", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
        val novo = JSONArray()
        val o = JSONObject()
        o.put("nome", nome); o.put("estado", estado); o.put("quando", System.currentTimeMillis())
        novo.put(o)
        for (i in 0 until minOf(arr.length(), 19)) novo.put(arr.getJSONObject(i))
        prefs.edit().putString("downloads", novo.toString()).apply()
    }

    private fun downloadsRegistrados(): List<RegistroDownload> {
        val prefs = getSharedPreferences("loja", MODE_PRIVATE)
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

    private fun ultimoDownload(): RegistroDownload? = downloadsRegistrados().firstOrNull()

    private fun cartaoDownload(registro: RegistroDownload): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.VERTICAL
        cartao.background = fundoArredondado(superficie, 18)
        cartao.setPadding(dp(16), dp(14), dp(16), dp(14))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(10)
        cartao.layoutParams = lp
        cartao.addView(textoView(registro.nome, 16f, texto, true))
        cartao.addView(textoView(registro.estado, 13f, textoFraco))
        cartao.setOnClickListener { mostrarDownloads() }
        return cartao
    }

    private fun mostrarDownloads() {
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
            lp.topMargin = dp(10)
            cartao.layoutParams = lp
            coluna.addView(cartao)
        }
        if (lista.isNotEmpty()) {
            val btnLimpar = botao("Limpar lista", superficie2, texto)
            val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
            lpBtn.topMargin = dp(14)
            btnLimpar.layoutParams = lpBtn
            btnLimpar.setOnClickListener {
                getSharedPreferences("loja", MODE_PRIVATE).edit().remove("downloads").apply()
                mostrarDownloads()
            }
            coluna.addView(btnLimpar)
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
            e.typeface = fonte(false)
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
        if (emDetalhe || telaAtual == "personalizacao") {
            if (telaAtual == "personalizacao") mostrarConfiguracoes() else mostrarInicio()
        } else if (telaAtual != "inicio") {
            mostrarInicio()
        } else {
            super.onBackPressed()
        }
    }
}
