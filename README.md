# Pokédex — Jetpack Compose & PokéAPI

Aplicativo Android desenvolvido em **Kotlin** e **Jetpack Compose** como projeto de conclusão de curso no **SENAI Jandira** (concluído em **14/12**), por **Matheus Lucas**. O app consome dados da **PokéAPI** e oferece exploração paginada, filtro por geração e tipo, busca global, detalhes completos (status, cadeia evolutiva incluindo formas Mega, golpes com detalhes e tradução), favoritos e montagem/gerenciamento de times de até 6 Pokémon.

---

## Funcionalidades

- **Exploração & Paginação:** listagem inicial carregada em lotes com rolagem infinita (`LazyVerticalGrid`), estados de carregamento com *skeleton* e navegação para a tela de detalhes.
- **Filtro por Geração e Tipo:** seleção de gerações (incluindo *Todas* e gerações específicas via *offset* e *limit*) e chips de filtragem por tipo traduzido para o português.
- **Busca Global:** pesquisa por nome ou número da Pokédex (`#493` ou `493`).
- **Tela de Detalhes (`PokemonDetailScreen`):**
  - Cabeçalho dinâmico com cores adaptadas aos tipos do Pokémon e marca d'água de Pokébola.
  - Abas **Sobre** (descrição, altura, peso e habilidades), **Status** (barras animadas e soma total base), **Evoluções** (cadeia evolutiva e formas Mega clicáveis) e **Moves** (filtro por *Por Nível*, *TM* e *Todos*, com `ModalBottomSheet` exibindo poder, PP, precisão, categoria e descrição).
  - Botões rápidos para **Favoritar** e **Gerenciar Times** diretamente na tela de detalhes.
- **Favoritos e Times (até 6 Pokémon):**
  - Persistência local de favoritos (`FavoritesManager`) e times (`TeamsManager`).
  - Criação, seleção e exclusão de times com confirmação (`AlertDialog`), alternância de integrantes respeitando o limite máximo de **6 Pokémon** por time, faixa visual com os 6 slots na aba de Favoritos e busca/carregamento em lotes dentro do `TeamManagerBottomSheet`.

---

## Arquitetura e Tecnologias

- **Linguagem & UI:** Kotlin, Jetpack Compose, Material 3, navegação com Navigation Compose e carregamento de imagens com Coil (`AsyncImage`).
- **Arquitetura & Estado:** padrão MVVM com `StateFlow` / `combine` no `PokedexViewModel` e `PokemonRepository` centralizando acesso à API, tradução/formatação de dados e controle de concorrência (`Semaphore` e cache em memória).
- **Rede e Dados Locais:** Retrofit para comunicação com a [PokéAPI](https://pokeapi.co/), tradução de descrições (`DescriptionTranslator`) e persistência local com `FavoritesManager` e `TeamsManager`.

---

## Estrutura do Projeto

```text
app/src/main/java/com/example/pokedex/
├── MainActivity.kt              # Configuração da navegação e injeção das dependências
├── data/
│   ├── local/                   # FavoritesManager e TeamsManager
│   ├── remote/                  # PokeApiService, RetrofitClient e DTOs
│   └── repository/              # PokemonRepository
├── model/                     # Pokemon, PokemonDetail, PokemonTeam, MoveDetailInfo, etc.
├── screen/                    # CapaPokedexScreen, IniciarPokedex, PokemonDetailScreen, TeamManagerBottomSheet
├── service/                   # Generation, DescriptionTranslator
├── ui/theme/                  # PokedexColors e tema do app
└── viewmodel/                 # PokedexViewModel e PokedexViewModelFactory

```
---


## Download (APK)

Você pode baixar e testar o aplicativo diretamente no seu celular Android, sem precisar da Play Store:

- **[Baixar Pokédex v1.0.1 (.apk)](https://github.com/suehtam6/POKEDEX/releases/download/v1.0.1/pokedexV1.0.1.apk)**

Ou escaneie o QR Code abaixo com a câmera do celular:

<p align="center">
  <img src="docs/qr-code.png" alt="QR Code para download do APK da Pokédex" width="200" />
</p>

> **Aviso de instalação:** Como o app não vem da Play Store, ao abrir o arquivo baixado o Android pode pedir permissão uma única vez para **instalar apps de fontes desconhecidas**. Basta confirmar e concluir a instalação.




---

## Como Executar

Clone o repositório e abra o projeto no Android Studio.

Aguarde a sincronização do Gradle e garanta que o dispositivo ou emulador tenha acesso à internet para consultar a PokéAPI.

Execute o app em um dispositivo ou emulador Android (Run 'app').

---

## Autor
- ### Matheus Lucas

- Ex-aluno do SENAI Jandira — Formado em 14/12.

