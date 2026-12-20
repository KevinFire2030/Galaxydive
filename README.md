# <img src="docs/icon.svg" width="40" height="40" align="absmiddle" alt=""> Galaxydive

Control a Samsung Galaxy phone by voice. Galaxydive is based on [Joyride](https://github.com/fundotinc/joyride), an experimental Android port of OpenAI's Skydive by [fun.inc](https://fun.inc/).

You need:

- An ARM64 phone running **Android 13 or later**
- A ChatGPT account with access to Skydive. See the [OpenAI announcement](https://openai.com/index/meet-skydive/) for eligibility.

## How to use

1. Open the package.
2. Sign in with ChatGPT.
3. Tap **Enable app access**. In Galaxy settings, go to **Accessibility → Installed apps → Galaxydive Controls** and turn on the top switch.
4. Tap **Start**.

To start from Quick Settings, open the **•••** menu and choose **Add to Quick Settings**. To add a home screen widget, choose **Add Widget to Home**.

During a session, Galaxydive shares your screen and microphone audio with OpenAI. Return to Galaxydive and tap **Stop** to end sharing. Sessions end automatically after 10 minutes.

## Develop

Use JDK 21, Android SDK 37, Build Tools 37.0.0 or 36.0.0, and Node 24+. Set `JAVA_HOME` and `ANDROID_HOME`.

For a debug build, run `./gradlew assembleDebug` and install `app/build/outputs/apk/debug/app-debug.apk`.
The debug app appears as **Galaxydive Dev** with the accessibility service **Galaxydive Controls (Dev)**.

```sh
./gradlew testDebugUnitTest lintRelease
node --test tests/*.test.mjs
./gradlew connectedDebugAndroidTest  # Set ANDROID_SERIAL first
```

The application ID is `io.github.kevinfire2030.galaxydive`. The source packages keep the upstream name `inc.fun.joyride` so changes from Joyride are easier to merge.

The [device benchmark](docs/benchmark.md) runs locally without a ChatGPT account.

## Release

`./scripts/release.sh` tests, signs and verifies a release build as `galaxydive.apk`. Create your own signing key first. Point `SKYDROID_KEY_DIR` at a folder that holds `release.p12` (alias `skydroid`) and its one-line `password` file. Never commit these files.

## License and credits

[MIT License](LICENSE), copyright Thomas Dimson and contributors. The setup artwork code in `app/src/main/java/inc/fun/joyride/art` is licensed under [Apache 2.0](app/src/main/assets/licenses/nos-setup.txt).

Galaxydive is an independent project. It is not affiliated with OpenAI, Samsung or fun.inc.
