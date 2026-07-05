package com.agcodehers.maternalhealth.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface DialogflowApi {
    @POST("v2/projects/{projectId}/agent/sessions/{sessionId}:detectIntent")
    suspend fun detectIntent(
        @Path("projectId") projectId: String,
        @Path("sessionId") sessionId: String,
        @Header("Authorization") authHeader: String,
        @Body request: DetectIntentRequest
    ): DetectIntentResponse
}
