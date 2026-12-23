package com.cysarnujon.droidstore

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

// Módulo da barra lateral esquerda: menu com todas as categorias.
// Tocar numa categoria abre as subcategorias ali mesmo; tocar numa
// subcategoria leva para ela na vitrine (aba Apps ou Jogos).

private const val TAG_BARRA_LATERAL = "barra_lateral"

fun MainActivity.fecharBarraLateral(): Boolean {
    val existente = raiz.findViewWithTag<View>(TAG_BARRA_LATERAL) ?: return false
    raiz.removeView(existente)
    return true
}

fun MainActivity.abrirBarraLateral() {
    fecharBarraLateral()
    val todos = catalogo()

    val camada = FrameLayout(this)
    camada.tag = TAG_BARRA_LATERAL
    camada.setBackgroundColor(Color.argb(150, 0, 0, 0))
    camada.setOnClickListener { fecharBarraLateral() }

    val largura = minOf(dp(320), (resources.displayMetrics.widthPixels * 0.86f).toInt())
    val painel = LinearLayout(this)
    painel.orientation = LinearLayout.VERTICAL
    painel.setBackgroundColor(fundo)
    painel.elevation = dp(12).toFloat()
    painel.isClickable = true
    painel.setOnClickListener { }
    camada.addView(
        painel,
        FrameLayout.LayoutParams(largura, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START)
    )

    // Topo do menu: robozinho + DroidStore
    val topo = LinearLayout(this)
    topo.orientation = LinearLayout.HORIZONTAL
    topo.gravity = Gravity.CENTER_VERTICAL
    topo.setPadding(dp(16), dp(18), dp(16), dp(6))
    topo.addView(iconeVetor("robo", verde, 30))
    val nome = textoView("DroidStore", 20f, texto, true)
    nome.setPadding(dp(8), 0, 0, 0)
    topo.addView(nome)
    painel.addView(topo)
    val rotulo = textoView("Categorias", 13f, textoFraco, true)
    rotulo.setPadding(dp(16), dp(8), dp(16), dp(4))
    painel.addView(rotulo)

    val rolagem = ScrollView(this)
    rolagem.isFillViewport = true
    val lista = LinearLayout(this)
    lista.orientation = LinearLayout.VERTICAL
    lista.setPadding(dp(10), dp(2), dp(10), dp(24))
    rolagem.addView(lista)
    painel.addView(
        rolagem,
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
    )

    fun selecionar(categoria: String, subcategoria: String, aba: String) {
        categoriaAtual = categoria
        subcategoriaAtual = subcategoria
        abaAtual = aba
        buscaAtual = ""
        fecharBarraLateral()
        mostrarInicio()
    }

    fun linhaSimples(rotuloLinha: String, quantidade: Int, selecionada: Boolean, acao: () -> Unit): View {
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.gravity = Gravity.CENTER_VERTICAL
        if (selecionada) linha.background = fundoArredondado(superficie2, 12)
        linha.setPadding(dp(10), dp(11), dp(10), dp(11))
        val textoLinha = textoView(rotuloLinha, 15f, texto, selecionada)
        textoLinha.layoutParams =
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        textoLinha.maxLines = 1
        linha.addView(textoLinha)
        if (quantidade > 0) {
            linha.addView(textoView("$quantidade", 12.5f, verde, true))
        }
        linha.setOnClickListener { acao() }
        return linha
    }

    fun secao(titulo: String) {
        val t = textoView(titulo, 13f, textoFraco, true)
        t.setPadding(dp(10), dp(16), dp(10), dp(4))
        lista.addView(t)
    }

    fun grupo(grupo: GrupoCategoria, aba: String) {
        val appsDaCategoria = todos.count { it.categoria == grupo.nome }
        val expandida = categoriaExpandidaLateral == grupo.nome
        val linha = LinearLayout(this)
        linha.orientation = LinearLayout.HORIZONTAL
        linha.gravity = Gravity.CENTER_VERTICAL
        if (categoriaAtual == grupo.nome) linha.background = fundoArredondado(superficie2, 12)
        linha.setPadding(dp(10), dp(11), dp(10), dp(11))
        val textoLinha = textoView(grupo.nome, 15f, texto, categoriaAtual == grupo.nome)
        textoLinha.layoutParams =
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        textoLinha.maxLines = 1
        linha.addView(textoLinha)
        if (appsDaCategoria > 0) {
            val contagem = textoView("$appsDaCategoria", 12.5f, verde, true)
            contagem.setPadding(0, 0, dp(8), 0)
            linha.addView(contagem)
        }
        linha.addView(textoView(if (expandida) "⌄" else "›", 20f, textoFraco, true))
        linha.setOnClickListener {
            categoriaExpandidaLateral = if (expandida) "" else grupo.nome
            abrirBarraLateral()
        }
        lista.addView(linha)
        if (expandida) {
            val subs = listOf("") + grupo.subcategorias
            for (sub in subs) {
                val rotuloSub = if (sub.isEmpty()) "Tudo em ${grupo.nome}" else sub
                val quantidade = todos.count {
                    it.categoria == grupo.nome && (sub.isEmpty() || it.subcategoria == sub)
                }
                val selecionada = categoriaAtual == grupo.nome && subcategoriaAtual == sub
                val linhaSub = linhaSimples(rotuloSub, quantidade, selecionada) {
                    selecionar(grupo.nome, sub, aba)
                }
                linhaSub.setPadding(dp(26), dp(10), dp(10), dp(10))
                lista.addView(linhaSub)
            }
        }
    }

    lista.addView(linhaSimples("Todos os aplicativos", todos.size, categoriaAtual == "Todos") {
        selecionar("Todos", "", "Apps")
    })
    secao("Aplicativos")
    for (grupo in Categorias.aplicativos) grupo(grupo, "Apps")
    secao("Jogos")
    for (grupo in Categorias.jogos) grupo(grupo, "Jogos")

    raiz.addView(
        camada,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        )
    )
    // Entra deslizando da esquerda.
    painel.translationX = -largura.toFloat()
    painel.animate().translationX(0f).setDuration(220).start()
}
