package io.constructor.data.model.tracking

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.io.Serializable

/**
 * @suppress
 */
@JsonClass(generateAdapter = true)
data class AgentButtonClickRequestBody(
        @Json(name = "mode") val mode: AgentMode,
        @Json(name = "agent_domain") val agentDomain: String?,
        @Json(name = "position_on_page") val positionOnPage: String?,
        @Json(name = "page_type") val pageType: AgentPageType?,
        @Json(name = "instance_id") val instanceId: Int?,
        @Json(name = "beacon") val beacon: Boolean = true,
        @Json(name = "section") val section: String?,
        @Json(name = "c") val c: String,
        @Json(name = "i") val i: String,
        @Json(name = "s") val s: Int,
        @Json(name = "key") val key: String,
        @Json(name = "ui") val ui: String?,
        @Json(name = "us") val us: List<String?>,
        @Json(name = "analytics_tags") val analyticsTags: Map<String, String>?,
        @Json(name = "_dt") val _dt: Long?
) : Serializable
