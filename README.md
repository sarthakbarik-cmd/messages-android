# Messages

**Two phones. One inbox.**

Messages is a planned native Android default SMS app for people who carry separate personal and work phones. It brings SMS from trusted Android devices into one inbox and derives financial activity on-device from available messages.

Phase 1 provides a native Compose foundation. The first Phase 2 slice adds a local SMS draft editor that opens the current texting app with the draft. You send the text from that app. Local carrier send and receive, the inbox and the default-SMS role are still part of the Phase 2 work. The intended public repository is `messages-android`, the application ID is `in.shopodisha.messages`, and the minimum supported version is Android 10 (API 29). The project uses Apache-2.0. See [LICENSE](LICENSE).

## Open in Android Studio

Clone the public repository and check out `phase-1-native-foundation`, or open the existing local checkout. Select Android Studio’s bundled JDK 25 as the Gradle JDK. The project uses Android SDK Platform 37, Build Tools 36.0.0 and a pinned Gradle wrapper. Run the app on a device with API 29 or higher.

From a terminal with the JDK and Android SDK configured, run `./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug :app:testDebugUnitTest`. On a connected test device, run `./gradlew :app:connectedDebugAndroidTest` to execute the Compose launch smoke test.

## Project handover

1. Read the [approved product requirements and open decisions](docs/PRODUCT.md).
2. Use the [master Codex initiation prompt](CODEX_INITIATION.md) in a future Codex chat with this bundle available.
3. Use the same local project folder in Codex and Android Studio. Use Android Studio for SDK setup, Gradle sync, builds, debugging and physical-device testing.
4. On the Apple M1 Mac with 8 GB of memory, favour the two physical phones for carrier and background testing. Use an API 29 emulator or physical device for minimum-version coverage. A suggested future location is `~/Developer/messages-android/`.

## Project references

| Document | Coverage |
| --- | --- |
| [AGENTS.md](AGENTS.md) | Standing instructions for Codex |
| [Product](docs/PRODUCT.md) | Approved baseline and decision register |
| [Design](docs/DESIGN.md) | Visual language, screens and interaction states |
| [Phase 0 review](docs/PHASE_0_REVIEW.md) | Architecture decisions and Phase 1 acceptance criteria |
| [Architecture](docs/ARCHITECTURE.md) | Android and Firebase responsibilities |
| [Security](docs/SECURITY.md) | Threat model and review gates |
| [Sync](docs/SYNC_PROTOCOL.md) | Behavioural contract and retention |
| [Classification](docs/CLASSIFICATION.md) | Local organiser and finance rules |
| [Testing](docs/TESTING.md) | Automation and two-phone release evidence |
| [Google Play](docs/PLAY_STORE.md) | Release and policy checks |
| [Roadmap](docs/ROADMAP.md) | Milestones and acceptance gates |
| [Design references](design/references/README.md) | Original asset provenance and placement |
| [Contributing](CONTRIBUTING.md) | Public collaboration |
| [Reporting vulnerabilities](SECURITY.md) | Private reporting process |
| [Changelog](CHANGELOG.md) | Release history |

The Markdown files contain the product decisions and requirements needed to work on this project.
