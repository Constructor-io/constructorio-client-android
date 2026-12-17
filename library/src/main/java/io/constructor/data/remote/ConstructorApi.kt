package io.constructor.data.remote

import io.constructor.data.model.autocomplete.AutocompleteResponse
import io.constructor.data.model.browse.*
import io.constructor.data.model.tracking.AgentResultClickRequestBody
import io.constructor.data.model.tracking.AgentResultLoadFinishedRequestBody
import io.constructor.data.model.tracking.AgentResultLoadStartedRequestBody
import io.constructor.data.model.tracking.AgentResultViewRequestBody
import io.constructor.data.model.tracking.AgentSearchSubmitRequestBody
import io.constructor.data.model.tracking.AgentSubmitRequestBody
import io.constructor.data.model.tracking.GenericResultClickRequestBody
import io.constructor.data.model.tracking.ItemDetailLoadRequestBody
import io.constructor.data.model.tracking.MediaImpressionRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentAnswerFeedbackRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentAnswerViewRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentItemRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentQuestionRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentResultClickRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentViewRequestBody
import io.constructor.data.model.tracking.ProductInsightsAgentViewsRequestBody
import io.constructor.data.model.tracking.ResultsImpressionViewRequestBody
import io.constructor.data.model.conversion.ConversionRequestBody
import io.constructor.data.model.purchase.PurchaseRequestBody
import io.constructor.data.model.quiz.*
import io.constructor.data.model.recommendations.RecommendationResultClickRequestBody
import io.constructor.data.model.recommendations.RecommendationResultViewRequestBody
import io.constructor.data.model.recommendations.RecommendationPageResponse
import io.constructor.data.model.recommendations.RecommendationsResponse
import io.constructor.data.model.search.*
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.adapter.rxjava2.Result
import retrofit2.http.*

/**
 * @suppress
 */
interface ConstructorApi {

