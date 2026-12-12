<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="HyperSearch 로고" />

# HyperSearch

**Xiaomi HyperOS 및 Android용 반투명 Spotlight 스타일 통합 검색 앱.**

[![플랫폼](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![최소 SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![라이선스](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#작성자-및-라이선스)
[![최신 릴리스](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <strong>한국어</strong> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## 스크린샷

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="HyperSearch 반투명 홈 화면" /><br />
      <sub><strong>반투명 Spotlight 홈</strong><br />블러 배경 위의 깔끔한 초기 화면</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="HyperSearch 즉시 검색 결과" /><br />
      <sub><strong>즉시 통합 검색</strong><br />앱, 106개 HyperOS 설정, 파일 및 계산기</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="HyperSearch 소스 및 설정" /><br />
      <sub><strong>소스 및 HyperOS 설정</strong><br />테마, SAF 폴더, 어시스턴트 및 키보드 옵션</sub>
    </td>
  </tr>
</table>
</div>

---

## 주요 기능

- **5 ms 미만 RAM 검색 엔진:** 설치된 앱과 시스템 설정을 위한 사전 정규화 메모리 핫 캐시와 연락처·파일용 로컬 **Room FTS4** 전문 인덱스를 결합해 즉각적인 응답 속도를 제공합니다.
- **깔끔한 반투명 Spotlight UI:** Android 12+ 기본 창 간 블러(`windowBlurBehindRadius`)와 반투명 Material 3 카드를 적용하고, 상단 헤더 제목 옆에 원형 앱 브랜드 아이콘을 배치했습니다. 검색어가 비어 있을 때는 상단 헤더, 검색바, 카테고리 필터 및 선택적 최근 검색 기록만 표시되어 깔끔합니다.
- **106개 HyperOS 및 Android 심층 설정:** **기본 앱**(브라우저, 런처, 전화, SMS, 갤러리, 음악, 이메일, 디지털 어시스턴트, 링크 열기), 듀얼 앱, 백그라운드 자동 실행, 앱 잠금, 권한, 연결, 디스플레이/120Hz/AOD, 소리/Dolby Atmos, 제어 센터, 홈 화면, 보안/생체 인식, 배터리/성능, 메모리 확장, 개발자 옵션을 다국어 동의어 검색과 충돌 방지 자동 폴백으로 안전하게 엽니다.
- **네이티브 시스템 통합:**
  - **기본 디지털 어시스턴트:** 전원 버튼 또는 어시스턴트 제스처로 즉시 호출(`ACTION_ASSIST` / `VoiceInteractionService`).
  - **제어 센터 타일:** HyperOS 제어 센터에 *HyperSearch로 검색* 빠른 설정 타일 추가.
  - **런처 앱 바로가기(App Shortcuts):** 아이콘을 길게 눌러 통합 검색, HyperOS 설정 또는 색인된 파일로 바로 이동.
- **연락처, SAF 파일, 계산기 및 음성 검색:** 연락처 검색 후 바로 통화/문자, Storage Access Framework 기반 선택한 폴더·파일 색인(*다운로드* 포함), 인라인 수식 계산(탭하여 복사) 및 음성 검색 지원.
- **맞춤 설정 및 10개 언어 지원:** **자동 / 다크 / 라이트** 테마 전환, 실행 시 키보드 자동 열기 토글, **10개 언어**(`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`) 완벽 현지화 제공.
- **100% 온디바이스 개인정보 보호:** 웹 검색 폴백 없음, 인터넷 권한 없음, 분석 및 클라우드 추적 없음.

---

## 권한 및 개인정보 보호

HyperSearch는 **모든 데이터를 기기 내부에서 100% 로컬로 처리**합니다. `INTERNET` 권한을 요청하지 **않으며**, 검색어, 연락처 또는 파일 메타데이터를 외부 서버로 전송하지 않습니다.

| 권한 / 메커니즘 | 유형 | 목적 | 선택 사항 |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | 런타임 | 이름 또는 전화번호로 연락처를 검색하고 바로 전화나 SMS를 실행합니다. | 예 |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | 사용자 트리거 | 사용자가 직접 선택한 폴더나 파일만 색인합니다(`READ_EXTERNAL_STORAGE` / `MANAGE_EXTERNAL_STORAGE` 미사용). | 예 |
| 매니페스트 `<queries>` 선언 | 설치 시 | Google Play 정책을 준수하여 런처 앱, 음성 인식, 전화 앱 및 HyperOS 설정 액티비티 존재 여부를 안전하게 확인합니다. | 핵심 검색 필수 |
| `INTERNET` | — | **요청하지 않음.** 모든 색인, 계산 및 검색이 완전 오프라인으로 동작합니다. | 미사용 |

---

## 설치 및 요구 사항

- **최소 Android 버전:** Android 7.0 Nougat (API 24)
- **권장 환경:** Android 12+(네이티브 블러 효과) 및 **Xiaomi HyperOS** / MIUI(target SDK 36)
- **패키지 ID:** `com.rachosol.hypersearch`

### APK 다운로드

[GitHub Releases](https://github.com/rachosol/HyperSearch/releases) 페이지에서 최신 APK를 다운로드할 수 있습니다.

### HyperOS 연동 팁

1. **전원 버튼 / 어시스턴트 제스처:** HyperSearch 실행 → 설정 → *기본 디지털 어시스턴트*에서 **지정** 탭.
2. **제어 센터 타일:** 제어 센터 열기 → **편집** → **HyperSearch로 검색** 추가.

### 소스에서 빌드

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## 아키텍처 / 기술 스택

- **언어 및 UI:** Kotlin, Jetpack Compose, Material Design 3, 적응형 Edge-to-Edge WindowInsets
- **아키텍처:** MVVM(`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) + Coroutines & Flow
- **검색 및 저장소:** 2계층 로컬 엔진(5 ms 미만 RAM 핫 캐시 + **Room SQLite FTS4** `@Fts4`) 및 **Jetpack DataStore Preferences**
- **시스템 API:** `TileService`, `VoiceInteractionService` 및 `ACTION_ASSIST`, Storage Access Framework, Android 12+ `Window.setBackgroundBlurRadius`, 앱별 언어(`locales_config.xml`), `Coil`
- **테스트:** JUnit 4, Robolectric, Jetpack Compose UI Test

---

## 작성자 및 라이선스

제작자: **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

**MIT 라이선스**에 따라 배포됩니다. 자세한 내용은 저장소의 라이선스 조건을 참고하세요.
