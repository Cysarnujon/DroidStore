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
