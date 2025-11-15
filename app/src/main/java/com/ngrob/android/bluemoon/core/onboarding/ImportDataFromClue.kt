package com.ngrob.android.bluemoon.core.onboarding

import android.content.Context
import android.net.Uri
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.ngrob.android.bluemoon.core.database.model.Bleeding
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import com.ngrob.android.bluemoon.core.model.ClueData
import com.ngrob.android.bluemoon.core.model.ClueDataEntry
import com.ngrob.android.bluemoon.core.model.ClueDataEntryDeserializer
import com.ngrob.android.bluemoon.core.model.ExternalAppData
import com.ngrob.android.bluemoon.core.util.AppLogger
import com.ngrob.android.bluemoon.core.util.BluemoonAppLogger
import java.io.InputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class ImportDataFromClue(private val logger: AppLogger = BluemoonAppLogger()) : ImportData {

    override fun importData(uri: Uri, context: Context): List<Bleeding> {
		logger.w("ImportDataFromClue", "Importing data from Clue")
		val inputStream = context.contentResolver.openInputStream(uri)
			?: throw RuntimeException("Could not open file: $uri")
        val clueData = readFile(inputStream)
        return extractBleedings(clueData)
    }


    override fun readFile(inputStream: InputStream): ClueData {
        val gson = GsonBuilder()
            .registerTypeAdapter(ClueDataEntry::class.java, ClueDataEntryDeserializer())
            .create()
        val clueDataEntryListType = object : TypeToken<List<ClueDataEntry>>() {}.type

        val jsonString = inputStream.bufferedReader().use { it.readText() }

		val clueDataEntries: List<ClueDataEntry> = gson.fromJson(jsonString, clueDataEntryListType)
		if (clueDataEntries.isNotEmpty()) {
			logger.d("Gson object", "Gson read ${clueDataEntries.size} cycles from the JSON file")
			return ClueData(clueDataEntries)
		}
		else {
			throw RuntimeException("Failed to read file content or file is empty.")
		}
    }


    override fun extractBleedings(externalAppData: ExternalAppData): List<Bleeding> {
        // Input validation
        if (externalAppData !is ClueData) {
            throw IllegalArgumentException("Unsupported AppData type: ${externalAppData::class.simpleName}")
        }

        val allBleedings = mutableListOf<Bleeding>()
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        externalAppData.entries
			.filter { it.type == "period" || it.type == "spotting" }
			.forEach { entry ->
				val bleedingDateString = LocalDate.parse(entry.date, dateFormatter).format(DateTimeFormatter.ISO_LOCAL_DATE)
				val loggedAtString = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
				val intensity = if (entry.type == "period") stringToBleedingStrength(entry.value?.option) else BleedingStrength.SPOTTING
                val bleedingEntity = Bleeding(
                    id = null,
                    strength = intensity,
                    date = bleedingDateString,
                    loggedAt = loggedAtString
                )
                allBleedings.add(bleedingEntity)
        	}

        return allBleedings
    }

    private fun stringToBleedingStrength(value: String?): BleedingStrength? {
        return when (value) {
            "light" -> BleedingStrength.LIGHT
            "medium" -> BleedingStrength.MEDIUM
            "heavy" -> BleedingStrength.HEAVY
            else -> {return null}
        }
    }
}
