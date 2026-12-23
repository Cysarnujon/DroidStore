package com.cysarnujon.droidstore

import android.content.pm.PackageManager
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

// Módulo do catálogo: modelo do aplicativo, lista base, categorias e
// persistência local (adicionados pelo GitHub e APKs enviados do aparelho).
// Mexer aqui não mexe nas telas.

data class AppDroidStore(
    val nome: String,
    val repo: String,
    val categoria: String,
    val subcategoria: String = "",
    val descricao: String = "",
    val pacote: String? = null,
    val cor: Int = Color.parseColor("#2E7CF6"),
    val destaque: Boolean = false,
    val adicionado: Boolean = false,
    val tipo: String = "Original", // Original, Premium ou Modificado
    val caminhoApk: String? = null, // APK enviado do aparelho (upload local)
    val versaoLocal: String? = null
) {
    val ehLocal: Boolean get() = caminhoApk != null
}

data class GrupoCategoria(val nome: String, val subcategorias: List<String>)

// Todas as categorias da Play Store (aplicativos e jogos), do F-Droid
// (por função) e do TapTap (gêneros de jogos), sem repetir: o que se
// repete entre as lojas entra uma vez só, e as categorias de função do
// F-Droid viram subcategoria da categoria certa. APKMody não entra aqui.
object Categorias {
    val aplicativos = listOf(
        GrupoCategoria("Arte e design", listOf("Desenho", "Edição de imagem", "Ícones", "Ilustração")),
        GrupoCategoria("Automóveis e veículos", listOf("Carros", "Motos", "Transporte")),
        GrupoCategoria("Beleza", listOf("Cuidados pessoais", "Maquiagem", "Cabelo")),
        GrupoCategoria("Livros e referência", listOf("Leitura", "Criador de livros", "Dicionários", "Biblioteca")),
        GrupoCategoria("Negócios", listOf("Gestão", "Vendas", "Dinheiro", "Escritório")),
        GrupoCategoria("Quadrinhos", listOf("Leitor de quadrinhos", "Mangá", "Webcomics")),
        GrupoCategoria("Comunicação", listOf("Chat", "Chamadas", "Telefone e SMS", "E-mail", "Feed")),
        GrupoCategoria("Namoro", listOf("Relacionamentos", "Encontros")),
        GrupoCategoria("Educação", listOf("Cursos", "Tutorial", "Estudos", "Ciência", "Idiomas", "Escola")),
        GrupoCategoria("Entretenimento", listOf("TV", "Streaming", "Vídeos", "Humor")),
        GrupoCategoria("Eventos", listOf("Ingressos", "Agenda de eventos", "Shows")),
        GrupoCategoria("Finanças", listOf("Banco", "Investimentos", "Pagamentos", "Criptomoedas")),
        GrupoCategoria("Comida e bebida", listOf("Receitas", "Delivery", "Restaurantes")),
        GrupoCategoria("Saúde e fitness", listOf("Exercícios", "Esportes e saúde", "Meditação", "Sono")),
        GrupoCategoria("Casa e lar", listOf("Casa inteligente", "Organização da casa", "Imóveis")),
        GrupoCategoria("Bibliotecas e demonstração", listOf("Bibliotecas", "Demonstrações")),
        GrupoCategoria("Estilo de vida", listOf("Hábitos", "Moda", "Família")),
        GrupoCategoria("Mapas e navegação", listOf("Navegação", "Mapas", "GPS", "Transporte público")),
        GrupoCategoria("Medicina", listOf("Saúde", "Remédios", "Consultas")),
        GrupoCategoria("Música e áudio", listOf("Player de música", "Streaming de música", "Editor de áudio", "Rádio", "Podcasts")),
        GrupoCategoria("Notícias e revistas", listOf("Notícias", "Revistas", "Leitor RSS")),
        GrupoCategoria("Criação de filhos", listOf("Bebês", "Crianças", "Pais e filhos")),
        GrupoCategoria("Personalização", listOf("Temas", "Papéis de parede", "Pacote de ícones", "Fontes", "Launcher")),
        GrupoCategoria("Fotografia", listOf("Câmera", "Editor de fotos", "Galeria")),
        GrupoCategoria("Produtividade", listOf("Notas", "Calendário", "Tarefas", "Documentos", "Escrita", "Mapa mental", "Diagramas", "Organização")),
        GrupoCategoria("Compras", listOf("Lojas", "Ofertas", "Mercado")),
        GrupoCategoria("Social", listOf("Redes sociais", "Comunidade", "Fóruns")),
        GrupoCategoria("Esportes", listOf("Futebol", "Resultados", "Treino")),
        GrupoCategoria("Ferramentas", listOf("Download", "Teclado", "Gerenciador de arquivos", "Loja de aplicativos", "Utilidades", "Segurança", "Sistema", "Configurações", "Conectividade", "Tempo", "Relógio", "Calculadora", "VPN")),
        GrupoCategoria("Viagens e local", listOf("Viagens", "Hotéis", "Voos", "Guias locais")),
        GrupoCategoria("Reprodutores e editores de vídeo", listOf("Player de vídeo", "Editor de vídeo", "Cliente de vídeo", "Multimídia")),
        GrupoCategoria("Clima", listOf("Previsão do tempo", "Radar", "Alertas do tempo")),
        // Categorias de função do F-Droid que não têm par na Play Store:
        GrupoCategoria("Chat de IA", listOf("Chat com IA", "Assistente", "Modelos locais", "Agentes")),
        GrupoCategoria("Desenvolvimento", listOf("Código", "IDE", "Git", "Testes", "Terminal")),
        GrupoCategoria("Internet", listOf("Navegador", "Web", "Privacidade na rede"))
    )

