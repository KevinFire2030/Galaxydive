# <img src="docs/genie/icon.png" width="48" height="48" align="absmiddle" alt=""> Genie (Galaxydive)

**한국어** | [English](README%28en%29.md)

**말만 하세요. Genie가 소원을 들어드려요.**

> 천 년 동안 요술램프에 살던 Genie가 새 집을 찾았습니다. 바로 당신의 갤럭시입니다.
> 램프를 문지르면 Genie가 나타납니다. "엄마한테 사진 보내 줘", "내일 아침 7시에 깨워 줘".
> 손가락 하나 움직이지 않아도, 말만 하면 Genie가 화면을 보고 대신 누르고 씁니다.
> 소원은 세 가지로 끝나지 않습니다.

## 소개 영상

30초면 Genie(지니)가 무엇인지, 어떻게 쓰는지 알 수 있어요.

https://github.com/user-attachments/assets/c1c5b475-82d4-4914-befd-7b9d7fba83f8

영상이 안 보이면 [영상 파일](docs/video/genie-intro.mp4)을 열어 보세요. 알람을 맞추는 장면은 이해를 돕는 예시 화면입니다.

## Genie는 어떤 앱인가요?

Genie는 삼성 갤럭시 폰을 말로 조작하게 해 주는 음성 비서입니다. 프로젝트 이름은 Galaxydive이고, [fun.inc](https://fun.inc/)가 OpenAI의 Skydive를 안드로이드로 옮긴 실험 프로젝트 [Joyride](https://github.com/fundotinc/joyride)를 바탕으로 만들었습니다.

요술램프 이야기는 재미를 위한 것입니다. Genie는 폰에 있는 앱을 누르고, 밀고, 글자를 입력해서 Skydive가 할 수 있는 일을 합니다. 실수할 수도 있으니 쓰는 동안 화면을 잘 지켜보세요. 결제처럼 되돌릴 수 없는 일에는 쓰지 마세요.

준비물:

- **Android 13 이상**을 쓰는 ARM64 폰
- Skydive를 쓸 수 있는 ChatGPT 계정. 쓸 수 있는 계정인지는 [OpenAI 안내](https://openai.com/index/meet-skydive/)에서 확인하세요.

## 설치

[최신 릴리스](https://github.com/KevinFire2030/Galaxydive/releases/latest)에서 `galaxydive.apk`를 내려받아 폰에서 여세요.

## 사용법

1. 램프를 문질러 Genie를 부르세요.
2. ChatGPT로 로그인하세요.
3. **앱 조작 허용하기**를 누르세요. 갤럭시 설정에서 **접근성 → 설치된 앱 → Genie 제어**로 들어가 맨 위 스위치를 켜세요.
4. **시작**을 누르고 소원을 말하세요.

빠른 설정에서 시작하려면 **•••** 메뉴에서 **빠른 설정에 추가**를 누르세요. 홈 화면 위젯은 **홈 화면에 위젯 추가**로 넣을 수 있습니다.

Genie가 일하는 동안에는 어떤 앱을 쓰든 화면 위쪽 가운데에 Genie 얼굴과 이름이 보입니다. 이때 화면과 마이크 소리가 OpenAI로 전송됩니다. 다 쓰면 Genie를 누르세요. 이름이 **✕ 종료**로 바뀌면 한 번 더 눌러 끝냅니다. 말하지 않아도 듣고 있는 동안 ChatGPT 계정의 사용량이 줄어듭니다. 10분이 지나면 자동으로 끝납니다.

## 동작 원리

화면을 이해하고 무엇을 누를지 정하는 AI는 OpenAI 서버의 Skydive입니다. Genie는 폰에서 화면과 소리를 보내고, 돌아온 명령을 실행합니다.

1. ChatGPT 계정으로 로그인합니다. API 키는 쓰지 않으며, 접속 토큰은 폰에 암호화해 저장합니다.
2. **시작**을 누르면 `https://chatgpt.com/realtime/sd`에 세션을 요청하고 WebRTC로 연결합니다.
3. 화면 영상과 마이크 소리를 실시간으로 보냅니다.
4. Skydive가 이동, 누르기, 밀기, 글자 입력 같은 명령을 보냅니다.
5. Genie가 명령을 검사한 뒤 Android 접근성 기능으로 실행합니다. 바뀐 화면을 다시 보내며 이 과정을 되풀이합니다.

> [!WARNING]
> **비공식 연결입니다.** Genie는 공개된 개발자 API가 아니라 ChatGPT 앱용 Skydive 주소에 접속합니다. 서버가 아직 Android를 지원하지 않아 기기 종류를 `macos`로 알립니다([코드](kernel/service/src/inc/fun/joyride/skydive/SkydiveSignaling.java)). OpenAI가 방식을 바꾸거나 접속을 막으면 예고 없이 작동하지 않을 수 있습니다. 쓰기 전에 OpenAI 이용약관을 확인하고, 본인 책임으로 사용하세요.

## 개발

JDK 21, Android SDK 37, Build Tools 37.0.0 또는 36.0.0, Node 24 이상이 필요합니다. `JAVA_HOME`과 `ANDROID_HOME`을 설정하세요.

디버그 앱은 `./gradlew assembleDebug`로 만들고 `app/build/outputs/apk/debug/app-debug.apk`를 설치하면 됩니다.
정식 앱과 이름이 똑같이 **Genie**이지만 따로 설치되며, 로그인과 접근성 설정도 따로 합니다.

```sh
./gradlew testDebugUnitTest lintRelease
node --test tests/*.test.mjs
./gradlew connectedDebugAndroidTest  # 먼저 ANDROID_SERIAL을 설정하세요
```

애플리케이션 ID는 `io.github.kevinfire2030.galaxydive`입니다. Joyride의 변경 사항을 쉽게 합칠 수 있도록 소스 패키지는 원래 이름인 `inc.fun.joyride`를 그대로 씁니다.

Genie, 램프, 앱 아이콘, 포인터는 [docs/genie/render.py](docs/genie/render.py)로 그렸습니다. 이 파일을 실행하면 모든 그림을 다시 만듭니다.

[기기 벤치마크](docs/benchmark.md)는 ChatGPT 계정 없이 폰에서 바로 돌릴 수 있습니다.

## 릴리스

`./scripts/release.sh`는 릴리스 빌드를 테스트하고 서명한 뒤 검증해서 `galaxydive.apk`로 만듭니다. `SKYDROID_KEY_DIR`(기본값 `~/.local/share/galaxydive`)에는 `release.p12`(별칭 `galaxydive`)와 한 줄짜리 `password` 파일이 든 폴더를 지정하세요. 업데이트도 같은 키로 서명해야 하니 꼭 백업해 두세요. 이 파일들은 절대 커밋하지 마세요.

## 라이선스와 출처

[MIT 라이선스](LICENSE)이며 저작권은 Thomas Dimson과 기여자들에게 있습니다. `app/src/main/java/inc/fun/joyride/art`의 설정 화면 그림 코드는 [Apache 2.0](app/src/main/assets/licenses/nos-setup.txt) 라이선스를 따릅니다.

Galaxydive는 독립 프로젝트이며 OpenAI, 삼성, fun.inc와 관련이 없습니다.
