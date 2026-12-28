# 12 minutes to kick-off

Start with **DGO-Android-Brief.pdf** at the top of this archive. This is a fictional phone exercise. All 14 videos are original, silent, six-second test slates. No account, backend, paid services or network connection at runtime are needed.

## Open and run

1. Extract the ZIP. In Android Studio, choose **Open** and select the **Kickoff** directory containing settings.gradle.kts. Use Android Studio with Android Gradle Plugin 8.11.1 support, Gradle 8.14.3, a Gradle JDK of 17 or 21, and Android SDK 36. The first sync needs internet for build dependencies.
2. Run **app** on an Android phone or emulator at API 26 or later. Select **Slow next**, tap A, then tap B within one second. The starter deliberately shows the wrong title after the second callback. It has no player yet.
3. Run **FixtureTest** in the IDE to check the starter data. It is only a smoke test. Add your own tests. A manual callback fake is in the same file.

The distribution is set in gradle/wrapper/gradle-wrapper.properties. For email delivery this project omits wrapper binaries and launcher scripts. If the IDE asks, select a local Gradle 8.14.3 installation. From the Kickoff directory you can also use an installed Gradle 8.14.3 directly with ANDROID_HOME set, or generate wrapper files locally.

    gradle :app:testDebugUnitTest :app:assembleDebug
    gradle wrapper --gradle-version 8.14.3

## Files

- Catalogue.kt contains the input. All durations and watched values are whole minutes. The viewer prefers Nepali and also understands English. A higher heat value means greater popularity. A story may have several versions. The video value is an Android raw resource ID.
- PreviewGate.kt simulates approval. Requests finish on the main thread after 150 ms or 3 seconds. The two checkboxes change the next tap only. You may wrap this interface but keep its behaviour.
- Starter.kt and MainActivity.kt provide intentionally incomplete selection, callback handling and a simple Compose screen. Change them freely.
- app/src/main/res/raw contains H.264 MP4 test slates labelled with clip IDs. Use the real videos for the preview, and the metadata for the selection rules. Playing a slate does not change watched minutes.
- app/src/test contains a JUnit example and ManualGate. Media3, lifecycle, coroutines and Compose dependencies are included.

## Hand-in

Reply to the invitation with a private source link or source archive, build and test instructions, a short recording or annotated screenshots, and the note described in the brief. Include any limitations. For setup or access issues, reply to the invitation.
