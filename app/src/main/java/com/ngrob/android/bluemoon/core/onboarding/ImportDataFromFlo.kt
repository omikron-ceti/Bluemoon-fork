package com.ngrob.android.bluemoon.core.onboarding

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.ngrob.android.bluemoon.core.database.model.Bleeding
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import com.ngrob.android.bluemoon.core.model.ExternalAppData
import com.ngrob.android.bluemoon.core.model.FloData
import com.ngrob.android.bluemoon.core.util.AppLogger
import com.ngrob.android.bluemoon.core.util.BluemoonAppLogger
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


class ImportDataFromFlo(private val logger: AppLogger = BluemoonAppLogger()) : ImportData {

    override fun importData(uri: Uri, context: Context): List<Bleeding> {
        logger.w("ImportDataFromFlo", "Importing data from Flo")
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw RuntimeException("Could not open file: $uri")
        val floData = readFile(inputStream)
        return extractBleedings(floData)
    }


    override fun readFile(inputStream: InputStream): FloData {
        val gson = Gson()

        val jsonString = inputStream.bufferedReader().use { it.readText() }

        val floData: FloData? = try {
            gson.fromJson(jsonString, FloData::class.java)
        } catch (_: JsonSyntaxException) {
            throw JsonSyntaxException("JSON starts with an array or a literal, instead of an object.")
        }
        if (floData?.operationalData != null) {
            logger.d("Gson object", "Gson read ${floData.operationalData?.cycles?.size} cycles from the JSON file")
            return floData
        }
        else {
            throw RuntimeException("Failed to read file content or file is empty.")
        }
    }


    override fun extractBleedings(externalAppData: ExternalAppData): List<Bleeding> {
        // Input validation
        if (externalAppData !is FloData) {
            throw IllegalArgumentException("Unsupported AppData type: ${externalAppData::class.simpleName}")
        }

        val allBleedings = mutableListOf<Bleeding>()
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        if (externalAppData.operationalData == null) {
            return emptyList()
        }

        externalAppData.operationalData?.cycles?.forEach { cycle ->
            val startDate = LocalDate.parse(cycle.periodStartDate.substringBefore("."), dateFormatter)
            val endDate = LocalDate.parse(cycle.periodEndDate.substringBefore("."), dateFormatter)
            val loggedAtString = LocalDateTime.parse(cycle.createdAt.substringBefore("."), dateFormatter).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            val intensities: Map<Long, BleedingStrength?> = deserializePeriodIntensities(cycle.periodIntensities)

            // between() includes the start date, but not the end date
            val periodLength = if (startDate.equals(endDate)) 1 else ChronoUnit.DAYS.between(startDate, endDate) + 1
            for (dateIdx in 0 until periodLength) {
                val bleedingEntity = Bleeding(
                    id = null,
                    strength = intensities[dateIdx],
                    date = startDate.plusDays(dateIdx).format(DateTimeFormatter.ISO_LOCAL_DATE),
                    loggedAt = loggedAtString
                )
                allBleedings.add(bleedingEntity)
            }
        }

        return allBleedings
    }

    private fun deserializePeriodIntensities(periodIntensities: String): Map<Long, BleedingStrength?> {
        val intensitiesMapStringInt: Map<String, Int> = Json.decodeFromString(periodIntensities)
        val intensitiesMap: Map<Long, BleedingStrength?> = intensitiesMapStringInt.mapKeys { it.key.toLong() }
            .mapValues { (_, value) -> intToBleedingStrength(value) }

        return intensitiesMap
    }

    private fun intToBleedingStrength(value: Int): BleedingStrength? {
        return when (value) {
            1 -> BleedingStrength.LIGHT
            2 -> BleedingStrength.MEDIUM
            3 -> BleedingStrength.HEAVY
            else -> null
        }
    }
}
