package com.cysarnujon.droidstore

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import java.io.File

// Módulo de adicionar: subir APK do aparelho (botão + flutuante) ou
// cadastrar aplicativo pelo repositório no GitHub.

const val CODIGO_ESCOLHER_APK = 4101

fun MainActivity.dialogoAdicionarEscolha() {
    AlertDialog.Builder(this)
        .setTitle("Adicionar à DroidStore")
        .setItems(arrayOf("Subir APK do aparelho", "Adicionar pelo GitHub")) { _, qual ->
            if (qual == 0) escolherApkDoAparelho() else dialogoAdicionar()
        }
        .setNegativeButton("Cancelar", null)
        .show()
}

fun MainActivity.escolherApkDoAparelho() {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
    intent.addCategory(Intent.CATEGORY_OPENABLE)
    intent.type = "*/*"
    intent.putExtra(
        Intent.EXTRA_MIME_TYPES,
        arrayOf("application/vnd.android.package-archive", "application/octet-stream")
    )
    try {
        startActivityForResult(intent, CODIGO_ESCOLHER_APK)
    } catch (e: Exception) {
        Toast.makeText(this, "Não consegui abrir o seletor de arquivos.", Toast.LENGTH_SHORT).show()
    }
}

// Recebe o APK escolhido, guarda uma cópia na loja e cadastra o aplicativo.
fun MainActivity.processarApkEscolhido(uri: Uri) {
    try {
        val pasta = File(filesDir, "apks")
        pasta.mkdirs()
        val temporario = File(cacheDir, "upload-temporario.apk")
        val entrada = contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("sem leitura")
        entrada.use { input ->
            temporario.outputStream().use { saida -> input.copyTo(saida) }
        }
        val info = packageManager.getPackageArchiveInfo(temporario.absolutePath, 0)
        if (info == null || info.packageName == null) {
            Toast.makeText(this, "Esse arquivo não é um APK válido.", Toast.LENGTH_LONG).show()
            return
        }
        val pacote = info.packageName
        val destino = File(pasta, "$pacote.apk")
        temporario.copyTo(destino, overwrite = true)
        temporario.delete()
        info.applicationInfo?.sourceDir = destino.absolutePath
        info.applicationInfo?.publicSourceDir = destino.absolutePath
        val nome = info.applicationInfo?.loadLabel(packageManager)?.toString()
            ?.ifEmpty { pacote } ?: pacote
        val versao = info.versionName ?: ""
        escolherCategoriaETipo(nome) { categoria, subcategoria, tipo ->
            val app = AppDroidStore(
                nome = nome,
                repo = "local:$pacote",
                categoria = categoria,
                subcategoria = subcategoria,
                descricao = "APK enviado do aparelho para a DroidStore.",
                pacote = pacote,
                cor = Color.parseColor("#2E7CF6"),
                adicionado = true,
                tipo = tipo,
                caminhoApk = destino.absolutePath,
                versaoLocal = versao
            )
            salvarAdicionado(app)
            Toast.makeText(this, "$nome adicionado à loja.", Toast.LENGTH_SHORT).show()
            mostrarDetalhe(app)
        }
    } catch (e: Exception) {
        Toast.makeText(this, "Não consegui ler esse APK.", Toast.LENGTH_LONG).show()
    }
}

fun MainActivity.escolherCategoriaETipo(
    titulo: String,
    aoEscolher: (categoria: String, subcategoria: String, tipo: String) -> Unit
) {
    val grupos = Categorias.todas
    AlertDialog.Builder(this)
        .setTitle("$titulo — categoria")
        .setItems(grupos.map { it.nome }.toTypedArray()) { _, qual ->
            val grupo = grupos[qual]
            AlertDialog.Builder(this)
                .setTitle("${grupo.nome} — subcategoria")
                .setItems(grupo.subcategorias.toTypedArray()) { _, qualSub ->
                    val sub = grupo.subcategorias[qualSub]
                    AlertDialog.Builder(this)
                        .setTitle("$titulo — tipo")
                        .setItems(arrayOf("Original", "Premium", "Modificado")) { _, qualTipo ->
                            aoEscolher(grupo.nome, sub, arrayOf("Original", "Premium", "Modificado")[qualTipo])
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        .setNegativeButton("Cancelar", null)
        .show()
}

fun MainActivity.dialogoAdicionar() {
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
    val campoRepo = campo("Repositório no GitHub (ex.: Baixar- ou dono/repo)")
    val campoDescricao = campo("Descrição curta")
    var categoriaEscolhida = "Ferramentas"
    var subEscolhida = "Utilidades"
    var tipoEscolhido = "Original"
    val btnCategoria = botao("Categoria: Ferramentas › Utilidades", superficie2, texto)
    val lpBtn = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38))
    lpBtn.topMargin = dp(10)
    btnCategoria.layoutParams = lpBtn
    btnCategoria.setOnClickListener {
        escolherCategoriaETipo("Aplicativo") { categoria, sub, tipo ->
            categoriaEscolhida = categoria
            subEscolhida = sub
            tipoEscolhido = tipo
            btnCategoria.text = "Categoria: $categoria › $sub · $tipo"
        }
    }
    coluna.addView(btnCategoria)
    AlertDialog.Builder(this)
        .setTitle("Adicionar pelo GitHub")
        .setView(coluna)
        .setPositiveButton("Adicionar") { _, _ ->
            val nome = campoNome.text.toString().trim()
            val repo = campoRepo.text.toString().trim().removePrefix("https://github.com/").removeSuffix("/")
            if (nome.isEmpty() || repo.isEmpty()) {
                Toast.makeText(this, "Preencha nome e repositório.", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            val descricao = campoDescricao.text.toString().trim()
                .ifEmpty { "Aplicativo adicionado por você." }
            salvarAdicionado(
                AppDroidStore(
                    nome, repo, categoriaEscolhida, subEscolhida, descricao, null,
                    Color.parseColor("#2E7CF6"), adicionado = true, tipo = tipoEscolhido
                )
            )
            categoriaAtual = "Todos"
            mostrarInicio()
            Toast.makeText(this, "$nome adicionado à loja.", Toast.LENGTH_SHORT).show()
        }
        .setNegativeButton("Cancelar", null)
        .show()
}
