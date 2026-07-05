package com.agcodehers.maternalhealth.api

import com.google.gson.annotations.SerializedName

data class DetectIntentRequest(
    @SerializedName("queryInput") val queryInput: QueryInput,
    @SerializedName("queryParams") val queryParams: QueryParams? = null
)

data class QueryInput(
    @SerializedName("text") val text: TextInput
)

data class TextInput(
    @SerializedName("text") val text: String,
    @SerializedName("languageCode") val languageCode: String = "en-US"
)

data class QueryParams(
    @SerializedName("timeZone") val timeZone: String = "America/Los_Angeles"
)

data class DetectIntentResponse(
    @SerializedName("responseId") val responseId: String?,
    @SerializedName("queryResult") val queryResult: QueryResult?
)

data class QueryResult(
    @SerializedName("queryText") val queryText: String?,
    @SerializedName("action") val action: String?,
    @SerializedName("parameters") val parameters: Map<String, Any>?,
    @SerializedName("allRequiredParamsPresent") val allRequiredParamsPresent: Boolean?,
    @SerializedName("fulfillmentText") val fulfillmentText: String?,
    @SerializedName("fulfillmentMessages") val fulfillmentMessages: List<FulfillmentMessage>?,
    @SerializedName("intent") val intent: Intent?,
    @SerializedName("intentDetectionConfidence") val intentDetectionConfidence: Float?
)

data class FulfillmentMessage(
    @SerializedName("text") val text: TextMessage?
)

data class TextMessage(
    @SerializedName("text") val textList: List<String>?
)

data class Intent(
    @SerializedName("name") val name: String?,
    @SerializedName("displayName") val displayName: String?
)
