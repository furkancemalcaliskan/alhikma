package com.alhikma.android.api

import com.alhikma.android.api.models.AppRelease
import retrofit2.Response
import retrofit2.http.GET

interface GithubApi {
    @GET(ApiConfig.GITHUB_LATEST_RELEASE_API_URL)
    suspend fun getLatestAppRelease(): Response<AppRelease>
}