    @GET
    fun getAutocompleteResults(@Url autocompleteUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getAutocompleteResultsCRT(@Url autocompleteUrl: String): AutocompleteResponse

    @GET(ApiPaths.URL_AUTOCOMPLETE_SELECT_EVENT)
    fun trackAutocompleteSelect(@Path("term") term: String,
                                @QueryMap data: Map<String, String>,
                                @QueryMap(encoded = true) encodedData: Map<String, String>): Completable

    @GET(ApiPaths.URL_SEARCH_SUBMIT_EVENT)
    fun trackSearchSubmit(@Path("term") term: String,
                          @QueryMap data: Map<String, String>,
                          @QueryMap(encoded = true) encodedData: Map<String, String>): Completable

    @GET(ApiPaths.URL_SESSION_START_EVENT)
    fun trackSessionStart(@QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_CONVERSION_EVENT)
    fun trackConversion(@Body conversionRequestBody: ConversionRequestBody,
                        @QueryMap params: Map<String, String>): Completable

    @GET(ApiPaths.URL_SEARCH_RESULT_CLICK_EVENT)
    fun trackSearchResultClick(@Path("term") term: String,
                               @Query("name") itemName: String,
                               @Query("customer_id") customerId: String,
                               @Query("variation_id") variationId: String?,
                               @QueryMap params: Map<String, String>,
                               @QueryMap(encoded = true) encodedData: Map<String, String>): Completable

    @POST(ApiPaths.URL_SEARCH_RESULT_LOAD_EVENT)
    fun trackSearchResultsLoaded(@Body searchRequestBody: SearchResultLoadRequestBody,
                                 @QueryMap params: Map<String, String>): Completable

    @GET(ApiPaths.URL_BEHAVIOR)
    fun trackInputFocus(@Query("term") term: String?, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PURCHASE)
    fun trackPurchase(@Body purchaseRequestBody: PurchaseRequestBody,
                      @QueryMap params: Map<String, String>): Completable

    @GET
    fun getSearchResults(@Url searchUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getSearchResultsCRT(@Url autocompleteUrl: String): SearchResponse

    @GET
    fun getBrowseResults(@Url browseUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getBrowseResultsCRT(@Url browseUrl: String): BrowseResponse

    @GET
    fun getBrowseFacetsResults(@Url browseFacetsUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getBrowseFacetsResultsCRT(@Url browseFacetsUrl: String): BrowseFacetsResponse

    @GET
    fun getBrowseFacetOptionsResults(@Url browseFacetOptionsUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getBrowseFacetOptionsResultsCRT(@Url browseFacetOptionsUrl: String): BrowseFacetOptionsResponse

    @GET
    fun getBrowseGroupsResults(@Url browseGroupsUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getBrowseGroupsResultsCRT(@Url browseGroupsUrl: String): BrowseGroupsResponse

    @POST(ApiPaths.URL_BROWSE_RESULT_CLICK_EVENT)
    fun trackBrowseResultClick(@Body browseResultClickRequestBody: BrowseResultClickRequestBody,
                               @QueryMap params: Map<String, String?>,
                               @QueryMap(encoded = true) encodedData: Map<String, String>): Completable

    @POST(ApiPaths.URL_BROWSE_RESULT_LOAD_EVENT)
    fun trackBrowseResultsLoaded(@Body browseRequestBody: BrowseResultLoadRequestBody,
                                 @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_ITEM_DETAIL_LOAD_EVENT)
    fun trackItemDetailLoaded(@Body itemDetailLoadRequestBody: ItemDetailLoadRequestBody,
                                 @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_RESULT_CLICK_EVENT)
    fun trackGenericResultClick(@Body resultClickRequestBody: GenericResultClickRequestBody,
                              @QueryMap params: Map<String, String>): Completable

    @GET
    fun getRecommendationResults(@Url recommendationUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getRecommendationResultsCRT(@Url recommendationUrl: String): RecommendationsResponse

    @GET
    fun getRecommendationPageResults(@Url recommendationPageUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getRecommendationPageResultsCRT(@Url recommendationPageUrl: String): RecommendationPageResponse

    @POST(ApiPaths.URL_RECOMMENDATION_RESULT_CLICK_EVENT)
    fun trackRecommendationResultClick(@Body recommendationResultClickRequestBody: RecommendationResultClickRequestBody,
                                       @QueryMap params: Map<String, String?>): Completable

    @POST(ApiPaths.URL_RECOMMENDATION_RESULT_VIEW_EVENT)
    fun trackRecommendationResultsView(@Body recommendationResultViewRequestBody: RecommendationResultViewRequestBody,
                                       @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_QUIZ_RESULT_CLICK_EVENT)
    fun trackQuizResultClick(@Body quizResultClickRequestBody: QuizResultClickRequestBody,
                                       @QueryMap params: Map<String, String?>): Completable

    @POST(ApiPaths.URL_QUIZ_RESULT_LOAD_EVENT)
    fun trackQuizResultLoad(@Body quizResultLoadRequestBody: QuizResultLoadRequestBody,
                                       @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_QUIZ_CONVERSION_EVENT)
    fun trackQuizConversion(@Body quizConversionRequestBody: QuizConversionRequestBody,
                            @QueryMap params: Map<String, String>): Completable

    @POST
    fun trackMediaImpressionView(@Url url: String, @Body mediaImpressionRequestBody: MediaImpressionRequestBody): Completable

    @POST
    fun trackMediaImpressionClick(@Url url: String, @Body mediaImpressionRequestBody: MediaImpressionRequestBody): Completable

    @POST(ApiPaths.URL_RESULTS_IMPRESSION_VIEW_EVENT)
    fun trackResultsImpressionView(@Body body: ResultsImpressionViewRequestBody, @QueryMap params: Map<String, String>): Completable

    @GET
    fun getQuizNextQuestion(@Url quizUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getQuizNextQuestionCRT(@Url quizUrl: String): QuizQuestionResponse

    @GET
    fun getQuizResults(@Url quizUrl: String): Single<Result<ResponseBody>>

    @GET
    suspend fun getQuizResultsCRT(@Url quizUrl: String): QuizResultsResponse

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_FOCUS_EVENT)
    fun trackProductInsightsAgentFocus(@Body body: ProductInsightsAgentItemRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_OUT_OF_VIEW_EVENT)
    fun trackProductInsightsAgentOutOfView(@Body body: ProductInsightsAgentItemRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_VIEW_EVENT)
    fun trackProductInsightsAgentView(@Body body: ProductInsightsAgentViewRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_VIEWS_EVENT)
    fun trackProductInsightsAgentViews(@Body body: ProductInsightsAgentViewsRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_QUESTION_CLICK_EVENT)
    fun trackProductInsightsAgentQuestionClick(@Body body: ProductInsightsAgentQuestionRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_QUESTION_SUBMIT_EVENT)
    fun trackProductInsightsAgentQuestionSubmit(@Body body: ProductInsightsAgentQuestionRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_ANSWER_FEEDBACK_EVENT)
    fun trackProductInsightsAgentAnswerFeedback(@Body body: ProductInsightsAgentAnswerFeedbackRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_RESULT_CLICK_EVENT)
    fun trackProductInsightsAgentResultClick(@Body body: ProductInsightsAgentResultClickRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_PRODUCT_INSIGHTS_AGENT_ANSWER_VIEW_EVENT)
    fun trackProductInsightsAgentAnswerView(@Body body: ProductInsightsAgentAnswerViewRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_SUBMIT_EVENT)
    fun trackAgentSubmit(@Body body: AgentSubmitRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_RESULT_LOAD_STARTED_EVENT)
    fun trackAgentResultLoadStarted(@Body body: AgentResultLoadStartedRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_RESULT_LOAD_FINISHED_EVENT)
    fun trackAgentResultLoadFinished(@Body body: AgentResultLoadFinishedRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_RESULT_CLICK_EVENT)
    fun trackAgentResultClick(@Body body: AgentResultClickRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_RESULT_VIEW_EVENT)
    fun trackAgentResultView(@Body body: AgentResultViewRequestBody, @QueryMap params: Map<String, String>): Completable

    @POST(ApiPaths.URL_AGENT_SEARCH_SUBMIT_EVENT)
    fun trackAgentSearchSubmit(@Body body: AgentSearchSubmitRequestBody, @QueryMap params: Map<String, String>): Completable
}
