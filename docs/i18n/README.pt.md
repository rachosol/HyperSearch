<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="Logo do HyperSearch" />

# HyperSearch

**Busca universal translúcida no estilo Spotlight criada para Xiaomi HyperOS e Android.**

[![Plataforma](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Licença](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#autor-e-licença)
[![Último Release](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <strong>Português</strong> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## Capturas de tela

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="Tela inicial translúcida do HyperSearch" /><br />
      <sub><strong>Início Spotlight Translúcido</strong><br />Tela inicial limpa sobre o papel de parede desfocado</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="Resultados instantâneos do HyperSearch" /><br />
      <sub><strong>Busca Universal Instantânea</strong><br />Apps, 106 ajustes do HyperOS, arquivos e calculadora</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="Configurações e fontes do HyperSearch" /><br />
      <sub><strong>Fontes e Configurações</strong><br />Tema, pastas SAF, assistente e opções de teclado</sub>
    </td>
  </tr>
</table>
</div>

---

## Principais recursos

- **Motor de busca em RAM (<5 ms):** Cache pré-normalizado em memória para aplicativos instalados e ajustes do sistema combinado com índice local de texto completo **Room FTS4** para contatos e arquivos.
- **Interface translúcida limpa estilo Spotlight:** Desfoque nativo entre janelas no Android 12+ (`windowBlurBehindRadius`), superfícies Material 3 foscas e ícone circular do app ao lado do título no cabeçalho superior. Sem texto digitado, a área inferior permanece limpa, exibindo apenas o cabeçalho, a barra de busca, os filtros de categoria e o histórico recente opcional.
- **106 ajustes e submenus profundos do HyperOS e Android:** Acesse instantaneamente **Aplicativos padrão** (navegador, iniciador, telefone, SMS, galeria, música, e-mail, assistente digital, abertura de links), Apps duplos, Início automático em segundo plano, Bloqueio de apps, Permissões, Conectividade, Tela/120Hz/AOD, Som/Dolby Atmos, Centro de controle, Tela inicial, Segurança/Biometria, Bateria/Desempenho, Extensão de memória e Opções do desenvolvedor—com sinônimos multilíngues e *fallback* anti-crash.
- **Integração nativa ao sistema:**
  - **Assistente digital padrão:** Abra pelo botão liga/desliga ou gesto de assistente (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Bloco no Centro de controle:** Adicione o atalho *Pesquisar com HyperSearch* diretamente ao Centro de controle do HyperOS.
  - **Atalhos do ícone (App Shortcuts):** Pressione e segure o ícone para abrir Busca universal, Ajustes do HyperOS ou Arquivos indexados.
- **Contatos, arquivos SAF, calculadora e voz:** Busque contatos para ligar ou enviar SMS rapidamente, indexe pastas ou arquivos específicos via Storage Access Framework (incluindo *Downloads*), resolva cálculos em linha (toque para copiar) ou pesquise por voz.
- **Personalizável e multilíngue:** Alterne entre temas translúcidos **Automático**, **Escuro** e **Claro**, controle a abertura automática do teclado e use localização completa em **10 idiomas** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **Privacidade 100% local:** Sem busca na web, sem permissão de internet, sem telemetria nem rastreadores.

---

## Permissões e Privacidade

O HyperSearch processa **100% dos dados localmente no seu dispositivo**. Ele **não** solicita a permissão `INTERNET` e nunca envia pesquisas, contatos ou metadados de arquivos para servidores externos.

| Permissão / Mecanismo | Tipo | Finalidade | Opcional? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Tempo de execução | Pesquisar contatos por nome ou número e iniciar chamadas ou SMS diretamente. | Sim |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | Acionado pelo usuário | Indexar apenas as pastas ou arquivos escolhidos manualmente (sem permissões amplas como `READ_EXTERNAL_STORAGE` ou `MANAGE_EXTERNAL_STORAGE`). | Sim |
| Declarações `<queries>` no manifesto | Instalação | Visibilidade compatível com as políticas do Google Play para listar apps do iniciador, reconhecimento de voz, discador e validar telas de ajustes do HyperOS antes de abrir. | Necessário para busca principal |
| `INTERNET` | — | **Não solicitada.** Toda a indexação, cálculos e buscas funcionam 100% offline. | Não utilizada |

---

## Instalação e Requisitos

- **Versão mínima do Android:** Android 7.0 Nougat (API 24)
- **Recomendado:** Android 12+ (para desfoque translúcido nativo) e **Xiaomi HyperOS** / MIUI (target SDK 36)
- **ID do pacote:** `com.rachosol.hypersearch`

### Baixar APK

Baixe a versão mais recente na página de [Releases no GitHub](https://github.com/rachosol/HyperSearch/releases).

### Dica de integração no HyperOS

1. **Botão de energia / Gesto de assistente:** Abra o HyperSearch → toque em Configurações → toque em **Atribuir** em *Assistente digital padrão*.
2. **Centro de controle:** Deslize para abrir o Centro de controle → toque em **Editar** → adicione **Pesquisar com HyperSearch**.

### Compilar a partir do código-fonte

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Arquitetura / Stack Técnico

- **Linguagem e UI:** Kotlin, Jetpack Compose, Material Design 3, WindowInsets adaptativos de ponta a ponta
- **Arquitetura:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) com Coroutines e Flow
- **Busca e Armazenamento:** Motor local em duas camadas com cache quente em RAM (<5 ms) + **Room SQLite FTS4** (`@Fts4`) e **Jetpack DataStore Preferences**
- **APIs do sistema:** `TileService`, `VoiceInteractionService` e `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), idiomas por app (`locales_config.xml`) e `Coil`
- **Testes:** JUnit 4, Robolectric e Jetpack Compose UI Test

---

## Autor e Licença

Criado por **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Licenciado sob a **Licença MIT**. Consulte os termos de licença do repositório para mais detalhes.
