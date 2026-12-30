# 할머니 영어 첫걸음 👵🔤

할머니가 처음부터 영어 알파벳과 파닉스를 공부할 수 있도록 만든 큰 글씨·큰 버튼의 단일 HTML 학습 앱입니다.
웹 브라우저에서 바로 실행하거나, 안드로이드 폰에 APK를 설치해서 오프라인 TTS(영어 발음)과 함께 사용할 수 있습니다.

## ▶ 웹에서 바로 실행

**https://sunstar04.github.io/halmoni-phonics/**

## 📱 안드로이드 APK 다운로드

**https://github.com/sunstar04/halmoni-phonics/releases**

- `halmoni-phonics.apk` 파일을 다운로드해 설치하세요.
- 설치 시 "출처를 알 수 없는 앱 설치 허용"을 한 번 켜야 합니다.
- 앱은 실행할 때마다 **GitHub Pages(`https://sunstar04.github.io/halmoni-phonics/`)의 최신 HTML**을 먼저 불러옵니다. 그래서 저장소의 `index.html`만 고치면 앱을 다시 빌드하지 않아도 다음 실행부터 바로 반영됩니다(캐시 우회용 `?t=타임스탬프` 사용).
- 인터넷이 없거나 원격 페이지를 10초 안에 불러오지 못하면 APK 안에 내장된 `index.html`(오프라인 폴백)을 열고, **영어 발음(TTS)은 오프라인에서도** 동작합니다.
- 일러스트(OpenMoji/Twemoji SVG)는 인터넷이 연결되어 있을 때 불러오며, 연결이 없으면 이모지로 대체 표시됩니다.

## ✨ 기능

- **알파벳 (A–Z)**: 26개 알파벳 + 예시 단어(대문자·소문자 함께 표시), 소리 듣기 / 천천히 듣기
- **파닉스**: 43개 파닉스 규칙과 예시 단어
- **단어장**: 776개 단어 (OpenMoji 일러스트 + 대문자·소문자 + 한글 뜻 + 발음 듣기)
- **퀴즈**: 배운 내용 확인 (영단어는 문제·보기·피드백 모두 대문자·소문자 함께 표시)
- **큰 글씨 모드**: 헤더의 버튼으로 글자 크기를 키우고 줄일 수 있음
- **영어 발음**: 
  - APK: `window.AndroidTTS.speak(text, rate)` 브리지 → 안드로이드 내장 `TextToSpeech`를 `Locale.US`로 강제해 한국어 기기에서도 정확한 영어 발음(오프라인)
  - 웹: 브라우저 영어 MP3 TTS → Web Speech API 폴백

## 📁 저장소 구조

```
index.html                               # 웹 앱 본체 (GitHub Pages가 루트에서 바로 서빙)
android/                                 # 안드로이드 WebView 래퍼 프로젝트 (Kotlin)
  app/src/main/java/com/minsang/halmoniphonics/MainActivity.kt
  app/src/main/assets/index.html         # 빌드 시 루트 index.html이 자동 복사됨
  app/src/main/AndroidManifest.xml
.github/workflows/build-apk.yml          # main push / 수동 실행 시 APK 빌드 + Release 업로드
```

## 🔧 빌드

`main` 브랜치에 push하거나 **Actions → Build Android APK → Run workflow**를 실행하면
GitHub Actions가 `index.html`을 `android/app/src/main/assets/`로 복사한 뒤 Gradle로 APK를 빌드하고,
[`v1.0.0` Release](https://github.com/sunstar04/halmoni-phonics/releases/tag/v1.0.0)에 `halmoni-phonics.apk`를 업로드합니다(현재 워크플로 태그는 `v1.0.0`으로 고정되어 있어, 새 버전 APK는 `v1.0.1` Release에 별도 업로드).

- 패키지명: `com.minsang.halmoniphonics`
- 앱 이름: `할머니 영어 첫걸음`
- `minSdk 24` / `targetSdk 34`
- 현재 버전: `v1.0.1` (versionCode 2) — 큰 글씨에서 버튼이 글자를 가리던 문제 수정, 대소문자 병기, 원격 HTML 로딩 + 오프라인 폴백