    // Gêneros de jogos da Play Store e do TapTap, sem repetir.
    val jogos = listOf(
        GrupoCategoria("Ação", listOf("Plataforma", "Tiro", "Luta")),
        GrupoCategoria("Aventura", listOf("Exploração", "Aventura gráfica")),
        GrupoCategoria("Arcade", listOf("Fliperama", "Habilidade")),
        GrupoCategoria("Tabuleiro", listOf("Xadrez", "Damas", "Jogos de mesa")),
        GrupoCategoria("Cartas", listOf("Baralho", "Cartas colecionáveis")),
        GrupoCategoria("Cassino", listOf("Roleta", "Slots", "Poker")),
        GrupoCategoria("Casual", listOf("Relaxante", "Toque e jogue")),
        GrupoCategoria("Educacional", listOf("Aprendizado", "Jogos infantis")),
        GrupoCategoria("Jogos de música", listOf("Ritmo", "Dança")),
        GrupoCategoria("Quebra-cabeça", listOf("Lógica", "Combinação")),
        GrupoCategoria("Corrida", listOf("Corrida de carros", "Corrida de motos")),
        GrupoCategoria("RPG", listOf("RPG de ação", "RPG por turnos", "MMORPG")),
        GrupoCategoria("Simulação", listOf("Simulação de vida", "Construção", "Simulador de voo")),
        GrupoCategoria("Jogos de esportes", listOf("Futebol no jogo", "Esportes radicais")),
        GrupoCategoria("Estratégia", listOf("Tempo real", "Por turnos", "Defesa de torre")),
        GrupoCategoria("Trivia", listOf("Perguntas e respostas", "Quiz")),
        GrupoCategoria("Palavras", listOf("Caça-palavras", "Palavras cruzadas"))
    )

    val todas: List<GrupoCategoria> get() = aplicativos + jogos
    fun ehJogo(categoria: String): Boolean = jogos.any { it.nome == categoria }
}

