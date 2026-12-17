# Android releases

Use the same release sequence as Al-Kitab. Scope and verify changes on topic branches, squash them into `develop`, and promote `develop` to `main` through a merge-commit release pull request.

## Version and build checks

- Update `versionName` and increment `versionCode` in [the Android build](../app/build.gradle.kts) through a pull request to `develop`.
- Verify the milestone's Android checks. CI builds the debug APK with the repository's Gradle wrapper. Release CI uses Temurin 17.0.21.1+2, Android SDK 36, and Build Tools 36.0.0.
- For an unsigned release preflight, use JDK 17 and run `./gradlew --no-daemon assembleRelease` with the release signing environment variables unset. Android Studio uses the JDK configured for Gradle.

## Signing and publication

1. Configure `ALHIKMA_KEYSTORE_BASE64`, `ALHIKMA_KEYSTORE_PASSWORD`, `ALHIKMA_KEY_ALIAS`, and `ALHIKMA_KEY_PASSWORD` as GitHub Actions secrets for the Al-Hikma signing identity.
2. After the approved release pull request merges, create a signed annotated `vMAJOR.MINOR.PATCH` tag on the promoted `main` commit. Push the tag. GitHub must be able to verify the signing key, and the tag version must match the APK version name.
3. Verify the signed `Al-Hikma-vMAJOR.MINOR.PATCH.apk`, `SHA256SUMS.txt`, and `mapping.txt.gz` in the draft GitHub release. Check the `com.alhikma.android` package, version code, signer, and installation on an Android device. Record the verification in the release issue before publishing the draft.

The [release workflow](../.github/workflows/release.yml) builds from the exact tag and verifies the app identity and APK signature before uploading its artifacts. The [workflow in Al-Kitab](https://github.com/furkancemalcaliskan/alkitab/blob/develop/.github/workflows/release.yml) is the reference for the branch, tag, and draft release sequence.
