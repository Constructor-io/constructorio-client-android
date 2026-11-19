package io.constructor.data.model.common

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import io.constructor.util.nullIfBlank
import java.io.Serializable

/**
 * An empty or blank [slCampaignId] / [slCampaignOwner] is treated as null and left out of the request.
 */
@JsonClass(generateAdapter = true)
data class ResultsImpressionItem(
        @Json(name = "item_id") val itemId: String,
        @Json(name = "item_name") val itemName: String,
        @Json(name = "variation_id") val variationId: String? = null,
        @Json(name = "sl_campaign_id") val slCampaignId: String? = null,
        @Json(name = "sl_campaign_owner") val slCampaignOwner: String? = null
) : Serializable {

    /**
     * Copy with empty or blank campaign fields set to null, so they are omitted from the request
     */
    internal fun withoutBlankCampaignFields(): ResultsImpressionItem =
        copy(slCampaignId = slCampaignId.nullIfBlank(), slCampaignOwner = slCampaignOwner.nullIfBlank())
}