fun catalogoBase(): List<AppDroidStore> = listOf(
    AppDroidStore("Baixar", "Baixar-", "Ferramentas", "Download",
        "Baixa vídeo e música por link: MP4 e MP3, vários sites, histórico com player, temas e fontes, atualização por dentro do aplicativo.",
        "com.cysarnujon.baixar", Color.parseColor("#111111"), destaque = true),
    AppDroidStore("Nexa", "Nexa", "Chat de IA", "Assistente",
        "Assistente pessoal em português: comandos por regra sem depender de IA, autonomia nos aplicativos, rotinas e palavra de ativação local.",
        "com.nexus.nexa", Color.parseColor("#6C4CF1"), destaque = true),
    AppDroidStore("Teclado Barra Pro", "teclado", "Ferramentas", "Teclado",
        "Teclado com barra de comandos, categorias Unicode completas, bibliotecas de ícones, atalhos ao segurar a tecla e controle de TV.",
        "com.meueditor.app", Color.parseColor("#0E7490"), destaque = true),
    AppDroidStore("TutorialAI", "Tutorial", "Educação", "Tutorial",
        "Tutorial com player direto do YouTube dentro do aplicativo, tópicos clicáveis, cursos por matéria e chatbot.",
        "com.nexus.tutorial", Color.parseColor("#B45309"), destaque = true),
    AppDroidStore("Nexus Music", "music-player-android", "Música e áudio", "Player de música",
        "Player de música do aparelho com biblioteca organizada e organizador inteligente.",
        "com.nexus.music", Color.parseColor("#BE185D"), destaque = true),
    AppDroidStore("DroidStore", "DroidStore", "Ferramentas", "Loja de aplicativos",
        "Esta loja: os aplicativos do Fernando num lugar só, com instalação e atualização pelo GitHub.",
        "com.cysarnujon.droidstore", Color.parseColor("#2E7CF6"), destaque = true),
    AppDroidStore("Feedia", "Feedia", "Internet", "Feed", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0369A1")),
    AppDroidStore("TV Canais", "tv-canais-apk", "Entretenimento", "TV", "Canais de TV no celular.", null, Color.parseColor("#7C2D12")),
    AppDroidStore("Pocket Tube", "Pocket-tube-", "Reprodutores e editores de vídeo", "Player de vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#991B1B")),
    AppDroidStore("Pocket Tuber", "Pocket-tuber", "Reprodutores e editores de vídeo", "Player de vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#9F1239")),
    AppDroidStore("YouTube", "YouTube-", "Reprodutores e editores de vídeo", "Cliente de vídeo", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#DC2626")),
    AppDroidStore("Book Maker", "Book-maker", "Livros e referência", "Criador de livros", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#854D0E")),
    AppDroidStore("miMind", "mimind-app", "Produtividade", "Mapa mental", "Mapa mental e organização de ideias.", null, Color.parseColor("#4D7C0F")),
    AppDroidStore("Meus Estudos", "meus-estudos-app", "Educação", "Estudos", "Aplicativo de estudos do Fernando.", null, Color.parseColor("#15803D")),
    AppDroidStore("Navegador 3D", "Cysarnujon-navegador3d", "Internet", "Navegador", "Navegador do Fernando.", null, Color.parseColor("#1D4ED8")),
    AppDroidStore("Produtividade Ecossistema", "produtividade-ecossistema", "Produtividade", "Organização", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0F766E")),
    AppDroidStore("Nexus App", "nexus-app", "Produtividade", "Notas", "Aplicativo de anotações do Fernando.", null, Color.parseColor("#4338CA")),
    AppDroidStore("Nexus Intelligence", "nexus-intelligence", "Chat de IA", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#7E22CE")),
    AppDroidStore("CentralIA", "CentralIA", "Chat de IA", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#6D28D9")),
    AppDroidStore("Gemini Pocket", "gemini-pocket", "Chat de IA", "Chat com IA", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#2563EB")),
    AppDroidStore("VAI", "VAI-", "Chat de IA", "Assistente", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0891B2")),
    AppDroidStore("Draw", "draw", "Arte e design", "Desenho", "Aplicativo de desenho do Fernando.", null, Color.parseColor("#C026D3")),
    AppDroidStore("Word", "word", "Produtividade", "Documentos", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#1E40AF")),
    AppDroidStore("Fluxograma", "Fluxograma-", "Produtividade", "Diagramas", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#0E7490")),
    AppDroidStore("5s", "5s", "Ferramentas", "Utilidades", "Aplicativo do Fernando. Veja o repositório para detalhes.", null, Color.parseColor("#374151")),
    AppDroidStore("Teste", "teste", "Desenvolvimento", "Testes", "Aplicativo de testes do Fernando.", null, Color.parseColor("#4B5563"))
)

fun MainActivity.fontePadraoLigada(): Boolean =
    getSharedPreferences("loja", android.content.Context.MODE_PRIVATE).getBoolean("fonte_cysarnujon", true)

fun MainActivity.catalogo(): List<AppDroidStore> =
    (if (fontePadraoLigada()) catalogoBase() else emptyList()) + appsAdicionados()

fun MainActivity.appsAdicionados(): List<AppDroidStore> {
    val prefs = getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
    val bruto = prefs.getString("apps", "[]") ?: "[]"
    val lista = mutableListOf<AppDroidStore>()
    try {
        val arr = JSONArray(bruto)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            lista.add(
                AppDroidStore(
                    nome = o.optString("nome"),
                    repo = o.optString("repo"),
                    categoria = o.optString("categoria", "Ferramentas"),
                    subcategoria = o.optString("subcategoria", ""),
                    descricao = o.optString("descricao", "Aplicativo adicionado por você."),
                    pacote = o.optString("pacote", "").ifEmpty { null },
                    cor = Color.parseColor("#2E7CF6"),
                    adicionado = true,
                    tipo = o.optString("tipo", "Original"),
                    caminhoApk = o.optString("caminhoApk", "").ifEmpty { null },
                    versaoLocal = o.optString("versaoLocal", "").ifEmpty { null }
                )
            )
        }
    } catch (e: Exception) {
        // lista salva ilegível: volta vazia, sem travar a loja
    }
    return lista
}

fun MainActivity.salvarAdicionado(app: AppDroidStore) {
    val prefs = getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
    val arr = try { JSONArray(prefs.getString("apps", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
    // substitui se já existir o mesmo repositório/pacote local
    val novo = JSONArray()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        if (o.optString("repo") != app.repo) novo.put(o)
    }
    val o = JSONObject()
    o.put("nome", app.nome); o.put("repo", app.repo)
    o.put("categoria", app.categoria); o.put("subcategoria", app.subcategoria)
    o.put("descricao", app.descricao); o.put("tipo", app.tipo)
    app.pacote?.let { o.put("pacote", it) }
    app.caminhoApk?.let { o.put("caminhoApk", it) }
    app.versaoLocal?.let { o.put("versaoLocal", it) }
    novo.put(o)
    prefs.edit().putString("apps", novo.toString()).apply()
}

fun MainActivity.removerAdicionado(app: AppDroidStore) {
    val prefs = getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
    val arr = try { JSONArray(prefs.getString("apps", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
    val novo = JSONArray()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        if (o.optString("repo") != app.repo) novo.put(o)
    }
    prefs.edit().putString("apps", novo.toString()).apply()
    app.caminhoApk?.let { try { java.io.File(it).delete() } catch (e: Exception) { } }
}

fun MainActivity.instalado(app: AppDroidStore): Boolean {
    val pacote = app.pacote ?: return false
    return try {
        packageManager.getPackageInfo(pacote, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

fun MainActivity.versaoInstalada(app: AppDroidStore): String? {
    val pacote = app.pacote ?: return null
    return try {
        packageManager.getPackageInfo(pacote, 0).versionName
    } catch (e: Exception) {
        null
    }
}

// Avaliações e comentários ficam neste aparelho (não há servidor da loja).
fun MainActivity.avaliacaoLocal(app: AppDroidStore): Int =
    getSharedPreferences("loja", android.content.Context.MODE_PRIVATE).getInt("nota_${app.repo}", 0)

fun MainActivity.salvarAvaliacaoLocal(app: AppDroidStore, nota: Int) {
    getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
        .edit().putInt("nota_${app.repo}", nota).apply()
}

data class ComentarioLocal(val appNome: String, val repo: String, val texto: String, val nota: Int, val quando: Long)

fun MainActivity.comentariosLocais(): List<ComentarioLocal> {
    val prefs = getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
    val lista = mutableListOf<ComentarioLocal>()
    try {
        val arr = JSONArray(prefs.getString("comentarios", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            lista.add(ComentarioLocal(o.optString("app"), o.optString("repo"), o.optString("texto"), o.optInt("nota"), o.optLong("quando")))
        }
    } catch (e: Exception) { }
    return lista
}

fun MainActivity.salvarComentarioLocal(app: AppDroidStore, texto: String) {
    val prefs = getSharedPreferences("loja", android.content.Context.MODE_PRIVATE)
    val arr = try { JSONArray(prefs.getString("comentarios", "[]") ?: "[]") } catch (e: Exception) { JSONArray() }
    val novo = JSONArray()
    val o = JSONObject()
    o.put("app", app.nome); o.put("repo", app.repo); o.put("texto", texto)
    o.put("nota", avaliacaoLocal(app)); o.put("quando", System.currentTimeMillis())
    novo.put(o)
    for (i in 0 until minOf(arr.length(), 99)) novo.put(arr.getJSONObject(i))
    prefs.edit().putString("comentarios", novo.toString()).apply()
}
