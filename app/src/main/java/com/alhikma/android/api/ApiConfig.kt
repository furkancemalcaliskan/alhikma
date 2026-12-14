/*
 * Copyright (c) Faisal Khan (https://github.com/faisalcodes)
 * Created on 2/2/2023.
 * All rights reserved.
 */

package com.alhikma.android.api

object ApiConfig {
    const val GH_PROXY_ROOT = "https://gh-proxy.alfaazplus.com/"
    const val JS_DELIVR_ROOT = "https://cdn.jsdelivr.net/gh/"
    const val GH_RAW_ROOT = "https://raw.githubusercontent.com/"
    const val GH_PROXY_BASE_URL = "${GH_PROXY_ROOT}AlfaazPlus/SunnahApp/master/"
    const val JS_DELIVR_BASE_URL = "${JS_DELIVR_ROOT}AlfaazPlus/SunnahApp@latest/"
    const val GH_RAW_BASE_URL = "${GH_RAW_ROOT}AlfaazPlus/SunnahApp/master/"
    const val GITHUB_REPOSITORY_URL = "https://github.com/furkancemalcaliskan/alhikma"
    const val GITHUB_RELEASES_URL = "$GITHUB_REPOSITORY_URL/releases"
    const val GITHUB_LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/furkancemalcaliskan/alhikma/releases/latest"
    const val GITHUB_ISSUES_BUG_REPORT_URL = "$GITHUB_REPOSITORY_URL/issues/new?template=bug_report.yml"
    const val GITHUB_ISSUES_HADITH_REPORT_URL = "$GITHUB_REPOSITORY_URL/issues/new?template=hadith_report.yml"
    const val UPSTREAM_REPOSITORY_URL = "https://github.com/AlfaazPlus/SunnahApp"

    const val ALFAAZPLUS_API_ROOT_URL = "https://api.alfaazplus.com"
}
