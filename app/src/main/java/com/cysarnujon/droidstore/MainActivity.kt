package com.cysarnujon.droidstore

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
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
import android.widget.ScrollView
import android.widget.TextView

// Núcleo da DroidStore: aparência (tema/fonte), estrutura com barra
// inferior e botão + flutuante, e a vitrine (Destaques, Jogos, Apps,
// Comunidade, Mods, Código). O resto vive em módulos por função:
// Catalogo, Icones, Detalhe, Configuracoes, Downloads, Upload, RedeGitHub.

class MainActivity : Activity() {

    internal var fundo = Color.parseColor("#0B0F14")
    internal var superficie = Color.parseColor("#161D27")
    internal var superficie2 = Color.parseColor("#1E2836")
    internal var texto = Color.parseColor("#F2F5F9")
    internal var textoFraco = Color.parseColor("#9AA7B8")
    internal val destaque = Color.parseColor("#2E7CF6")
    internal val verde = Color.parseColor("#21C17A")
    internal var temaAtual = "escuro"
    internal var fonteAtual = "bricolage"
    private var fonteNormal: Typeface? = null
    private var fonteNegrito: Typeface? = null

    internal lateinit var raiz: FrameLayout
    internal var categoriaAtual = "Todos"
    internal var subcategoriaAtual = ""
    internal var buscaAtual = ""
    internal var emDetalhe = false
    internal var abaAtual = "Destaques"
    internal var telaAtual = "inicio"
    internal var tipoAtual = "Todos"
    internal var categoriaExpandidaLateral = ""
    internal var mensagemBackup = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        carregarAparencia()
        raiz = FrameLayout(this)
        raiz.setBackgroundColor(fundo)
        setContentView(raiz)
        mostrarInicio()
        verificarAtualizacaoSilenciosa()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CODIGO_ESCOLHER_APK && resultCode == RESULT_OK) {
            data?.data?.let { processarApkEscolhido(it) }
        }
        if (requestCode == CODIGO_ESCOLHER_PASTA && resultCode == RESULT_OK) {
            data?.data?.let { processarPastaEscolhida(it) }
        }
        if (requestCode == CODIGO_EXPORTAR_BACKUP && resultCode == RESULT_OK) {
            data?.data?.let { processarExportarBackup(it) }
        }
        if (requestCode == CODIGO_IMPORTAR_BACKUP && resultCode == RESULT_OK) {
            data?.data?.let { processarImportarBackup(it) }
        }
    }

    override fun onBackPressed() {
        if (fecharBarraLateral()) return
        when {
            telaAtual == "personalizacao" -> mostrarConfiguracoes()
            emDetalhe || telaAtual != "inicio" -> mostrarInicio()
            else -> super.onBackPressed()
        }
    }

    // ---------- aparência ----------

    internal fun carregarAparencia() {
        val prefs = getSharedPreferences("loja", Context.MODE_PRIVATE)
        temaAtual = prefs.getString("tema", "escuro") ?: "escuro"
        fonteAtual = prefs.getString("fonte", "bricolage") ?: "bricolage"
        val escuro = when (temaAtual) {
            "branco" -> false
            "automatico" -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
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

    internal fun fonte(negrito: Boolean): Typeface =
        if (negrito) fonteNegrito ?: Typeface.DEFAULT_BOLD else fonteNormal ?: Typeface.DEFAULT

    internal fun aplicarAparencia() {
        carregarAparencia()
        raiz.setBackgroundColor(fundo)
        when (telaAtual) {
            "configuracoes" -> mostrarConfiguracoes()
            "personalizacao" -> mostrarPersonalizacao()
            "downloads" -> mostrarDownloads()
            else -> mostrarInicio()
        }
    }

    // ---------- peças básicas ----------

    internal fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    internal fun fundoArredondado(cor: Int, raio: Int = 16, borda: Int? = null): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.RECTANGLE
        d.cornerRadius = dp(raio).toFloat()
        d.setColor(cor)
        if (borda != null) d.setStroke(dp(1), borda)
        return d
    }

    internal fun textoView(txt: String, tamanho: Float, cor: Int = texto, negrito: Boolean = false): TextView {
        val t = TextView(this)
        t.text = txt
        t.textSize = tamanho
        t.setTextColor(cor)
        t.typeface = fonte(negrito)
        return t
    }

    // Botão compacto, padrão da loja inteira.
    internal fun botao(txt: String, corFundo: Int, corTexto: Int = Color.WHITE): Button {
        val b = Button(this)
        b.text = txt
        b.textSize = 12.5f
        b.setTextColor(corTexto)
        b.typeface = fonte(true)
        b.background = fundoArredondado(corFundo, 999)
        b.isAllCaps = false
        b.maxLines = 1
        b.setSingleLine(true)
        b.minHeight = 0
        b.minimumHeight = 0
        b.minWidth = 0
        b.minimumWidth = 0
        b.setPadding(dp(14), dp(5), dp(14), dp(5))
        return b
    }

    internal fun rotuloSecao(txt: String): TextView {
        val t = textoView(txt, 17f, texto, true)
        t.setPadding(0, dp(20), 0, dp(8))
        return t
    }

    internal fun textoVazio(txt: String): TextView {
        val t = textoView(txt, 14f, textoFraco)
        t.setPadding(0, dp(4), 0, dp(12))
        t.setLineSpacing(0f, 1.25f)
        return t
    }

    // Estrutura: conteúdo + barra inferior compacta + botão + flutuante.
    internal fun estrutura(conteudo: View, abaInferior: String, mostrarMais: Boolean = false): View {
        val moldura = FrameLayout(this)
        moldura.setBackgroundColor(fundo)
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setBackgroundColor(fundo)
        conteudo.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        coluna.addView(conteudo)
        coluna.addView(barraInferior(abaInferior))
        moldura.addView(
            coluna,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        if (mostrarMais) {
            val mais = FrameLayout(this)
            mais.background = fundoArredondado(destaque, 999)
            mais.elevation = dp(6).toFloat()
            val icone = iconeVetor("mais", Color.WHITE, 26)
            val lpIcone = FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER)
            icone.layoutParams = lpIcone
            mais.addView(icone)
            val lp = FrameLayout.LayoutParams(dp(52), dp(52), Gravity.BOTTOM or Gravity.END)
            lp.setMargins(0, 0, dp(16), dp(72))
            mais.layoutParams = lp
            mais.contentDescription = "Adicionar aplicativo ou subir APK"
            mais.setOnClickListener { dialogoAdicionarEscolha() }
            moldura.addView(mais)
        }
        return moldura
    }

    private fun barraInferior(abaInferior: String): View {
        val barra = LinearLayout(this)
        barra.orientation = LinearLayout.HORIZONTAL
        barra.setBackgroundColor(superficie)
        barra.setPadding(dp(8), dp(4), dp(8), dp(6))
        val itens = listOf(
            Triple("Início", "inicio", "inicio"),
            Triple("Downloads", "downloads", "downloads"),
            Triple("Configurações", "configuracoes", "configuracoes")
        )
        for ((rotulo, tela, icone) in itens) {
            val selecionado = tela == abaInferior
            val item = LinearLayout(this)
            item.orientation = LinearLayout.VERTICAL
            item.gravity = Gravity.CENTER_HORIZONTAL
            if (selecionado) item.background = fundoArredondado(superficie2, 14)
            item.setPadding(dp(2), dp(4), dp(2), dp(2))
            item.layoutParams = LinearLayout.LayoutParams(0, dp(50), 1f)
            item.addView(iconeVetor(icone, if (selecionado) verde else textoFraco, 21))
            val nome = textoView(rotulo, 11f, if (selecionado) texto else textoFraco, selecionado)
            nome.gravity = Gravity.CENTER
            nome.maxLines = 1
            nome.setSingleLine(true)
            item.addView(nome)
            item.setOnClickListener {
                when (tela) {
                    "downloads" -> mostrarDownloads()
                    "configuracoes" -> mostrarConfiguracoes()
                    else -> mostrarInicio()
                }
            }
            barra.addView(item)
        }
        return barra
    }

    internal fun telaSimples(titulo: String, abaInferior: String): LinearLayout {
        raiz.removeAllViews()
        val rolagem = ScrollView(this)
        rolagem.isFillViewport = true
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(16), dp(18), dp(16), dp(28))
        rolagem.addView(coluna)
        coluna.addView(textoView(titulo, 26f, texto, true))
        raiz.addView(estrutura(rolagem, abaInferior))
        return coluna
    }

    // ---------- vitrine ----------

    internal fun mostrarInicio() {
        emDetalhe = false
        telaAtual = "inicio"
        raiz.removeAllViews()
        val rolagem = ScrollView(this)
        rolagem.isFillViewport = true
        val coluna = LinearLayout(this)
        coluna.orientation = LinearLayout.VERTICAL
        coluna.setPadding(dp(16), dp(18), dp(16), dp(96))
        rolagem.addView(coluna)

        // Cabeçalho: robozinho + DroidStore bem no centro da parte superior;
        // no canto direito, só o ícone de configurações (engrenagem).
        val cabecalho = FrameLayout(this)
        cabecalho.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        )
        val centro = LinearLayout(this)
        centro.orientation = LinearLayout.HORIZONTAL
        centro.gravity = Gravity.CENTER_VERTICAL
        centro.addView(iconeVetor("robo", verde, 34))
        val titulo = textoView("DroidStore", 24f, texto, true)
        titulo.setPadding(dp(8), 0, 0, 0)
        centro.addView(titulo)
        cabecalho.addView(
            centro,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        val btnMenu = FrameLayout(this)
        btnMenu.background = fundoArredondado(superficie, 999)
        btnMenu.addView(
            iconeVetor("menu", texto, 24),
            FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER)
        )
        btnMenu.contentDescription = "Abrir categorias"
        btnMenu.setOnClickListener { abrirBarraLateral() }
        cabecalho.addView(
            btnMenu,
            FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START or Gravity.CENTER_VERTICAL)
        )
        val btnConfiguracoes = FrameLayout(this)
        btnConfiguracoes.background = fundoArredondado(superficie, 999)
        val iconeConfiguracoes = iconeVetor("configuracoes", texto, 24)
        btnConfiguracoes.addView(
            iconeConfiguracoes,
            FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER)
        )
        btnConfiguracoes.contentDescription = "Configurações"
        btnConfiguracoes.setOnClickListener { mostrarConfiguracoes() }
        cabecalho.addView(
            btnConfiguracoes,
            FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END or Gravity.CENTER_VERTICAL)
        )
        coluna.addView(cabecalho)

        val busca = EditText(this)
        busca.hint = "Buscar apps, jogos, mods e emuladores..."
        busca.setHintTextColor(textoFraco)
        busca.setTextColor(texto)
        busca.textSize = 14f
        busca.typeface = fonte(false)
        busca.background = fundoArredondado(superficie, 999)
        busca.setPadding(dp(18), dp(10), dp(18), dp(10))
        busca.setSingleLine(true)
        val lpBusca = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lpBusca.topMargin = dp(14)
        busca.layoutParams = lpBusca
        if (buscaAtual.isNotEmpty()) busca.setText(buscaAtual)
        coluna.addView(busca)

        val abas = listOf("Destaques", "Jogos", "Apps", "Comunidade", "Mods", "Código")
        val faixaAbas = HorizontalScrollView(this)
        faixaAbas.isHorizontalScrollBarEnabled = false
        val linhaAbas = LinearLayout(this)
        linhaAbas.orientation = LinearLayout.HORIZONTAL
        linhaAbas.setPadding(0, dp(12), 0, dp(2))
        for (aba in abas) {
            val chip = botao(
                aba,
                if (aba == abaAtual) destaque else superficie,
                if (aba == abaAtual) Color.WHITE else texto
            )
            chip.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)
            ).apply { rightMargin = dp(8) }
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
            if (buscaAtual.isNotBlank()) {
                val achados = todos.filter {
                    it.nome.contains(buscaAtual, true) ||
                        it.descricao.contains(buscaAtual, true) ||
                        it.categoria.contains(buscaAtual, true) ||
                        it.subcategoria.contains(buscaAtual, true)
                }
                listaContainer.addView(rotuloSecao("Resultados"))
                if (achados.isEmpty()) listaContainer.addView(textoVazio("Nenhum aplicativo encontrado."))
                for (app in achados) listaContainer.addView(linhaApp(app))
                return
            }
            when (abaAtual) {
                "Jogos" -> preencherJogos(listaContainer, todos)
                "Apps" -> preencherApps(listaContainer, todos)
                "Comunidade" -> preencherComunidade(listaContainer)
                "Mods" -> preencherMods(listaContainer, todos)
                "Código" -> {
                    listaContainer.addView(rotuloSecao("Código aberto"))
                    listaContainer.addView(textoVazio("Repositórios dos aplicativos no GitHub, com licença e permissões na página de cada um."))
                    for (app in todos.filter { !it.ehLocal }) listaContainer.addView(linhaCodigo(app))
                }
                else -> preencherDestaques(listaContainer, todos)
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

        raiz.addView(estrutura(rolagem, "inicio", mostrarMais = true))
    }

    private fun preencherDestaques(container: LinearLayout, todos: List<AppDroidStore>) {
        val destaques = todos.filter { it.destaque }
        if (destaques.isNotEmpty()) container.addView(cartaoHeroi(destaques.first()))
        container.addView(rotuloSecao("Tendências da Semana"))
        val faixa = HorizontalScrollView(this)
        faixa.isHorizontalScrollBarEnabled = false
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        for (app in destaques.drop(1)) linha.addView(cartaoDestaque(app))
        faixa.addView(linha)
        container.addView(faixa)

        container.addView(rotuloSecao("Comunidade"))
        val comentarios = comentariosLocais()
        if (comentarios.isEmpty()) {
            container.addView(
                textoVazio("Avaliações e comentários que você fizer nos aplicativos aparecem aqui, neste aparelho.")
            )
        } else {
            for (c in comentarios.take(3)) container.addView(cartaoComentario(c))
        }

        val ultimo = ultimoDownload()
        if (ultimo != null) {
            container.addView(rotuloSecao("Gerenciador de downloads"))
            container.addView(cartaoDownload(ultimo))
        }
        container.addView(rotuloSecao("Todos os aplicativos"))
        for (app in todos) container.addView(linhaApp(app))
    }

    private fun preencherJogos(container: LinearLayout, todos: List<AppDroidStore>) {
        container.addView(rotuloSecao("Jogos por gênero"))
        container.addView(
            textoVazio("Gêneros da Play Store e do TapTap, cada um com suas subcategorias.")
        )
        for (grupo in Categorias.jogos) {
            container.addView(linhaCategoria(grupo, todos))
        }
    }

    private fun preencherApps(container: LinearLayout, todos: List<AppDroidStore>) {
        container.addView(rotuloSecao("Categorias"))
        container.addView(
            textoVazio("Todas as categorias da Play Store e do F-Droid, sem repetir. Toque numa categoria para abrir as subcategorias.")
        )
        val linhaTodos = linhaCategoriaSimples("Todos os aplicativos", todos.size) {
            categoriaAtual = "Todos"
            subcategoriaAtual = ""
            mostrarInicio()
        }
        container.addView(linhaTodos)
        if (categoriaAtual == "Todos") {
            for (app in todos) container.addView(linhaApp(app))
        }
        for (grupo in Categorias.aplicativos) {
            container.addView(linhaCategoria(grupo, todos))
        }
        container.addView(rotuloSecao("Jogos"))
        for (grupo in Categorias.jogos) {
            container.addView(linhaCategoria(grupo, todos))
        }
    }

    // Linha de categoria: abre subcategorias e os aplicativos certos dela.
    private fun linhaCategoria(grupo: GrupoCategoria, todos: List<AppDroidStore>): View {
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        val appsDaCategoria = todos.filter { it.categoria == grupo.nome }
        val aberta = categoriaAtual == grupo.nome
        val linha = linhaCategoriaSimples(
            grupo.nome,
            appsDaCategoria.size,
            aberta
        ) {
            if (aberta) {
                categoriaAtual = "Todos"
                subcategoriaAtual = ""
            } else {
                categoriaAtual = grupo.nome
                subcategoriaAtual = ""
            }
            mostrarInicio()
        }
        bloco.addView(linha)
        if (aberta) {
            val faixa = HorizontalScrollView(this)
            faixa.isHorizontalScrollBarEnabled = false
            val linhaSubs = LinearLayout(this)
            linhaSubs.orientation = LinearLayout.HORIZONTAL
            linhaSubs.setPadding(0, dp(8), 0, dp(4))
            val subs = listOf("") + grupo.subcategorias
            for (sub in subs) {
                val rotulo = if (sub.isEmpty()) "Tudo" else sub
                val chip = botao(
                    rotulo,
                    if (sub == subcategoriaAtual) destaque else superficie,
                    if (sub == subcategoriaAtual) Color.WHITE else texto
                )
                chip.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)
                ).apply { rightMargin = dp(8) }
                chip.setOnClickListener {
                    subcategoriaAtual = sub
                    mostrarInicio()
                }
                linhaSubs.addView(chip)
            }
            faixa.addView(linhaSubs)
            bloco.addView(faixa)
            val filtrados = appsDaCategoria.filter {
                subcategoriaAtual.isEmpty() || it.subcategoria == subcategoriaAtual
            }
            if (filtrados.isEmpty()) {
                bloco.addView(
                    textoVazio(
                        if (subcategoriaAtual.isEmpty())
                            "Nenhum aplicativo nesta categoria ainda."
                        else "Nenhum aplicativo em $subcategoriaAtual ainda."
                    )
                )
            }
            for (app in filtrados) bloco.addView(linhaApp(app))
        }
        return bloco
    }

    private fun linhaCategoriaSimples(
        nome: String, quantidade: Int, aberta: Boolean = false, acao: () -> Unit
    ): View {
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.gravity = Gravity.CENTER_VERTICAL
        linha.background = fundoArredondado(superficie, 14)
        linha.setPadding(dp(14), dp(11), dp(14), dp(11))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = dp(6)
        linha.layoutParams = lp
        val rotulo = textoView(nome, 15f, texto, true)
        rotulo.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        rotulo.maxLines = 1
        linha.addView(rotulo)
        if (quantidade > 0) {
            val contagem = textoView("$quantidade", 12.5f, verde, true)
            contagem.setPadding(0, 0, dp(8), 0)
            linha.addView(contagem)
        }
        linha.addView(textoView(if (aberta) "⌄" else "›", 20f, textoFraco, true))
        linha.setOnClickListener { acao() }
        return linha
    }

    private fun preencherComunidade(container: LinearLayout) {
        container.addView(rotuloSecao("Comunidade"))
        container.addView(
            textoVazio("Avaliações e comentários feitos neste aparelho. Aplicativo nenhum fica aqui só por ser destaque: comunidade é o que você avalia e comenta.")
        )
        val comentarios = comentariosLocais()
        if (comentarios.isEmpty()) {
            container.addView(
                textoVazio("Nenhum comentário ainda. Abra um aplicativo, dê sua nota e comente.")
            )
        }
        for (c in comentarios) container.addView(cartaoComentario(c))
        val avaliados = catalogo().filter { avaliacaoLocal(it) > 0 }
        if (avaliados.isNotEmpty()) {
            container.addView(rotuloSecao("Você avaliou"))
            for (app in avaliados) container.addView(linhaApp(app))
        }
    }

    private fun preencherMods(container: LinearLayout, todos: List<AppDroidStore>) {
        container.addView(rotuloSecao("Mods"))
        container.addView(
            textoVazio("Separado por tipo: original, premium e modificado. Ao subir um APK ou adicionar pelo GitHub, você marca o tipo.")
        )
        val faixa = HorizontalScrollView(this)
        faixa.isHorizontalScrollBarEnabled = false
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.setPadding(0, dp(4), 0, dp(6))
        for (tipo in listOf("Todos", "Original", "Premium", "Modificado")) {
            val chip = botao(
                tipo,
                if (tipo == tipoAtual) destaque else superficie,
                if (tipo == tipoAtual) Color.WHITE else texto
            )
            chip.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)
            ).apply { rightMargin = dp(8) }
            chip.setOnClickListener {
                tipoAtual = tipo
                mostrarInicio()
            }
            linha.addView(chip)
        }
        faixa.addView(linha)
        container.addView(faixa)
        val filtrados = todos.filter { tipoAtual == "Todos" || it.tipo == tipoAtual }
        if (filtrados.isEmpty()) {
            container.addView(textoVazio("Nenhum aplicativo $tipoAtual na loja ainda."))
        }
        for (app in filtrados) container.addView(linhaApp(app))
    }

    // ---------- cartões e linhas ----------

    private fun cartaoHeroi(app: AppDroidStore): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.VERTICAL
        val gradiente = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#123B2A"), Color.parseColor("#0E7490"), Color.parseColor("#1E3A5F"))
        )
        gradiente.cornerRadius = dp(20).toFloat()
        cartao.background = gradiente
        cartao.setPadding(dp(16), dp(14), dp(16), dp(16))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = dp(12)
        cartao.layoutParams = lp
        val selo = textoView("Exclusivo DroidStore", 11.5f, Color.WHITE, true)
        selo.background = fundoArredondado(verde, 999)
        selo.setPadding(dp(10), dp(3), dp(10), dp(3))
        val linhaSelo = LinearLayout(this)
        linhaSelo.addView(selo)
        cartao.addView(linhaSelo)
        val linhaApp = LinearLayout(this)
        linhaApp.orientation = LinearLayout.HORIZONTAL
        linhaApp.gravity = Gravity.CENTER_VERTICAL
        linhaApp.setPadding(0, dp(26), 0, 0)
        linhaApp.addView(iconeApp(app, 52))
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.setPadding(dp(14), 0, 0, 0)
        bloco.addView(textoView(app.nome, 22f, Color.WHITE, true))
        bloco.addView(textoView("${app.categoria} › ${app.subcategoria}", 13f, Color.parseColor("#D7E3F4")))
        linhaApp.addView(bloco)
        cartao.addView(linhaApp)
        val btn = botao(if (instalado(app)) "Abrir" else "Instalar", destaque)
        btn.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)
        ).apply { topMargin = dp(14) }
        btn.setOnClickListener { if (instalado(app)) abrirApp(app) else mostrarDetalhe(app) }
        cartao.addView(btn)
        cartao.setOnClickListener { mostrarDetalhe(app) }
        return cartao
    }

    private fun cartaoDestaque(app: AppDroidStore): View {
        val cartao = LinearLayout(this)
        cartao.orientation = LinearLayout.VERTICAL
        cartao.background = fundoArredondado(superficie, 18)
        cartao.setPadding(dp(14), dp(14), dp(14), dp(14))
        val lp = LinearLayout.LayoutParams(dp(138), ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.rightMargin = dp(10)
        cartao.layoutParams = lp
        cartao.addView(iconeApp(app, 50))
        val nome = textoView(app.nome, 15f, texto, true)
        nome.setPadding(0, dp(10), 0, dp(1))
        nome.maxLines = 1
        cartao.addView(nome)
        val sub = textoView(app.subcategoria.ifEmpty { app.categoria }, 12f, textoFraco)
        sub.maxLines = 1
        cartao.addView(sub)
        val nota = avaliacaoLocal(app)
        if (nota > 0) {
            val avaliacao = textoView("$nota ★ sua nota", 12f, Color.parseColor("#F5B301"), true)
            avaliacao.setPadding(0, dp(6), 0, 0)
            cartao.addView(avaliacao)
        }
        val btn = botao(if (instalado(app)) "Abrir" else "Instalar",
            if (instalado(app)) superficie2 else destaque,
            if (instalado(app)) texto else Color.WHITE)
        btn.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34)
        ).apply { topMargin = dp(10) }
        btn.setOnClickListener { if (instalado(app)) abrirApp(app) else mostrarDetalhe(app) }
        cartao.addView(btn)
        cartao.setOnClickListener { mostrarDetalhe(app) }
        return cartao
    }

    internal fun linhaApp(app: AppDroidStore): View {
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.gravity = Gravity.CENTER_VERTICAL
        linha.setPadding(dp(4), dp(8), dp(4), dp(8))
        linha.addView(iconeApp(app, 48))
        val bloco = LinearLayout(this)
        bloco.orientation = LinearLayout.VERTICAL
        bloco.setPadding(dp(12), 0, dp(8), 0)
        bloco.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        val nome = textoView(app.nome, 15.5f, texto, true)
        nome.maxLines = 1
        bloco.addView(nome)
        val caminho = if (app.subcategoria.isEmpty()) app.categoria
            else "${app.categoria} › ${app.subcategoria}"
        val cat = textoView(caminho, 12.5f, textoFraco)
        cat.maxLines = 1
        bloco.addView(cat)
        val versao = versaoInstalada(app)
        if (versao != null) {
            bloco.addView(textoView("Instalado · versão $versao", 11.5f, verde))
        }
        linha.addView(bloco)
        val btn = botao(
            if (instalado(app)) "Abrir" else "Instalar",
            if (instalado(app)) superficie2 else destaque,
            if (instalado(app)) texto else Color.WHITE
        )
        btn.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)
        )
        btn.setOnClickListener {
            if (instalado(app)) abrirApp(app) else mostrarDetalhe(app)
        }
        linha.addView(btn)
        linha.setOnClickListener { mostrarDetalhe(app) }
        return linha
    }

    private fun linhaCodigo(app: AppDroidStore): View {
        val linha = linhaApp(app)
        linha.setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${repoRef(app.repo)}"))
            )
        }
        return linha
    }
}
