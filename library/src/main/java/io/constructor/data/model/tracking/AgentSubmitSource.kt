package io.constructor.data.model.tracking

/**
 * Recommended values for the `source` of [io.constructor.core.ConstructorIo.trackAgentSubmit].
 * Any other non-empty string is also accepted by the API.
 */
object AgentSubmitSource {
    const val INPUT = "input"
    const val SUGGESTION = "suggestion"
    const val FOLLOW_UP = "follow_up"
}
