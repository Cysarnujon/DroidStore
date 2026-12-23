# DroidStore

Loja de aplicativos do Fernando, para Android.

Reúne os aplicativos dele num lugar só, no padrão de organização das lojas
conhecidas: busca, categorias, destaques, página de cada aplicativo com
descrição e botão de instalar ou atualizar.

## Como funciona

- O catálogo já vem com os aplicativos do Fernando (Baixar, Nexa, Teclado
  Barra Pro, TutorialAI, Nexus Music e os demais repositórios dele).
- Tocar num aplicativo abre a página dele: descrição, categoria, repositório
  no GitHub e a versão mais recente publicada.
- Instalar ou atualizar baixa o APK da release mais recente do repositório
  daquele aplicativo e abre a instalação por cima.
- Se o aplicativo ainda não publica release com APK, a DroidStore avisa e abre o
  repositório no GitHub.
- Botão **Adicionar aplicativo** cadastra outro aplicativo pelo nome e pelo
  repositório no GitHub; fica salvo no aparelho.
- A própria DroidStore também está no catálogo e se atualiza pelo mesmo caminho.

## Build

O GitHub Actions gera o APK a cada push na `main` e publica a release
`v<versão>` com o arquivo `droidstore-<versão>.apk`.

## Versão 1.1

- Visual no estilo da referência: busca, abas Destaques, Jogos, Apps,
  Comunidade, Mods e Código, cartão de destaque, tendências, comunidade e
  gerenciador de downloads.
- Aba Configurações com Personalização: tema branco, escuro ou automático e
  fonte Bricolage Grotesque (ou a padrão do aparelho).
- Atualização por dentro do aplicativo, como no Baixar: verifica a release
  mais recente no GitHub, baixa o APK e abre a instalação por cima.
- Assinatura fixa a partir desta versão: quem tinha a 1.0 precisa desinstalar
  uma vez e instalar a 1.1; depois atualiza por cima.

## Versão 1.2

- Correções do teste no aparelho: botões compactos, barra inferior menor
  com ícones desenhados e nome embaixo, robozinho + DroidStore no topo,
  sem botão Adicionar no topo e blocos de Configurações só com o título
  (detalhes só dentro da opção aberta).
- Ícone real de cada aplicativo: do aparelho quando instalado, do
  repositório quando não está.
- Todas as categorias da Play Store, do F-Droid e do TapTap, sem repetir,
  com subcategorias; cada aplicativo só na categoria certa (Comunidade é
  avaliação e comentário, não vitrine de destaques).
- Botão + flutuante acima da barra inferior para subir APK do aparelho
  (fica guardado na loja) ou adicionar pelo GitHub.
- Página do aplicativo com capturas do README, descrição, novidades,
  tamanho, downloads, versões antigas, permissões, licença, código aberto
  e avaliações/comentários salvos neste aparelho.
- Mods separados por tipo: original, premium e modificado.
- Configurações na ordem da pesquisa das lojas: Atualizações, Downloads,
  Personalização, Fontes, Notificações e Sobre — bloco só com o título,
  detalhe dentro. Atualização automática com só Wi-Fi, notificações por
  tipo, apagar APK depois de instalar, pasta de destino, fontes do GitHub
  ligáveis, cache e espaço livre.
- Código separado em módulos por função (catálogo/categorias, ícones,
  detalhe, configurações, downloads, upload e rede), para crescer sem
  misturar tudo num arquivo só.

## Versão 1.3

- Robo­zinho + DroidStore bem no centro da parte superior da página inicial.
- No canto direito superior, botão de configurações só com o ícone de
  engrenagem, sem texto.
- Barra lateral esquerda (botão de menu no canto esquerdo superior) com
  todas as categorias; tocar abre as subcategorias e leva para a categoria
  escolhida.
- Ícone novo do aplicativo, com cara de loja (toldo, vitrine e porta com
  seta de download), adaptativo; desenho próprio, sem copiar a Play Store.

## Versão 1.4

- Configurações ganhou o bloco Backup (só o título, detalhe dentro):
  exportar/importar os dados da loja — favoritos e avaliações, comentários,
  aplicativos adicionados, configurações e os APKs enviados pelo botão +
  (lista e arquivos). O backup completo leva também o APK dos aplicativos
  do catálogo instalados no aparelho, quando legível; ao importar, esses
  APKs ficam guardados na tela de Backup para instalar.
