# Contributing to Alhikma

Alhikma uses [Issues](https://github.com/furkancemalcaliskan/alhikma/issues), [Milestones](https://github.com/furkancemalcaliskan/alhikma/milestones), and the [Alhikma Project](https://github.com/users/furkancemalcaliskan/projects/7) to track development.

1. Open or pick a scoped issue, assign its milestone, and fill in Status, Priority, Area, Type, Size, and Release Gate in the Project.
2. Branch from `develop` as `<type>/<issue>-<description>`. Use `#<issue> <type>(<scope>): <description>` for commits.
3. Open a pull request targeting `develop`. Use `<type>(<scope>): <description>` for its title and `Closes #<issue>` in the body. Record relevant checks and resolve review conversations before squash merging.
4. Move the issue through Backlog or Ready, In Progress, In Review, and Done. Use Blocked when a concrete dependency prevents progress.

## Android verification

Use JDK 17 and Android SDK 36. Run `./gradlew assembleDebug` on Linux or macOS, or `.\gradlew.bat assembleDebug` on Windows. For changes affecting runtime behavior, record the device or emulator and the flows you checked. GitHub Actions also builds and uploads a debug APK.

## Releases

1. Complete the milestone’s required work. On `develop`, set `versionName` and increment `versionCode` in `app/build.gradle.kts` through a release preparation pull request.
2. For the first release, confirm Alhikma has its own application ID. Configure the Alhikma release keystore in the repository’s Actions secrets.

   - `ALHIKMA_KEYSTORE_BASE64`
   - `ALHIKMA_KEYSTORE_PASSWORD`
   - `ALHIKMA_KEY_ALIAS`
   - `ALHIKMA_KEY_PASSWORD`

3. Open a release pull request from `develop` to `main` and merge with a merge commit. After fetching, sign the version tag at the promoted commit and push that tag. For example, for version 1.0.0, use `git tag -s v1.0.0 -m v1.0.0 origin/main` followed by `git push origin refs/tags/v1.0.0`.
4. The Release APK workflow verifies the tagged commit, builds and verifies the signed APK, and drafts the GitHub release with the APK, SHA-256 checksum, and compressed R8 mapping. Review the draft and install-test the signed APK before publishing it.
