package io.constructor.core

import android.content.Context
import io.constructor.data.local.PreferencesHelper
import io.constructor.data.memory.ConfigMemoryHolder
import io.constructor.data.model.common.ResultsImpressionItem
import io.constructor.data.model.tracking.AgentMode
import io.constructor.data.model.tracking.AgentPageType
import io.constructor.data.model.tracking.AgentSubmitSource
import io.constructor.test.createTestDataManager
import io.constructor.util.RxSchedulersOverrideRule
import io.mockk.every
import io.mockk.mockk
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ConstructorIoAgentTrackingTest {

    @Rule
    @JvmField
    val overrideSchedulersRule = RxSchedulersOverrideRule()

    private lateinit var mockServer: MockWebServer
    private var constructorIo = ConstructorIo
    private val ctx = mockk<Context>()
    private val preferencesHelper = mockk<PreferencesHelper>()
    private val configMemoryHolder = mockk<ConfigMemoryHolder>()

    @Before
    fun setup() {
        mockServer = MockWebServer()
        mockServer.start()

        every { ctx.applicationContext } returns ctx

        every { preferencesHelper.apiKey } returns "copper-key"
        every { preferencesHelper.id } returns "wacko-the-guid"
        every { preferencesHelper.serviceUrl } returns mockServer.hostName
        every { preferencesHelper.port } returns mockServer.port
        every { preferencesHelper.scheme } returns "http"
        every { preferencesHelper.defaultItemSection } returns "Products"
        every { preferencesHelper.getSessionId(any(), any()) } returns 67

        every { configMemoryHolder.autocompleteResultCount } returns null
        every { configMemoryHolder.defaultAnalyticsTags } returns mapOf("appVersion" to "123", "appPlatform" to "Android")
        every { configMemoryHolder.userId } returns "player-three"
        every { configMemoryHolder.testCellParams } returns emptyList()
        every { configMemoryHolder.segments } returns listOf("mobile", "COUNTRY_US")

        val config = ConstructorIoConfig("dummyKey")
        val dataManager = createTestDataManager(preferencesHelper, configMemoryHolder)

        constructorIo.testInit(ctx, config, dataManager, preferencesHelper, configMemoryHolder)
    }

    @After
    fun tearDown() {
        mockServer.shutdown()
    }

    // --- trackAgentSubmit ---

    @Test
    fun trackAgentSubmit() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt").test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_submit"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
        assertEquals("wacko-the-guid", requestBody["i"])
        assertEquals("67", requestBody["s"])
        assertEquals("copper-key", requestBody["key"])
        assertEquals("{appVersion:123,appPlatform:Android}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentSubmitWithSection() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", sectionName = "Search Suggestions").test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("Search Suggestions", requestBody["section"])
        assert(request.path!!.contains("section=Search+Suggestions") || request.path!!.contains("section=Search%20Suggestions"))
    }

    @Test
    fun trackAgentSubmit500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt").test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_submit"))
    }

    @Test
    fun trackAgentSubmitTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt").test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_submit"))
    }

    // --- trackAgentResultLoadStarted ---

    @Test
    fun trackAgentResultLoadStarted() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt", intentResultId = "intent-123").test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_start"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("intent-123", requestBody["intent_result_id"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
    }

    @Test
    fun trackAgentResultLoadStarted500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt").test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_start"))
    }

    @Test
    fun trackAgentResultLoadStartedTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt").test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_start"))
    }

    // --- trackAgentResultLoadFinished ---

    @Test
    fun trackAgentResultLoadFinished() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25, intentResultId = "intent-123").test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_finish"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("25", requestBody["search_result_count"])
        assertEquals("intent-123", requestBody["intent_result_id"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
    }

    @Test
    fun trackAgentResultLoadFinished500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25).test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_finish"))
    }

    @Test
    fun trackAgentResultLoadFinishedTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25).test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_result_load_finish"))
    }

    // --- trackAgentResultClick ---

    @Test
    fun trackAgentResultClick() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal(
                "find me a red shirt",
                "result-123",
                itemId = "item-456",
                itemName = "Red Shirt",
                variationId = "var-789",
                intentResultId = "intent-123"
        ).test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_click"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("result-123", requestBody["search_result_id"])
        assertEquals("item-456", requestBody["item_id"])
        assertEquals("Red Shirt", requestBody["item_name"])
        assertEquals("var-789", requestBody["variation_id"])
        assertEquals("intent-123", requestBody["intent_result_id"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
    }

    @Test
    fun trackAgentResultClickWithSection() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal(
                "find me a red shirt",
                "result-123",
                sectionName = "Search Suggestions"
        ).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("Search Suggestions", requestBody["section"])
        assert(request.path!!.contains("section=Search+Suggestions") || request.path!!.contains("section=Search%20Suggestions"))
    }

    @Test
    fun trackAgentResultClick500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal("find me a red shirt", "result-123").test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_click"))
    }

    @Test
    fun trackAgentResultClickTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal("find me a red shirt", "result-123").test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_click"))
    }

    // --- trackAgentResultView ---

    @Test
    fun trackAgentResultView() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val items = listOf(
                ResultsImpressionItem("item-1", "Item One"),
                ResultsImpressionItem("item-2", "Item Two", variationId = "var-2")
        )
        val observer = ConstructorIo.trackAgentResultViewInternal(
                "find me a red shirt",
                "result-123",
                5,
                items,
                intentResultId = "intent-123"
        ).test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_view"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("result-123", requestBody["search_result_id"])
        assertEquals("5", requestBody["num_results_viewed"])
        assertEquals("intent-123", requestBody["intent_result_id"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
        assert(requestBody["items"]!!.contains("item_id:item-1"))
        assert(requestBody["items"]!!.contains("item_name:Item One"))
        assert(requestBody["items"]!!.contains("item_id:item-2"))
        assert(requestBody["items"]!!.contains("variation_id:var-2"))
    }

    @Test
    fun trackAgentResultViewCapsItemsAt100() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val items = (1..150).map { ResultsImpressionItem("item-$it", "Item $it") }
        val observer = ConstructorIo.trackAgentResultViewInternal(
                "find me a red shirt",
                "result-123",
                150,
                items
        ).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assert(requestBody["items"]!!.contains("item_id:item-100"))
        assert(!requestBody["items"]!!.contains("item_id:item-101"))
    }

    @Test
    fun trackAgentResultView500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultViewInternal("find me a red shirt", "result-123", 5).test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_view"))
    }

    @Test
    fun trackAgentResultViewTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultViewInternal("find me a red shirt", "result-123", 5).test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_result_view"))
    }

    // --- trackAgentSearchSubmit ---

    @Test
    fun trackAgentSearchSubmit() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal(
                "find me a red shirt",
                "red shirt",
                "result-123",
                intentResultId = "intent-123"
        ).test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_submit"))

        val requestBody = getRequestBody(request)
        assertEquals("find me a red shirt", requestBody["intent"])
        assertEquals("red shirt", requestBody["search_term"])
        assertEquals("result-123", requestBody["search_result_id"])
        assertEquals("intent-123", requestBody["intent_result_id"])
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assert(request.path!!.contains("section=Products"))
    }

    @Test
    fun trackAgentSearchSubmitWithSection() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal(
                "find me a red shirt",
                "red shirt",
                "result-123",
                sectionName = "Search Suggestions"
        ).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("Search Suggestions", requestBody["section"])
        assert(request.path!!.contains("section=Search+Suggestions") || request.path!!.contains("section=Search%20Suggestions"))
    }

    @Test
    fun trackAgentSearchSubmit500() {
        val mockResponse = MockResponse().setResponseCode(500).setBody("Internal server error")
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal("find me a red shirt", "red shirt", "result-123").test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_submit"))
    }

    @Test
    fun trackAgentSearchSubmitTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal("find me a red shirt", "red shirt", "result-123").test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/assistant_search_submit"))
    }

    // --- Analytics tags ---

    @Test
    fun trackAgentSubmitWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentResultLoadStartedWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt", analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentResultLoadFinishedWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25, analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentResultClickWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal("find me a red shirt", "result-123", analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentResultViewWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultViewInternal("find me a red shirt", "result-123", 5, analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentSearchSubmitWithAnalyticsTags() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal("find me a red shirt", "red shirt", "result-123", analyticsTags = mapOf("test" to "test1", "appVersion" to "150")).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("{appVersion:150,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    // --- User ID and segments ---

    @Test
    fun trackAgentSubmitWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt").test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    @Test
    fun trackAgentResultLoadStartedWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt").test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    @Test
    fun trackAgentResultLoadFinishedWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    @Test
    fun trackAgentResultClickWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultClickInternal("find me a red shirt", "result-123").test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    @Test
    fun trackAgentResultViewWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentResultViewInternal("find me a red shirt", "result-123", 5).test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    @Test
    fun trackAgentSearchSubmitWithUserIdAndSegments() {
        val mockResponse = MockResponse().setResponseCode(204)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentSearchSubmitInternal("find me a red shirt", "red shirt", "result-123").test()
        observer.assertComplete()
        val request = awaitRequest()

        val requestBody = getRequestBody(request)
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
    }

    // --- Thread ID ---

    @Test
    fun trackAgentSubmitWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
    }

    @Test
    fun trackAgentSubmitOmitsThreadIdAndSourceWhenNotProvided() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertFalse(requestBody.containsKey("thread_id"))
        assertFalse(requestBody.containsKey("source"))
    }

    @Test
    fun trackAgentSubmitOmitsEmptyThreadIdAndSource() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", threadId = "", source = "").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertFalse(requestBody.containsKey("thread_id"))
        assertFalse(requestBody.containsKey("source"))
    }

    @Test
    fun trackAgentResultLoadStartedWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentResultLoadStartedInternal("find me a red shirt", intentResultId = "intent-123", threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
        assertEquals("intent-123", requestBody["intent_result_id"])
    }

    @Test
    fun trackAgentResultLoadFinishedWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentResultLoadFinishedInternal("find me a red shirt", 25, threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
        assertEquals("25", requestBody["search_result_count"])
    }

    @Test
    fun trackAgentResultClickWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentResultClickInternal("find me a red shirt", "result-123", itemId = "item-456", threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
        assertEquals("item-456", requestBody["item_id"])
    }

    @Test
    fun trackAgentResultViewWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentResultViewInternal("find me a red shirt", "result-123", 5, threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
        assertEquals("5", requestBody["num_results_viewed"])
    }

    @Test
    fun trackAgentSearchSubmitWithThreadId() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentSearchSubmitInternal("find me a red shirt", "red shirt", "result-123", threadId = "thread-123").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("thread-123", requestBody["thread_id"])
        assertEquals("red shirt", requestBody["search_term"])
    }

    // --- Submit source ---

    @Test
    fun trackAgentSubmitWithEachSource() {
        listOf(AgentSubmitSource.INPUT to "input", AgentSubmitSource.SUGGESTION to "suggestion", AgentSubmitSource.FOLLOW_UP to "follow_up").forEach { (source, expected) ->
            mockServer.enqueue(MockResponse().setResponseCode(204))

            val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", threadId = "thread-123", source = source).test()
            observer.assertComplete()
            val requestBody = getRequestBody(awaitRequest())
            assertEquals(expected, requestBody["source"])
            assertEquals("thread-123", requestBody["thread_id"])
            assertEquals("find me a red shirt", requestBody["intent"])
        }
    }

    @Test
    fun trackAgentSubmitPassesThroughCustomSource() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentSubmitInternal("find me a red shirt", source = "voice").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("voice", requestBody["source"])
    }

    // --- trackAgentButtonClick ---

    @Test
    fun trackAgentButtonClick() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "assistant").test()
        observer.assertComplete()
        val request = awaitRequest()
        assertEquals("POST", request.method)
        assert(request.path!!.startsWith("/v2/behavioral_action/ai_agent_button_click"))
        assert(request.path!!.contains("section=Products"))

        val requestBody = getRequestBody(request)
        assertEquals("chat", requestBody["mode"])
        assertEquals("assistant", requestBody["agent_domain"])
        assertFalse(requestBody.containsKey("position_on_page"))
        assertFalse(requestBody.containsKey("page_type"))
        assertFalse(requestBody.containsKey("instance_id"))
        assertEquals("true", requestBody["beacon"])
        assertEquals("Products", requestBody["section"])
        assertEquals("wacko-the-guid", requestBody["i"])
        assertEquals("67", requestBody["s"])
        assertEquals("copper-key", requestBody["key"])
        assertEquals("player-three", requestBody["ui"])
        assertEquals("[mobile,COUNTRY_US]", requestBody["us"])
        assertEquals("{appVersion:123,appPlatform:Android}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentButtonClickWithAllParameters() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentButtonClickInternal(
                mode = AgentMode.SEARCH,
                agentDomain = "explorer",
                positionOnPage = "search_bar",
                pageType = AgentPageType.PDP,
                instanceId = 2,
                sectionName = "Search Suggestions",
                analyticsTags = mapOf("test" to "test1")
        ).test()
        observer.assertComplete()
        val request = awaitRequest()
        assert(request.path!!.contains("section=Search+Suggestions") || request.path!!.contains("section=Search%20Suggestions"))

        val requestBody = getRequestBody(request)
        assertEquals("search", requestBody["mode"])
        assertEquals("explorer", requestBody["agent_domain"])
        assertEquals("search_bar", requestBody["position_on_page"])
        assertEquals("pdp", requestBody["page_type"])
        assertEquals("2", requestBody["instance_id"])
        assertEquals("Search Suggestions", requestBody["section"])
        assertEquals("{appVersion:123,appPlatform:Android,test:test1}", requestBody["analytics_tags"])
    }

    @Test
    fun trackAgentButtonClickSerializesEveryModeAndPageType() {
        val modes = mapOf(
                AgentMode.CHAT to "chat",
                AgentMode.SEARCH to "search",
                AgentMode.QNA to "qna",
                AgentMode.RECOMMENDATIONS to "recommendations",
                AgentMode.QUERY_REFINEMENT to "query_refinement"
        )
        val pageTypes = mapOf(
                AgentPageType.HOME to "home",
                AgentPageType.PLP to "plp",
                AgentPageType.PDP to "pdp",
                AgentPageType.SEARCH to "search",
                AgentPageType.COLLECTION to "collection",
                AgentPageType.EMAIL_CAMPAIGN to "email_campaign",
                AgentPageType.CART to "cart"
        )
        assertEquals(AgentMode.values().toSet(), modes.keys)
        assertEquals(AgentPageType.values().toSet(), pageTypes.keys)

        modes.forEach { (mode, expected) ->
            mockServer.enqueue(MockResponse().setResponseCode(204))
            ConstructorIo.trackAgentButtonClickInternal(mode, "assistant").test().assertComplete()
            assertEquals(expected, getRequestBody(awaitRequest())["mode"])
        }
        pageTypes.forEach { (pageType, expected) ->
            mockServer.enqueue(MockResponse().setResponseCode(204))
            ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "assistant", pageType = pageType).test().assertComplete()
            assertEquals(expected, getRequestBody(awaitRequest())["page_type"])
        }
    }

    @Test
    fun trackAgentButtonClickWithOnlyMode() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.QNA).test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertEquals("qna", requestBody["mode"])
        assertFalse(requestBody.containsKey("agent_domain"))
    }

    @Test
    fun trackAgentButtonClickOmitsEmptyAgentDomain() {
        mockServer.enqueue(MockResponse().setResponseCode(204))

        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "").test()
        observer.assertComplete()
        val requestBody = getRequestBody(awaitRequest())
        assertFalse(requestBody.containsKey("agent_domain"))
    }

    @Test
    fun trackAgentButtonClickRejectsNonPositiveInstanceId() {
        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "assistant", instanceId = 0).test()
        observer.assertError(IllegalArgumentException::class.java)
        assertEquals(0, mockServer.requestCount)
    }

    @Test
    fun trackAgentButtonClick500() {
        mockServer.enqueue(MockResponse().setResponseCode(500).setBody("Internal server error"))

        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "assistant").test()
        observer.assertError { true }
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/ai_agent_button_click"))
    }

    @Test
    fun trackAgentButtonClickTimeout() {
        val mockResponse = MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error")
                .setBodyDelay(5, TimeUnit.SECONDS)
        mockServer.enqueue(mockResponse)

        val observer = ConstructorIo.trackAgentButtonClickInternal(AgentMode.CHAT, "assistant").test()
        observer.awaitDone(6, TimeUnit.SECONDS)
        observer.assertError(SocketTimeoutException::class.java)
        val request = awaitRequest()
        assert(request.path!!.startsWith("/v2/behavioral_action/ai_agent_button_click"))
    }

    private fun awaitRequest(): RecordedRequest {
        return mockServer.takeRequest(1, TimeUnit.SECONDS)
                ?: throw AssertionError("Expected request but timed out")
    }
}
