package com.ngrob.android.bluemoon.core.model

import com.google.gson.annotations.SerializedName

/**
 * This class and its nested classes represents the structure of data exported from the Clue application in JSON format to facilitate easy deserialization using libraries like Gson.
 */
data class ClueData(
    var entries: List<ClueDataEntry>
) : ExternalAppData

data class ClueDataEntry(
    @SerializedName("type")
    var type: String? = null,
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("date")
    var date: String? = null,
    var valueList: List<ClueValue>? = null,
    var value: ClueValue? = null
)

data class ClueValue(
    @SerializedName("option")
    var option: String? = null
)
