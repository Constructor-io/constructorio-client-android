package io.constructor.data.model.dataadapter

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson
import io.constructor.data.model.common.ResultsImpressionItem
import io.constructor.data.model.common.TrackingItem
import io.constructor.util.nullIfBlank

/**
 * Leaves an empty or blank `sl_campaign_id` / `sl_campaign_owner` out of every serialized item: the API
 * rejects them with a 400. Registered on the SDK's Moshi, so any request body that carries these items is
 * covered without the tracking call having to do anything.
 *
 * @suppress
 */
internal class BlankCampaignFieldsAdapter {

    @ToJson
    fun trackingItemToJson(writer: JsonWriter, item: TrackingItem, delegate: JsonAdapter<TrackingItem>) =
        delegate.toJson(writer, item.copy(slCampaignId = item.slCampaignId.nullIfBlank(), slCampaignOwner = item.slCampaignOwner.nullIfBlank()))

    @ToJson
    fun resultsImpressionItemToJson(writer: JsonWriter, item: ResultsImpressionItem, delegate: JsonAdapter<ResultsImpressionItem>) =
        delegate.toJson(writer, item.copy(slCampaignId = item.slCampaignId.nullIfBlank(), slCampaignOwner = item.slCampaignOwner.nullIfBlank()))
}
