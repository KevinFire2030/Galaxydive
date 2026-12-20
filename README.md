# <img src="docs/genie/icon.png" width="48" height="48" align="absmiddle" alt=""> Genie (Galaxydive)

**말만 하세요. Genie가 소원을 들어드려요.**

> 천 년 동안 요술램프에 살던 Genie가 새 집을 찾았습니다. 바로 당신의 갤럭시입니다.
> 램프를 문지르면 Genie가 나타납니다. "엄마한테 사진 보내 줘", "내일 아침 7시에 깨워 줘".
> 손가락 하나 움직이지 않아도, 말만 하면 Genie가 화면을 보고 대신 누르고 씁니다.
> 소원은 세 가지로 끝나지 않습니다.

## 소개 영상

30초면 Genie(지니)가 무엇인지, 어떻게 쓰는지 알 수 있어요.

https://github.com/user-attachments/assets/7f4b5dcd-b3a5-45dc-afca-972098f8bb5f

영상 속 이름 '지니'는 Genie의 이전 이름입니다. 영상이 안 보이면 [영상 파일](docs/video/genie-intro.mp4)을 열어 보세요. 알람을 맞추는 장면은 이해를 돕는 예시 화면입니다.

## About

Genie is a voice assistant that operates a Samsung Galaxy phone for you. The project is called Galaxydive and is based on [Joyride](https://github.com/fundotinc/joyride), an experimental Android port of OpenAI's Skydive by [fun.inc](https://fun.inc/).

The story is marketing. The genie can do what Skydive can do by tapping, swiping and typing in the apps on your phone, and it can make mistakes. Watch it closely and don't use it for payments or other things you can't undo.

You need:

- An ARM64 phone running **Android 13 or later**
- A ChatGPT account with access to Skydive. See the [OpenAI announcement](https://openai.com/index/meet-skydive/) for eligibility.

## Install

Download `galaxydive.apk` from the [latest release](https://github.com/KevinFire2030/Galaxydive/releases/latest) and open it on the phone.

## How to use

1. Rub the lamp to call the genie.
2. Sign in with ChatGPT.
3. Tap **앱 조작 허용하기**. In Galaxy settings, go to **접근성 → 설치된 앱 → Genie 제어** and turn on the top switch.
4. Tap **시작** and say your wish.

To start from Quick Settings, open the **•••** menu and choose **빠른 설정에 추가**. To add a home screen widget, choose **홈 화면에 위젯 추가**.

While the genie is working, his portrait stays at the top center of the screen in every app. During a session, the app shares your screen and microphone audio with OpenAI. Return to Genie and tap **중지** to end sharing. Sessions end automatically after 10 minutes.

## Develop

Use JDK 21, Android SDK 37, Build Tools 37.0.0 or 36.0.0, and Node 24+. Set `JAVA_HOME` and `ANDROID_HOME`.

For a debug build, run `./gradlew assembleDebug` and install `app/build/outputs/apk/debug/app-debug.apk`.
It installs next to the release app under the same name, **Genie**, with its own sign-in and accessibility service.

```sh
./gradlew testDebugUnitTest lintRelease
node --test tests/*.test.mjs
./gradlew connectedDebugAndroidTest  # Set ANDROID_SERIAL first
```

The application ID is `io.github.kevinfire2030.galaxydive`. The source packages keep the upstream name `inc.fun.joyride` so changes from Joyride are easier to merge.

The genie, lamp, launcher icon and pointer are drawn in [docs/genie/render.py](docs/genie/render.py). Run it to export every image again.

The [device benchmark](docs/benchmark.md) runs locally without a ChatGPT account.

## Release

`./scripts/release.sh` tests, signs and verifies a release build as `galaxydive.apk`. Point `SKYDROID_KEY_DIR` (default `~/.local/share/galaxydive`) at the folder that holds `release.p12` (alias `galaxydive`) and its one-line `password` file. Keep a backup: updates must be signed with the same key. Never commit these files.

## License and credits

[MIT License](LICENSE), copyright Thomas Dimson and contributors. The setup artwork code in `app/src/main/java/inc/fun/joyride/art` is licensed under [Apache 2.0](app/src/main/assets/licenses/nos-setup.txt).

Galaxydive is an independent project. It is not affiliated with OpenAI, Samsung or fun.inc.
