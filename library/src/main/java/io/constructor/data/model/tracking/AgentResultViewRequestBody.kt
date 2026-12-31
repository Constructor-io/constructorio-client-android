package io.constructor.data.model.tracking

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import io.constructor.data.model.common.ResultsImpressionItem
import java.io.Serializable

/**
 * @suppress
 */
@JsonClass(generateAdapter = true)
data class AgentResultViewRequestBody(
        @Json(name = "intent") val intent: String,
        @Json(name = "search_result_id") val searchResultId: String,
        @Json(name = "num_results_viewed") val numResultsViewed: Int,
        @Json(name = "items") val items: List<ResultsImpressionItem>?,
        @Json(name = "beacon") val beacon: Boolean = true,
        @Json(name = "section") val section: String?,
        @Json(name = "intent_result_id") val intentResultId: String?,
        @Json(name = "thread_id") val threadId: String?,
        @Json(name = "c") val c: String,
        @Json(name = "i") val i: String,
        @Json(name = "s") val s: Int,
        @Json(name = "key") val key: String,
        @Json(name = "ui") val ui: String?,
        @Json(name = "us") val us: List<String?>,
        @Json(name = "analytics_tags") val analyticsTags: Map<String, String>?,
        @Json(name = "_dt") val _dt: Long?
) : Serializable
