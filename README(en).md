# <img src="docs/genie/icon.png" width="48" height="48" align="absmiddle" alt=""> Genie (Galaxydive)

[한국어](README.md) | **English**

**Just say it. Genie grants your wish.**

> After a thousand years in a magic lamp, Genie has found a new home: your Galaxy.
> Rub the lamp and Genie appears. "Send Mom a photo." "Wake me up at 7 tomorrow."
> You don't have to lift a finger. Say it, and Genie looks at the screen, then taps and types for you.
> And you get more than three wishes.

## Intro video

See what Genie is and how to use it in 30 seconds. The video is in Korean.

https://github.com/user-attachments/assets/c1c5b475-82d4-4914-befd-7b9d7fba83f8

If the video doesn't show, open the [video file](docs/video/genie-intro.mp4). The alarm scene is an illustration, not a recording of the app.

## About

Genie is a voice assistant that operates a Samsung Galaxy phone for you. The project is called Galaxydive and is based on [Joyride](https://github.com/fundotinc/joyride), an experimental Android port of OpenAI's Skydive by [fun.inc](https://fun.inc/).

The lamp story is just for fun. Genie can do what Skydive can do by tapping, swiping and typing in the apps on your phone, and it can make mistakes. Watch it closely and don't use it for payments or other things you can't undo.

You need:

- An ARM64 phone running **Android 13 or later**
- A ChatGPT account with access to Skydive. See the [OpenAI announcement](https://openai.com/index/meet-skydive/) for eligibility.

## Install

Download `galaxydive.apk` from the [latest release](https://github.com/KevinFire2030/Galaxydive/releases/latest) and open it on the phone.

## How to use

The app is in Korean, so the steps below show each Korean label with its meaning.

1. Rub the lamp to call Genie.
2. Sign in with ChatGPT.
3. Tap **앱 조작 허용하기** (Allow app control). In Galaxy settings, go to **접근성 → 설치된 앱 → Genie 제어** (Accessibility → Installed apps → Genie control) and turn on the top switch.
4. Tap **시작** (Start) and say your wish.

To start from Quick Settings, open the **•••** menu and choose **빠른 설정에 추가** (Add to Quick Settings). To add a home screen widget, choose **홈 화면에 위젯 추가** (Add widget to home screen).

While Genie is working, its portrait stays at the top center of the screen in every app. During a session, the app shares your screen and microphone audio with OpenAI. When you are done, tap Genie. His name turns into **✕ 종료** (End). Tap it again to finish. Your ChatGPT usage goes down while Genie is listening, even when you are not speaking. Sessions end automatically after 10 minutes.

## How it works

The AI that understands the screen and decides what to tap is Skydive, running on OpenAI's servers. Genie sends it the phone's screen and sound, then carries out the commands that come back.

1. You sign in with your ChatGPT account. Genie doesn't use an API key, and it stores the access token encrypted on the phone.
2. When you tap **시작** (Start), Genie requests a session from `https://chatgpt.com/realtime/sd` and connects over WebRTC.
3. It streams the screen and microphone audio in real time.
4. Skydive sends commands such as move, tap, swipe and type.
5. Genie checks each command and carries it out through Android Accessibility. It then sends the updated screen, and the cycle repeats.

> [!WARNING]
> **This is an unofficial connection.** Genie connects to the Skydive address meant for the ChatGPT app, not to a public developer API. The server doesn't support Android yet, so Genie reports its platform as `macos` ([code](kernel/service/src/inc/fun/joyride/skydive/SkydiveSignaling.java)). If OpenAI changes or blocks this access, Genie can stop working without notice. Check OpenAI's terms before you use it, and use it at your own risk.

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

Genie, the lamp, the launcher icon and the pointer are drawn in [docs/genie/render.py](docs/genie/render.py). Run it to export every image again.

The [device benchmark](docs/benchmark.md) runs locally without a ChatGPT account.

## Release

`./scripts/release.sh` tests, signs and verifies a release build as `galaxydive.apk`. Point `SKYDROID_KEY_DIR` (default `~/.local/share/galaxydive`) at the folder that holds `release.p12` (alias `galaxydive`) and its one-line `password` file. Keep a backup: updates must be signed with the same key. Never commit these files.

## License and credits

[MIT License](LICENSE), copyright Thomas Dimson and contributors. The setup artwork code in `app/src/main/java/inc/fun/joyride/art` is licensed under [Apache 2.0](app/src/main/assets/licenses/nos-setup.txt).

Galaxydive is an independent project. It is not affiliated with OpenAI, Samsung or fun.inc.
