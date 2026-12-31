package io.constructor.data.model.tracking

import com.squareup.moshi.Json

enum class AgentMode {
    @Json(name = "chat")
    CHAT,

    @Json(name = "search")
    SEARCH,

    @Json(name = "qna")
    QNA,

    @Json(name = "recommendations")
    RECOMMENDATIONS,

    @Json(name = "query_refinement")
    QUERY_REFINEMENT,
}
