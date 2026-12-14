package com.alhikma.android.api

import com.alhikma.android.api.models.AppRelease
import com.alhikma.android.api.models.ResourcesVersions
import retrofit2.Response
import retrofit2.http.GET

interface GithubApi {
    @GET(ApiConfig.GITHUB_LATEST_RELEASE_API_URL)
    suspend fun getLatestAppRelease(): Response<AppRelease>

    @GET("inventory/versions/resources_versions.json")
    suspend fun getResourcesVersions(): ResourcesVersions
}
