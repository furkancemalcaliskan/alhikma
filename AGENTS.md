# Alhikma repository instructions

- Alhikma is an independent Android app derived from AlfaazPlus/SunnahApp. Preserve upstream attribution, copyright notices, and the repository license.
- Protect hadith text, translations, collection references, and source metadata. Verify corpus changes against the documented source. Preserve existing local data and accessibility.
- Check the current branch, worktree, issue, milestone, and related pull request before editing. Preserve unrelated workspace changes.
- Assign each issue to an active milestone and add it to the [Alhikma GitHub Project](https://github.com/users/furkancemalcaliskan/projects/7). Keep Status, Priority, Area, Type, Size, and Release Gate current.
- Start from a scoped issue. Branch from `develop` as `<type>/<issue>-<description>`, use `#<issue> <type>(<scope>): <description>` for commits, and open a pull request to `develop` with `Closes #<issue>`. Squash merge topic pull requests.
- Run the relevant local checks. Record build and device or emulator verification in the pull request when they apply.
- Promote a release from `develop` to `main` with a merge-commit pull request. Tag the promoted `main` commit with a signed `vMAJOR.MINOR.PATCH` tag.
- Before release promotion, complete required milestone work and update `versionName` and `versionCode` in `app/build.gradle.kts` through a pull request. For the first release, confirm the Alhikma application ID and configure the release keystore in Actions secrets (`ALHIKMA_KEYSTORE_BASE64`, `ALHIKMA_KEYSTORE_PASSWORD`, `ALHIKMA_KEY_ALIAS`, and `ALHIKMA_KEY_PASSWORD`). Push the signed tag and review the draft release. Install-test the signed APK before publishing.
