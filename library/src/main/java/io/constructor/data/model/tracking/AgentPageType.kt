package io.constructor.data.model.tracking

import com.squareup.moshi.Json

enum class AgentPageType {
    @Json(name = "home")
    HOME,

    @Json(name = "plp")
    PLP,

    @Json(name = "pdp")
    PDP,

    @Json(name = "search")
    SEARCH,

    @Json(name = "collection")
    COLLECTION,

    @Json(name = "email_campaign")
    EMAIL_CAMPAIGN,

    @Json(name = "cart")
    CART,
}
