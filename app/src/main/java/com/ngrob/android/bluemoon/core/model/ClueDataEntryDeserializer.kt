package com.ngrob.android.bluemoon.core.model

import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

class ClueDataEntryDeserializer : JsonDeserializer<ClueDataEntry> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): ClueDataEntry {
        val jsonObject = json?.asJsonObject ?: throw JsonParseException("Null JsonElement received")

        val type = jsonObject.get("type")?.asString
        val id = jsonObject.get("id")?.asString
        val date = jsonObject.get("date")?.asString

        val valueElement = jsonObject.get("value")

        var valueList: List<ClueValue>? = null
        var value: ClueValue? = null

        if (valueElement != null && !valueElement.isJsonNull) {
            if (valueElement.isJsonArray) {
                // Define the type for List<ClueValue>
                val listClueValueType = object : TypeToken<List<ClueValue>>() {}.type
                valueList = context?.deserialize(valueElement, listClueValueType)
            } else if (valueElement.isJsonObject) {
                value = context?.deserialize(valueElement, ClueValue::class.java)
            }
        }

        return ClueDataEntry(
            type = type,
            id = id,
            date = date,
            valueList = valueList,
            value = value
        )
    }
}