[![Release](https://jitpack.io/v/Constructor-io/constructorio-client-android.svg)](https://jitpack.io/#Constructor-io/constructorio-client-android) ![Android min](https://img.shields.io/badge/Android-4.4%2B-green.svg) [![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/Constructor-io/constructorio-client-android/blob/master/LICENSE)

# Constructor.io Android Client

An Android Client for [Constructor.io](http://constructor.io/).  [Constructor.io](http://constructor.io/) provides search as a service that optimizes results using artificial intelligence (including natural language processing, re-ranking to optimize for conversions, and user personalization).

## Documentation
Full API documentation is available on [Github Pages](https://constructor-io.github.io/constructorio-client-android/)

## 1. Install

Please follow the directions at [Jitpack.io](https://jitpack.io/#Constructor-io/constructorio-client-android/v2.48.0) to add the client to your project.

## 2. Retrieve an API key

You can find this in your [Constructor.io dashboard](https://constructor.io/dashboard).  Contact sales if you'd like to sign up, or support if you believe your company already has an account.

## 3. Create a Client Instance

```kotlin
import io.constructor.core.ConstructorIo
import io.constructor.core.ConstructorIoConfig

// Create the client config
val config = ConstructorIoConfig(
  apiKey = "YOUR API KEY",
  serviceUrl = "ac.cnstrc.com" // default
)

// Create the client instance
ConstructorIo.init(this, config)

// Set the user ID (for a logged in user) used for cross device personalization
ConstructorIo.userId = "uid"
```
## 4. Retrieving the client_id and session_id
If you are retrieving results from your backend servers instead of directly using our SDK, there are certain personalization parameters that are needed to be passed along with your requests. And those parameters can be accessed from the Constructor instance.

1. **Client Id**
This Can be retrieved by calling **getClientId** function on the client sdk instance.
```kotlin
var constructorClientId = ConstructorIo.getClientId()
```
2. **Session Id**
This Can be retrieved by calling **getSessionId** function on the client sdk instance.
```kotlin
var constructorSessionId = ConstructorIo.getSessionId()
```

In most cases, you will want to store those parameters as cookies preferably as **ConstructorioID_client_id** and **ConstructorioID_session_id** to be sent with your requests to your backend servers.

## 5. Setting test cell information for A/B tests
When A/B testing, it is important to specify which cell the user is being assigned to. Information about the test cell can be set through the `ConstructorIoConfig` object.

```kotlin
var ConstructorIoConfig(
  apiKey = "YOUR API KEY",
  serviceUrl = "ac.cnstrc.com", // default
  testCells = listOf("constructorio_test" to "control_1")
)

// Create the client instance
ConstructorIo.init(this, config)

// The test cells can be edited after creating the client instance
constructorIo.testCells = listOf("constructorio_test" to "control_1")
```

## 6. Request Autocomplete Results

```kotlin
// To specify the number of results you want to have returned from each section, you will need to
// ... configure this within the ConstructorIoConfig object before instantiating the client
var config = ConstructorIoConfig(apiKey = "YOUR_API_KEY", autocompleteResultCount = mapOf("Products" to 6, "Search Suggestions" to 10))
ConstructorIo.init(this, config)

var query = "Dav"
var selectedFacet: HashMap<String, MutableList<String>>? = null
var variationsMap: VariationsMap = VariationsMap(
  groupBy = listOf(mapOf("name" to "Color", "field" to "data.color")),
  values = mapOf(
    "min_price" to mapOf("aggregation" to "min", "field" to "data.price"),
    "max_price" to mapOf("aggregation" to "max", "field" to "data.price"),
  ),
  dtype = "array",
  filterBy = """{"and":[{"field":"data.brand","value":"Best Brand"}]}""",
)

// Using RxJava
ConstructorIo.getAutocompleteResults(query, selectedFacet?.map { it.key to it.value }, variationsMap = variationsMap)
.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
.subscribe {
  it.onValue {
    it?.let {
      view.renderData(it)
    }
  }
}

// Using Coroutines
runBlocking {
  launch {
    try {
      val autocompleteResults = ConstructorIo.getAutocompleteResultsCRT(query, selectedFacet?.map { it.key to it.value })
      // Do something with autocompleteResults
    } catch (e: Exception) {
      println(e)
    }
  }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val autocompleteRequest = AutocompleteRequest.Builder("potato")
  .setNumResultsPerSection(mapOf(
    "Products" to 6,
    "Search Suggestions" to 8
  ))
  .setFilters(mapOf(
    "group_id" to listOf("G123"),
    "availability" to listOf("US", "CA")
  ))
  .setVariationsMap(variationsMap)
  .build()

// Creating a request using DSL
val autocompleteRequest = AutocompleteRequest.build("potato") {
  numResultsPerSection = mapOf(
    "Products" to 6,
    "Search Suggestions" to 8
  )
  filters = mapOf(
    "group_id" to listOf("G123"),
    "availability" to listOf("US", "CA")
  )
}

ConstructorIo.getAutocompleteResults(autocompleteRequest)
```

## 7. Request Search Results

```kotlin
var page = 1
var perPage = 10
var query = "Dave's bread"
var selectedFacets: HashMap<String, MutableList<String>>? = null
var selectedSortOption: SortOption? = null
var variationsMap: VariationsMap = VariationsMap(
  groupBy = listOf(mapOf("name" to "Color", "field" to "data.color")),
  values = mapOf(
    "min_price" to mapOf("aggregation" to "min", "field" to "data.price"),
    "max_price" to mapOf("aggregation" to "max", "field" to "data.price"),
  ),
  dtype = "array",
  """{"and":[{"field":"data.brand","value":"Best Brand"}]}""",
)
var preFilterExpression = """{ "and": [ { "name": "Color", "value": "green" } ] }"""


// Using RxJava
ConstructorIo.getSearchResults(query, selectedFacets?.map { it.key to it.value }, page = page, perPage = perPage, sortBy = selectedSortOption?.sortBy, sortOrder = selectedSortOption?.sortOrder, variationsMap = variationsMap, preFilterExpression = preFilterExpression)
.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
.subscribe {
  it.onValue {
    it.response?.let {
      view.renderData(it)
    }
  }
}

// Using Coroutines
runBlocking {
  launch {
    try {
      val searchResults = ConstructorIo.getSearchResultsCRT(query)
      // Do something with searchResults
    } catch (e: Exception) {
      println(e)
    }
  }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val searchRequest = SearchRequest.Builder("potato")
  .setFilters(mapOf(
    "group_id" to listOf("G123"),
    "Brand" to listOf("Kings")
  ))
  .setHiddenFields(listOf("hidden_field_1", "hidden_field_2"))
  .setVariationsMap(variationsMap)
  .setPreFilterExpression(preFilterExpression)
  .build()

// Creating a request using DSL
val searchRequest = SearchRequest.build("potato") {
  filters = mapOf(
    "group_id" to listOf("G123"),
    "Brand" to listOf("Kings")
  )
  hiddenFields = listOf("hidden_field_1", "hidden_field_2")
}

ConstructorIo.getSearchResults(searchRequest)
```

## 8. Request Browse Results

```kotlin
var page = 1
var perPage = 10
var filterName = "group_id"
var filterValue = "Beverages"
var selectedFacets: HashMap<String, MutableList<String>>? = null
var selectedSortOption: SortOption? = null
var variationsMap: VariationsMap = VariationsMap(
  groupBy = listOf(mapOf("name" to "Color", "field" to "data.color")),
  values = mapOf(
    "min_price" to mapOf("aggregation" to "min", "field" to "data.price"),
    "max_price" to mapOf("aggregation" to "max", "field" to "data.price"),
  ),
  dtype = "array",
  """{"and":[{"field":"data.brand","value":"Best Brand"}]}"""
)
var preFilterExpression = """{ "and": [ { "name": "Color", "value": "green" } ] }"""


// Using RxJava
ConstructorIo.getBrowseResults(filterName, filterValue, selectedFacets?.map { it.key to it.value }, page = page, perPage = perPage, sortBy = selectedSortOption?.sortBy, sortOrder = selectedSortOption?.sortOrder, variationsMap = variationsMap, preFilterExpression = preFilterExpression)
.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
.subscribe {
  it.onValue {
    it.response?.let {
      view.renderData(it)
    }
  }
}

// Using Coroutines
runBlocking {
  launch {
    try {
      val browseResults = ConstructorIo.getBrowseResultsCRT(filterName, filterValue)
      // Do something with browseResults
    } catch (e: Exception) {
      println(e)
    }
  }
}
```

## 8.1 Request Browse Items Results

```kotlin
var itemIds = listOf("item1", "item2")
var selectedFilters: List<Pair<String, List<String>>>? = null
var browseItemsRequest = BrowseItemsRequest.Builder(itemIds)
    .setFilters(selectedFilters)
    .build()

// Using RxJava
ConstructorIo.getBrowseItemsResults(browseItemsRequest)
.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
.subscribe {
  it.onValue {
    it.response?.let {
      view.renderData(it)
    }
  }
}

// Using Coroutines
runBlocking {
  launch {
    try {
      val browseResults = constructorIo.getBrowseItemsResultsCRT(filterName, filterValue)
      // Do something with browseResults
    } catch (e: Exception) {
      println(e)
    }
  }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val browseRequest = BrowseRequest.Builder("group_id", "123")
  .setFilters(mapOf(
    "group_id" to listOf("G1234"),
    "Brand" to listOf("Cnstrc"),
    "Color" to listOf("Red", "Blue")
  ))
  .setHiddenFacets(listOf("hidden_facet_1", "hidden_facet_2"))
  .setVariationsMap(variationsMap)
  .setPreFilterExpression(preFilterExpression)
  .build()

// Creating a request using DSL
val browseRequest = BrowseRequest.build("group_id", "123") {
  filters = mapOf(
    "group_id" to listOf("G1234"),
    "Brand" to listOf("Cnstrc"),
    "Color" to listOf("Red", "Blue")
  )
  hiddenFacets = listOf("hidden_facet_1", "hidden_facet_2")
}

ConstructorIo.getBrowseResults(browseRequest)
```

## 9. Request Recommendation Results

```kotlin
var numResults = 6
var perPage = 10
var podId = "best_sellers"
var selectedFacets: HashMap<String, MutableList<String>>? = null
var variationsMap: VariationsMap = VariationsMap(
  groupBy = listOf(mapOf("name" to "Color", "field" to "data.color")),
  values = mapOf(
    "min_price" to mapOf("aggregation" to "min", "field" to "data.price"),
    "max_price" to mapOf("aggregation" to "max", "field" to "data.price"),
  ),
  dtype = "array",
  """{"and":[{"field":"data.brand","value":"Best Brand"}]}""",
)
var preFilterExpression = """{ "and": [ { "name": "Color", "value": "green" } ] }"""


// Using RxJava
ConstructorIo.getRecommendationResults(podId, selectedFacets?.map { it.key to it.value }, numResults, variationsMap = variationsMap, preFilterExpression = preFilterExpression)
.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
.subscribe {
  it.onValue {
    it.response?.let {
      view.renderData(it)
    }
  }
}

// Using Coroutines
runBlocking {
  launch {
    try {
      val recommendationResults = ConstructorIo.getRecommendationResultsCRT(podId)
      // Do something with recommendationResults
    } catch (e: Exception) {
      println(e)
    }
  }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val recommendationsRequest = RecommendationsRequest.Builder("product_detail_page")
  .setItemIds(listOf("item_id_123"))
  .setVariationsMap(variationsMap)
  .build()

// Creating a request using DSL
val recommendationsRequest = RecommendationsRequest.build("product_detail_page") {
  itemIds = listOf("item_id_123")
}

ConstructorIo.getRecommendationResults(recommendationsRequest)
```

## 10. Request Quiz Next Question

```kotlin
val quizId = "quiz-id-1"
val answers = listOf(
    listOf("1"), 
    listOf("1, 2"), 
    listOf("true"), 
)
val versionId = "version-1"
val sectionName = "Products"

// Using RxJava
ConstructorIo.getQuizNextQuestion(quizId, answers, versionId, sectionName)
    .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
    .subscribe {
        it.onValue {
            it.response?.let {
                view.renderData(it)
            }
        }
    }

// Using Coroutines
runBlocking {
    launch {
        try {
            val quizNextQuestion = ConstructorIo.getQuizNextQuestionCRT(quizId, answers, versionId, sectionName)
            // Do something with quizNextQuestion
        } catch (e: Exception) {
            // Handle error
            println(e)
        }
    }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val quizRequest = QuizRequest.Builder("quiz-id-1")
    .setAnswers(listOf(
        listOf("1"),
        listOf("1, 2"),
        listOf("true"),
    ))
    .setVersionId("version-1")
    .setSection("Products")
    .build()

// Creating a request using DSL
val quizRequest = QuizRequest.build("quiz-id-1") {
    answers = listOf(
        listOf("1"),
        listOf("1, 2"),
        listOf("true"),
    )
    versionId = "version-1"
    section = "Products"
}

ConstructorIo.getQuizNextQuestion(quizRequest)
```

## 11. Request Quiz Results

```kotlin
val quizId = "quiz-id-1"
val answers = listOf(
    listOf("1"), 
    listOf("1, 2"), 
    listOf("true"), 
)
val versionId = "version-1"
val sectionName = "Products"

// Using RxJava
ConstructorIo.getQuizResults(quizId, answers, versionId, sectionName)
    .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
    .subscribe {
        it.onValue {
            it.response?.let {
                view.renderData(it)
            }
        }
    }

// Using Coroutines
runBlocking {
    launch {
        try {
            val quizResults = ConstructorIo.getQuizResultCRT(quizId, answers, versionId, sectionName)
            // Do something with quizResults
        } catch (e: Exception) {
            // Handle error
            println(e)
        }
    }
}
```

### Alternative using Request Builder or DSL
```kotlin
// Creating a request using Request Builder
val quizRequest = QuizRequest.Builder("quiz-id-1")
    .setAnswers(listOf(
        listOf("1"),
        listOf("1, 2"),
        listOf("true"),
    ))
    .setVersionId("version-1")
    .setSection("Products")
    .build()

// Creating a request using DSL
val quizRequest = QuizRequest.build("quiz-id-1") {
    answers = listOf(
        listOf("1"),
        listOf("1, 2"),
        listOf("true"),
    )
    versionId = "version-1"
    section = "Products"
}

ConstructorIo.getQuizResults(quizRequest)
```

## 12. Instrument Behavioral Events

The Android Client sends behavioral events to [Constructor.io](http://constructor.io/) in order to continuously learn and improve results for future Autosuggest and Search requests.  The Client only sends events in response to being called by the consuming app or in response to user interaction . For example, if the consuming app never calls the SDK code, no events will be sent.  Besides the explicitly passed in event parameters, all user events contain a GUID based user ID that the client sets to identify the user as well as a session ID.

Three types of these events exist:

1. **General Events** are sent as needed when an instance of the Client is created or initialized
2. **Autocomplete Events** measure user interaction with autocomplete results
3. **Search Events** measure user interaction with search results
4. **Browse Events** measure user interaction with browse results
4. **Recommendation Events** measure user interaction with recommendation results
5. **Quiz Events** measure user interaction with quiz results
6. **Conversion Events** measure user events like `add to cart` or `purchase`
7. **Product Insights Agent Events** measure user interaction with the Product Insights Agent
8. **Agent Search Assistant (ASA) Events** measure user interaction with the AI agent search assistant

### Autocomplete Events

```kotlin
// Track when the user focuses into the search bar (searchTerm)
ConstructorIo.trackInputFocus("")

// Track when the user selects an autocomplete suggestion (searchTerm, originalQuery, sectionName)
ConstructorIo.trackAutocompleteSelect("toothpicks", "tooth", "Search Suggestions")

// Track when the user selects an autocomplete suggestion with an item ID (searchTerm, originalQuery, sectionName, resultGroup, resultID, itemID)
ConstructorIo.trackAutocompleteSelect("Fashionable Toothpicks", "tooth", "Products", itemID = "1234567-AB")

// Track when the user submits a search  (searchTerm, originalQuery)
ConstructorIo.trackSearchSubmit("toothpicks", "tooth")

// Track when the user submits a search with additional parameters, i.e. analytics tags
// Request level analytics tags are merged with the default analytics tags passed on initialization
val request = SearchSubmitTrackingData.build("toothpicks", "tooth") {
    setAnalyticsTags(mapOf("relatedSearchTerm" to "true"))
}
ConstructorIo.trackSearchSubmit(request)
```

### Search Events

`resultId` is required on search results loaded events when the search response returns a `result_id`. Use the request builder and call `setResultId` with the `resultId` from the `SearchResponse` that produced the results. The shorter `trackSearchResultsLoaded` overloads do not accept it.

```kotlin
// Track when search results are loaded into view (searchTerm, resultCount, customerIds of shown items)
ConstructorIo.trackSearchResultsLoaded("tooth", 789, arrayOf("1234567-AB", "1234567-AB"))

// Track when search results are loaded into view using a request builder (searchTerm, resultCount)
val searchResultsLoadedRequest = SearchResultsLoadedData.build("tooth", 789) {
  setItems(listOf(TrackingItem("1234567-AB", "RED", null, null)))
  setSectionName("Products")
  setUrl("https://constructor.io/search?q=tooth")
  setResultId("179b8a0e-3799-4a31-be87-127b06871de2")
  setResultPage(3) // or setResultOffset(20) on infinite-scroll pages: set only one of the two
  setSortOrder("ascending")
  setSortBy("price")
  setSelectedFilters(mapOf("brand" to listOf("XYZ"), "color" to listOf("black")))
}
ConstructorIo.trackSearchResultsLoaded(searchResultsLoadedRequest)

// Track when a search result is clicked (itemName, customerId, searchTerm, sectionName, resultId)
ConstructorIo.trackSearchResultClick("Fashionable Toothpicks", "1234567-AB", "tooth", "Products", "179b8a0e-3799-4a31-be87-127b06871de2")

// v2.18.4+ only
// Track when a search result is clicked (itemName, customerId, variationId, searchTerm, sectionName, resultId)
ConstructorIo.trackSearchResultClick("Fashionable Toothpicks", "1234567-AB", "RED", "tooth", "Products", "179b8a0e-3799-4a31-be87-127b06871de2")
```

### Sponsored Search Events
Sponsored results can be identified by `is_retail_media = true` label
```kotlin
// Track when sponsored search results are loaded into view. 
ConstructorIo.trackSearchResultsLoaded(term = "tooth", resultCount =  789, items = arrayOf(TrackingItem("item-1", "variation-1", "campaign-1", "owner-1"))

// Track when a sponsored search result is clicked
ConstructorIo.trackSearchResultClick(itemName = "Fashionable Toothpicks", customerId = "1234567-AB", searchTerm = "tooth", slCampaignId = "campaign-1", slCampaignOwner = "owner-1")
```

### Browse Events

`resultId` is required on browse results loaded events when the browse response returns a `result_id`. Use the request builder and call `setResultId` with the `resultId` from the `BrowseResponse` that produced the results. The shorter `trackBrowseResultsLoaded` overloads do not accept it.

```kotlin
// Track when browse results are loaded into view (filterName, filterValue, resultCount)
ConstructorIo.trackBrowseResultsLoaded("group_id", "Snacks", 674)

// v2.25.2+ only
// Track when browse results are loaded into view (filterName, filterValue, itemIds, resultCount)
ConstructorIo.trackBrowseResultsLoaded("group_id", "Snacks", arrayOf("1234", "2345"), 674)

// Track when browse results are loaded into view using a request builder (filterName, filterValue, resultCount)
val browseResultsLoadedRequest = BrowseResultsLoadedData.build("group_id", "Snacks", 674) {
  setItems(listOf(TrackingItem("7654321-BA", "RED", null, null)))
  setSectionName("Products")
  setUrl("https://constructor.io/browse/group_id/Snacks")
  setResultId("179b8a0e-3799-4a31-be87-127b06871de2")
  setResultPage(3) // or setResultOffset(20) on infinite-scroll pages: set only one of the two
  setSortOrder("ascending")
  setSortBy("price")
  setSelectedFilters(mapOf("brand" to listOf("XYZ"), "color" to listOf("black")))
}
ConstructorIo.trackBrowseResultsLoaded(browseResultsLoadedRequest)

// Track when a browse result is clicked (filterName, filterValue, customerId, resultPositionOnPage, sectionName, resultId)
ConstructorIo.trackBrowseResultClick("group_id", "Snacks", "7654321-BA", "4", "Products", "179b8a0e-3799-4a31-be87-127b06871de2")

// v2.18.4+ only
// Track when a browse result is clicked (filterName, filterValue, customerId, variationId, resultPositionOnPage, sectionName, resultId)
ConstructorIo.trackBrowseResultClick("group_id", "Snacks", "7654321-BA", "RED", "4", "Products", "179b8a0e-3799-4a31-be87-127b06871de2")
```

### Sponsored Browse Events
Sponsored results can be identified by `is_retail_media = true` label
```kotlin
// Track when sponsored browse results are loaded into view
ConstructorIo.trackBrowseResultsLoaded(filterName = "group_id", filterValue = "Snacks", items = arrayOf(TrackingItem("item-1", "variation-1", "campaign-1", "owner-1")), resultCount = 674)

// Track when a sponsored browse result is clicked
ConstructorIo.trackBrowseResultClick(filterName = "group_id", filterValue = "Snacks",  customerId = "7654321-BA", "4", slCampaignId = "campaign-1", slCampaignOwner = "owner-1")
```

### Recommendation Events

```kotlin
// Track when a recommendation result is clicked (podId, strategyId, customerId, variationId, sectionName, resultId, numResultsPerPage, resultPage, resultCount, resultPositionOnPage)
ConstructorIo.trackRecommendationResultClick("Best_Sellers", "User Featured", "7654321-BA", null, "Products", "179b8a0e-3799-4a31-be87-127b06871de2", 4, 1, 4, 2)

// Track when recommendation results are loaded into view (podId, numResultsViewed, resultPage, resultCount, resultId, sectionName)
ConstructorIo.trackRecommendationResultsView("Best_Sellers", 4, 1, 4, "179b8a0e-3799-4a31-be87-127b06871de2", "Products")

// v2.34.0+ only
// Track when recommendation results are loaded into view (podId, itemIds, numResultsViewed, resultPage, resultCount, resultId, sectionName)
ConstructorIo.trackRecommendationResultsView("Best_Sellers", arrayOf("1234", "2345"), 4, 1, 4, "179b8a0e-3799-4a31-be87-127b06871de2", "Products")
```

### Quiz Events

```kotlin
// Track when a quiz result is clicked (quizId, quizVersionId, quizSessionId, customerId, variationId, itemName, sectionName, resultId, numResultsPerPage, resultPage, resultCount) 
ConstructorIo.trackQuizResultClick("coffee-quiz", "23AECMA-1EFKCI", "34NCUIEI-214CDN", "shirt-a", "shirt-a--reg", "White shirt", null, null, 10, 1, 10);

// Track when quiz results are loaded into view (quizId, quizVersionId, quizSessionId, sectionName, resultId, resultPage, resultCount)
ConstructorIo.trackQuizResultLoad("coffee-quiz", "23AECMA-1EFKCI", "34NCUIEI-214CDN", null, null, 1, 10)

// Track when a quiz result is converted on (quizId, quizVersionId, quizSessionId, displayName, type, isCustomType ,customerId, variationId, itemName, sectionName, revenue)
ConstructorIo.trackQuizConversion("coffee-quiz", "23AECMA-1EFKCI", "34NCUIEI-214CDN", null, null, null, "shirt-a", "shirt-a--reg", "White shirt", null, "129.99")
```

### Conversion Events

```kotlin
// Track when an item converts (a.k.a. is added to cart) regardless of the user journey that led to adding to cart (itemName, customerId, revenue, searchTerm, section, conversionType, isCustomType, displayName)
ConstructorIo.trackConversion("Fashionable Toothpicks", "1234567-AB", 12.99, "tooth", "Products", "add_to_cart")

// v2.18.4+ only
// Track when an item converts (a.k.a. is added to cart) regardless of the user journey that led to adding to cart (itemName, customerId, variationId, revenue, searchTerm, section, conversionType, isCustomType, displayName)
ConstructorIo.trackConversion("Fashionable Toothpicks", "1234567-AB", "RED", 12.99, "tooth", "Products", "add_to_cart")

// Track when items are purchased (customerIds, revenue, orderId)
ConstructorIo.trackPurchase(arrayOf("1234567-AB", "1234567-AB"), 25.98, "ORD-1312343")

// v2.18.4+ only
// Track when items are purchased (PurchaseItems(itemId, variationId?, quantity?), revenue, orderId)
ConstructorIo.trackPurchase(arrayOf(PurchaseItem("TIT-REP-1997", "RED", 2), PurchaseItem("QE2-REP-1969")), 25.98, "ORD-1312343")
```

### Miscellaneous Events

```kotlin
// Track when a product detail page is loaded a.k.a after a user clicks on an item. (itemName, customerId, variationId?, sectionName?, url?)
ConstructorIo.trackItemDetailLoaded("Pencil", "123", "234")

// Track when a product is clicked. Should be used when a clicked product is not part of search/browse/recommendation experiences. (itemName, customerId, variationId?, sectionName?)
ConstructorIo.trackGenericResultClick("Pencil", "123", "234")
```

### Media Impression Events

```kotlin
// Track when a media placement is viewed
ConstructorIo.trackMediaImpressionView(
    bannerAdId = "abc123",
    placementId = "home"
)

// Track when a media placement is clicked
ConstructorIo.trackMediaImpressionClick(
    bannerAdId = "abc123",
    placementId = "home"
)
```

### Results Impression View Events

```kotlin
// Track sponsored results impression view
val items = listOf(
    ResultsImpressionItem(
        itemId = "product-789",
        itemName = "Premium Sneakers",
        variationId = "product-789-white",
        slCampaignId = "campaign-1",
        slCampaignOwner = "owner-a"
    )
)
ConstructorIo.trackResultsImpressionView(
    items = items,
    searchTerm = "sneakers"
)
```

### Product Insights Agent Events

```kotlin
// Track when the user focuses on the Product Insights Agent (itemId)
ConstructorIo.trackProductInsightsAgentFocus(
    ProductInsightsAgentFocusTrackingData.build("1234567-AB") {
        itemName = "Waterproof Jacket"
    }
)

// Track when the Product Insights Agent scrolls out of view (itemId)
ConstructorIo.trackProductInsightsAgentOutOfView(
    ProductInsightsAgentOutOfViewTrackingData.build("1234567-AB")
)

// Track when the Product Insights Agent comes into view (itemId, questions)
ConstructorIo.trackProductInsightsAgentView(
    ProductInsightsAgentViewTrackingData.build(
        "1234567-AB",
        listOf(ProductInsightsAgentQuestion("Is it waterproof?", "Durability"))
    )
)

// Track the spans of time the Product Insights Agent was in view (itemId, questions, viewTimespans)
// Timespan start and end are epoch milliseconds, i.e. System.currentTimeMillis(), and are sent as ISO-8601 UTC timestamps
ConstructorIo.trackProductInsightsAgentViews(
    ProductInsightsAgentViewsTrackingData.build(
        "1234567-AB",
        listOf(ProductInsightsAgentQuestion("Is it waterproof?")),
        listOf(ProductInsightsAgentViewTimespan(viewStartedAtMillis, System.currentTimeMillis()))
    )
)

// Track when the user clicks a suggested question (itemId, question)
ConstructorIo.trackProductInsightsAgentQuestionClick(
    ProductInsightsAgentQuestionClickTrackingData.build("1234567-AB", "Is it waterproof?") {
        questionTopic = "Durability"
    }
)

// Track when the user submits a question (itemId, question)
ConstructorIo.trackProductInsightsAgentQuestionSubmit(
    ProductInsightsAgentQuestionSubmitTrackingData.build("1234567-AB", "Is it waterproof?") {
        threadId = "thread-123"
    }
)

// Track when an answer is shown to the user (itemId, question, answerText)
// Only the first 100 items and follow-up questions are sent, and answerText over 2000 Unicode code points is truncated to fit
ConstructorIo.trackProductInsightsAgentAnswerView(
    ProductInsightsAgentAnswerViewTrackingData.build("1234567-AB", "Is it waterproof?", "Yes, it is fully waterproof.") {
        qnaResultId = "qna-result-123"
        items = listOf(TrackingItem("7654321-BA", null, null, null))
        followUpQuestions = listOf("Is it breathable?")
    }
)

// Track when the user gives feedback on an answer (itemId, feedbackLabel)
ConstructorIo.trackProductInsightsAgentAnswerFeedback(
    ProductInsightsAgentAnswerFeedbackTrackingData.build("1234567-AB", ProductInsightsAgentFeedbackLabel.THUMBS_UP) {
        qnaResultId = "qna-result-123"
    }
)

// Track when the user clicks an item recommended in an answer (itemId of the clicked item, question, seedItemId of the item the agent is displayed for)
ConstructorIo.trackProductInsightsAgentResultClick(
    ProductInsightsAgentResultClickTrackingData.build("7654321-BA", "Is it waterproof?", "1234567-AB") {
        position = 0
        qnaResultId = "qna-result-123"
    }
)

// All Product Insights Agent requests also accept sectionName, threadId, itemName, variationId and analyticsTags
// Request level analytics tags are merged with the default analytics tags passed on initialization
```

### Agent Search Assistant (ASA) Events

Every ASA event accepts an optional `threadId` to group the events of one agent conversation.

```kotlin
// Track when a user taps a CTA that opens or starts the agent (mode, agentDomain?, positionOnPage?, pageType?, instanceId?, sectionName?)
ConstructorIo.trackAgentButtonClick(
    mode = AgentMode.CHAT,
    agentDomain = "assistant",
    positionOnPage = "search_bar",
    pageType = AgentPageType.PDP,
    instanceId = 1
)

// Track when a user submits an intent to the agent (intent, sectionName?, analyticsTags?, threadId?, source?)
// source is where the intent came from: AgentSubmitSource.INPUT (typed), SUGGESTION (suggestion chip) or FOLLOW_UP (follow-up chip)
ConstructorIo.trackAgentSubmit("find me a red shirt")
ConstructorIo.trackAgentSubmit(
    intent = "show me cheaper ones",
    threadId = "thread-123",
    source = AgentSubmitSource.FOLLOW_UP
)

// Track when agent results start loading (intent, sectionName?, intentResultId?)
ConstructorIo.trackAgentResultLoadStarted("find me a red shirt", intentResultId = "intent-123")

// Track when agent results finish loading (intent, searchResultCount, sectionName?, intentResultId?)
ConstructorIo.trackAgentResultLoadFinished("find me a red shirt", 25, intentResultId = "intent-123")

// Track when an agent search result is clicked (intent, searchResultId, itemId?, itemName?, variationId?, sectionName?, intentResultId?)
ConstructorIo.trackAgentResultClick(
    intent = "find me a red shirt",
    searchResultId = "result-123",
    itemId = "item-456",
    itemName = "Red Shirt",
    variationId = "var-789",
    intentResultId = "intent-123"
)

// Track when agent search results are viewed (intent, searchResultId, numResultsViewed, items?, sectionName?, intentResultId?)
val items = listOf(
    ResultsImpressionItem("item-1", "Item One"),
    ResultsImpressionItem("item-2", "Item Two", variationId = "var-2")
)
ConstructorIo.trackAgentResultView(
    intent = "find me a red shirt",
    searchResultId = "result-123",
    numResultsViewed = 5,
    items = items,
    intentResultId = "intent-123"
)

// Track when a user submits a search from within the agent (intent, searchTerm, searchResultId, sectionName?, intentResultId?)
ConstructorIo.trackAgentSearchSubmit(
    intent = "find me a red shirt",
    searchTerm = "red shirt",
    searchResultId = "result-123",
    intentResultId = "intent-123"
)
```
