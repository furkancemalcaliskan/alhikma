/*
 * Copyright (c) Faisal Khan (https://github.com/faisalcodes)
 * Created on 2/2/2023.
 * All rights reserved.
 */

package com.alhikma.android.api

object ApiConfig {
    const val GITHUB_REPOSITORY_URL = "https://github.com/furkancemalcaliskan/alhikma"
    const val GITHUB_RELEASES_URL = "$GITHUB_REPOSITORY_URL/releases"
    const val CONTENT_BASE_URL = "https://raw.githubusercontent.com/furkancemalcaliskan/alhikma-content/main/"
    const val GITHUB_LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/furkancemalcaliskan/alhikma/releases/latest"
    const val GITHUB_ISSUES_BUG_REPORT_URL = "$GITHUB_REPOSITORY_URL/issues/new?template=bug_report.yml"
    const val GITHUB_ISSUES_HADITH_REPORT_URL = "$GITHUB_REPOSITORY_URL/issues/new?template=hadith_report.yml"
    const val PRIVACY_POLICY_URL = "$GITHUB_REPOSITORY_URL/blob/main/PRIVACY.md"
}
