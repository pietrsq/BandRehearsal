# BandRehearsal

Aplicativo Android (Kotlin + Jetpack Compose) para organizar o **repertório de ensaio de uma banda**:
listar as músicas, abrir os detalhes de cada uma com um **metrônomo visual**, registrar BPM, tom e
anotações do ensaio e marcar quais músicas já estão ensaiadas.

## Pré-requisitos

- **Android Studio** recente, com suporte ao Android Gradle Plugin **9.4.0**
  (se a versão for antiga, o próprio Android Studio avisa e oferece a atualização).
- **JDK 17 ou superior** (o JDK que acompanha o Android Studio já serve).
- **Android SDK Platform 36** (o Android Studio oferece instalar automaticamente na primeira sincronização).
- Emulador ou aparelho com **Android 8.0 (API 26) ou superior**.
- **Conexão com a internet** na primeira sincronização (download do Gradle 9.6.0 e das dependências).

Não há chaves de API, senhas nem arquivo `secrets.properties`: o app funciona 100% offline e
nenhum dado sensível é usado ou gravado em log.

## Como compilar e executar

1. Clone o repositório e abra a pasta `BandRehearsal` no Android Studio
   (`File > Open`). Aguarde o *Gradle sync* terminar.
2. Escolha um emulador ou aparelho e clique em **Run ▶** (módulo `app`).

Pela linha de comando (a partir da raiz do projeto):

```bash
./gradlew assembleDebug        # Linux / macOS
gradlew.bat assembleDebug      # Windows
```

O APK é gerado em `app/build/outputs/apk/debug/`.

## O que o app faz (e onde está no código)

| Requisito | Implementação |
|---|---|
| 3 telas em Compose, sem XML de layout | `SongListScreen`, `SongDetailScreen`, `AddSongScreen` em `ui/screens/` |
| Lista com `LazyColumn` | `SongsList` em `SongListScreen.kt` |
| `ViewModel` | `SongsViewModel` expõe `StateFlow<SongsUiState>` e recebe as ações do usuário |
| Coroutines | Leitura/gravação em `Dispatchers.IO` (`SongsRepository`) e o metrônomo (`LaunchedEffect` + `delay`) |
| Estados da operação assíncrona | `SongsUiState`: `Loading`, `Empty`, `Success` e `Error` (cada um com sua tela) |
| Navigation 3, Activity única | `NavDisplay` + `NavKey` em `ui/navigation/AppNavigation.kt`; só existe `MainActivity` |
| Valores opcionais | `Song.bpm: Int?`, `Song.key: String?`, `Song.notes: String?` |
| `kotlinx.serialization` | `SongDto` (`@Serializable`) é gravado/lido como JSON em `setlist.json`; o repertório inicial vem de `assets/initial_setlist.json` |

A tela de detalhes recebe **apenas o id** da música pela rota (`SongDetailRoute(songId)`).
O modelo de domínio (`Song`) é separado do modelo de persistência (`SongDto`).

## Como ver cada estado da lista

No menu **⋮** da tela principal:

- **Simular erro de carregamento** → estado `Error` (com botões *Tentar novamente* e *Restaurar repertório inicial*).
- **Esvaziar repertório** → estado `Empty`.
- **Restaurar repertório inicial** → volta ao conjunto de músicas padrão.
- O botão de recarregar (↻) mostra o estado `Loading` por alguns instantes antes da lista.

## Estrutura

```
app/src/main/java/com/example/bandrehearsal/
├── MainActivity.kt              # única Activity
├── domain/                      # Song, Bpm
├── data/                        # SongDto, SongsRepository (JSON em disco)
└── ui/
    ├── SongsViewModel.kt, SongsUiState.kt
    ├── navigation/AppNavigation.kt
    ├── screens/                 # as 3 telas
    └── theme/Theme.kt
```
