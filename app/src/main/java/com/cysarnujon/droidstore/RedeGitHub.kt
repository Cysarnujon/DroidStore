package com.cysarnujon.droidstore

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Módulo de rede: tudo que busca dados reais no GitHub (releases, versões
// antigas, tamanho, downloads, novidades, licença, capturas do README,
// permissões do manifesto). Nada aqui inventa número.

data class ReleaseInfo(
    val tag: String,
    val apkUrl: String?,
    val nomeArquivo: String?,
    val tamanhoBytes: Long = 0,
    val downloads: Int = 0,
    val novidades: String = "",
    val publicadaEm: String = ""
)

data class RepoInfo(
    val descricao: String?,
    val linguagem: String?,
    val licenca: String?,
    val estrelas: Int,
    val atualizadoEm: String
)

fun repoRef(repo: String): String = if (repo.contains("/")) repo else "Cysarnujon/$repo"

private fun buscarTexto(url: String, accept: String = "application/vnd.github+json"): String? {
    var conexao: HttpURLConnection? = null
    return try {
        conexao = URL(url).openConnection() as HttpURLConnection
        conexao.setRequestProperty("Accept", accept)
        conexao.setRequestProperty("User-Agent", "DroidStore-Fernando")
        conexao.connectTimeout = 12000
        conexao.readTimeout = 12000
        if (conexao.responseCode != 200) return null
        conexao.inputStream.bufferedReader().readText()
    } catch (e: Exception) {
        null
    } finally {
        conexao?.disconnect()
    }
}

private fun releaseDeJson(json: JSONObject): ReleaseInfo {
    val tag = json.optString("tag_name", "")
    var apkUrl: String? = null
    var nomeArquivo: String? = null
    var tamanho = 0L
    var downloads = 0
    val assets = json.optJSONArray("assets")
    if (assets != null) {
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            downloads += a.optInt("download_count", 0)
            val nome = a.optString("name", "")
            if (apkUrl == null && nome.endsWith(".apk", true)) {
                apkUrl = a.optString("browser_download_url")
                nomeArquivo = nome
                tamanho = a.optLong("size", 0)
            }
        }
    }
    return ReleaseInfo(
        tag = tag,
        apkUrl = apkUrl,
        nomeArquivo = nomeArquivo,
        tamanhoBytes = tamanho,
        downloads = downloads,
        novidades = json.optString("body", "").trim(),
        publicadaEm = json.optString("published_at", "").take(10)
    )
}

fun buscarRelease(repo: String): ReleaseInfo? {
    val corpo = buscarTexto("https://api.github.com/repos/${repoRef(repo)}/releases/latest") ?: return null
    return try { releaseDeJson(JSONObject(corpo)) } catch (e: Exception) { null }
}

// Versões antigas: todas as releases publicadas, da mais nova para a antiga.
fun buscarReleases(repo: String): List<ReleaseInfo> {
    val corpo = buscarTexto("https://api.github.com/repos/${repoRef(repo)}/releases?per_page=20") ?: return emptyList()
    val lista = mutableListOf<ReleaseInfo>()
    try {
        val arr = JSONArray(corpo)
        for (i in 0 until arr.length()) lista.add(releaseDeJson(arr.getJSONObject(i)))
    } catch (e: Exception) { }
    return lista
}

fun buscarRepoInfo(repo: String): RepoInfo? {
    val corpo = buscarTexto("https://api.github.com/repos/${repoRef(repo)}") ?: return null
    return try {
        val json = JSONObject(corpo)
        val licenca = json.optJSONObject("license")?.optString("spdx_id", "")?.ifEmpty { null }
        RepoInfo(
            descricao = json.optString("description", "").ifEmpty { null },
            linguagem = json.optString("language", "").ifEmpty { null },
            licenca = if (licenca == "NOASSERTION") null else licenca,
            estrelas = json.optInt("stargazers_count", 0),
            atualizadoEm = json.optString("pushed_at", "").take(10)
        )
    } catch (e: Exception) { null }
}

// Capturas: imagens que o próprio README do repositório mostra.
// Se o README não tem imagem, volta vazio (a tela avisa, sem inventar).
fun buscarCapturas(repo: String): List<String> {
    val corpo = buscarTexto(
        "https://api.github.com/repos/${repoRef(repo)}/readme",
        "application/vnd.github.raw+json"
    ) ?: return emptyList()
    val urls = mutableListOf<String>()
    val padraoMd = Regex("""!\[[^\]]*]\(([^)\s]+)""")
    val padraoHtml = Regex("""<img[^>]+src=["']([^"']+)["']""")
    for (m in padraoMd.findAll(corpo) + padraoHtml.findAll(corpo)) {
        var u = m.groupValues[1].trim()
        if (u.contains("badge") || u.contains("shields.io")) continue
        if (!u.startsWith("http")) {
            u = "https://raw.githubusercontent.com/${repoRef(repo)}/main/" + u.removePrefix("./").removePrefix("/")
        }
        if (u !in urls) urls.add(u)
        if (urls.size >= 8) break
    }
    return urls
}

// Permissões declaradas no AndroidManifest do repositório (quando o
// aplicativo não está instalado para ler direto do aparelho).
fun buscarPermissoesDoRepo(repo: String): List<String> {
    val corpo = buscarTexto("https://raw.githubusercontent.com/${repoRef(repo)}/main/app/src/main/AndroidManifest.xml")
        ?: return emptyList()
    val lista = mutableListOf<String>()
    val padrao = Regex("""uses-permission[^>]*android:name="([^"]+)"""")
    for (m in padrao.findAll(corpo)) {
        val nome = m.groupValues[1].substringAfterLast(".")
        if (nome !in lista) lista.add(nome)
    }
    return lista
}

fun formatarTamanho(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0)).replace(".", ",")
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}
