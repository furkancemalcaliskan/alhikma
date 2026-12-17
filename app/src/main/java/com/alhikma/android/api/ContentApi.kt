package com.alhikma.android.api

import com.alhikma.android.api.models.ResourcesVersions
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

interface ContentApi {
    @GET("inventory/versions/resources_versions.json")
    suspend fun getResourcesVersions(): ResourcesVersions

    @Streaming
    @GET("translations/{language}.pb.gz")
    suspend fun downloadTranslation(@Path("language") language: String): Response<ResponseBody>

    @Streaming
    @GET("translations/tr.sources.json.gz")
    suspend fun downloadTurkishTranslationSources(): Response<ResponseBody>
}
