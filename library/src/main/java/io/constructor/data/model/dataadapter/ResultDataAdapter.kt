package io.constructor.data.model.dataadapter

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import io.constructor.data.model.common.ResultGroup
import io.constructor.data.model.common.ResultData
import io.constructor.data.model.common.ResultFacet

/**
 * @suppress
 */
class ResultDataAdapter {

    companion object {
        val NAMES = JsonReader.Options.of("id", "description", "image_url", "url", "facets", "groups")
    }

    @FromJson fun fromJson(jsonReader: JsonReader, facetDelegate: JsonAdapter<List<ResultFacet>>, resultGroupDelegate: JsonAdapter<List<ResultGroup>>): ResultData {
        jsonReader.beginObject()
        var metadata: HashMap<String, Any?> = hashMapOf()
        var id: String? = ""
        var description: String? = null
        var imageUrl: String? = null
        var url: String? = null
        var facets: List<ResultFacet>? = null
        var groups: List<ResultGroup>? = null
        while (jsonReader.hasNext()) {
            when (jsonReader.selectName(NAMES)) {
                0 -> {
                    id = nextNullableString(jsonReader)
                }
                1 -> {
                    description = nextNullableString(jsonReader)
                }
                2 -> {
                    imageUrl = nextNullableString(jsonReader)
                }
                3 -> {
                    url = nextNullableString(jsonReader)
                }
                4 -> {
                    facets = facetDelegate.fromJsonValue(jsonReader.readJsonValue())
                }
                5 -> {
                    groups = resultGroupDelegate.fromJsonValue(jsonReader.readJsonValue())
                }
                else -> {
                    metadata[jsonReader.nextName()] = jsonReader.readJsonValue()
                }
            }
        }
        jsonReader.endObject()
        return ResultData(description, id, url, imageUrl, groups, facets, metadata)

    }

    private fun nextNullableString(jsonReader: JsonReader): String? =
        if (jsonReader.peek() == JsonReader.Token.NULL) jsonReader.nextNull() else jsonReader.nextString()

}