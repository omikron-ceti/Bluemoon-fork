package com.ngrob.android.bluemoon.core.onboarding

import com.google.gson.JsonSyntaxException
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import com.ngrob.android.bluemoon.core.model.ClueData
import com.ngrob.android.bluemoon.core.model.ClueDataEntry
import com.ngrob.android.bluemoon.core.model.ClueValue
import com.ngrob.android.bluemoon.core.model.FloData
import com.ngrob.android.bluemoon.core.util.AppLogger
import org.junit.Assert
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

/**
 * When running these tests a warning appears in the terminal:
 * Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
 * WARNING: A Java agent has been loaded dynamically (/Users/felixmerz/.gradle/caches/modules-2/files-2.1/net.bytebuddy/byte-buddy-agent/1.17.5/58f9507f5f28d1d3e7adfb4ec2fe37c29d332c9b/byte-buddy-agent-1.17.5.jar)
 *
 * Ignore this warning. Trying to fix it is a waste of time. It is a bug and cannot be fixed.
 * Neither is there a solution on the internet, nor can AI help.
 * Current version: mockito-core:5.18.0, mockito-android:5.18.0
 */


@RunWith(MockitoJUnitRunner::class)
class ImportDataFromClueTest {
    /** System under test */
    private lateinit var sut: ImportDataFromClue

    @Mock
    private lateinit var mockLogger: AppLogger

    @Before
    fun setUp() {
        sut = ImportDataFromClue(mockLogger)
    }

    @After
    fun tearDown() {
    }

    @Test(expected = JsonSyntaxException::class)
    fun readFile_withJsonObject_throwsJsonSyntaxException() {
        // Given
		val jsonFileContent = "{}".trimIndent()
		val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
		sut.readFile(inputStream)

        // Then (see test annotation)
    }

    @Test(expected = RuntimeException::class)
    fun readFile_withEmptyJsonArray_throwsRuntimeException() {
		// Given
		val jsonFileContent = "[]".trimIndent()
		val inputStream = jsonFileContent.toByteArray().inputStream()

		// When
		sut.readFile(inputStream)

		// Then (see test annotation)
    }

    @Test
    fun readFile_withValidInputTypePeriod_returnsExpectedClueData() {
        // Given
		val jsonFileContent = """
			[
				{
					"type": "period",
					"id": "jci63t1i-dd1b-4952-b330-a7b6adc3228a",
					"date": "2025-06-01",
					"value": {
					  "option": "light"
					}
				},
				{
					"type": "period",
					"id": "iwdql5aj-1b28-44cb-bf95-f26c91c9fe23",
					"date": "2025-06-02",
					"value": {
					  "option": "medium"
					}
				},
				{
					"type": "period",
					"id": "damk2ekt-4c61-493e-af46-ac66dd2fdb45",
					"date": "2025-06-03",
					"value": {
					  "option": "heavy"
					}
				},
				{
					"type": "period",
					"id": "hyjzcizt-354c-4abd-ae8d-66c6533a376b",
					"date": "2025-06-04",
					"value": {
					  "option": ""
					}
				},
				{
					"type": "period",
					"id": "4n3kctf6-3314-4e82-9dac-936a2fe48085",
					"date": "2025-06-05",
					"value": {
					  "option": "invalid"
					}
				}
			]
			""".trimIndent()
		val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
		val actual = sut.readFile(inputStream)

        // Then
		Assert.assertEquals(5, actual.entries.size)
    }

    @Test
    fun readFile_withValidInputTypeSpotting_returnsExpectedClueData() {
        // Given
		val jsonFileContent = """
			[
				{
					"type": "spotting",
					"id": "przifcmq-fcca-4371-ae7a-e63e48c8a528",
					"date": "2025-07-01",
					"value": [
						{
							"option": "red"
						}
					]
				}
			]
			""".trimIndent()
		val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
		val actual = sut.readFile(inputStream)

        // Then
		Assert.assertEquals(1, actual.entries.size)
		Assert.assertEquals("spotting", actual.entries[0].type)
    }

    @Test(expected = IllegalArgumentException::class)
    fun extractBleedings_withFloData_throwsException() {
        // Given
        val floData = FloData()

        // When
        sut.extractBleedings(floData)

        // Then (see test annotation)
    }

    @Test
    fun extractBleedings_withWithEmptyEntriesList_returnsEmptyList() {
        // Given
        val entries = ArrayList<ClueDataEntry>()
        val clueData = ClueData(entries)

        // When
        val actual = sut.extractBleedings(clueData)

        // Then
        Assert.assertTrue(actual.isEmpty())
    }

    @Test
    fun extractBleedings_withValidPeriodData_returnsExpectedBleedings() {
        // Given
		val clueDataEntry1 = ClueDataEntry(
			"period",
			"n92rifz8-568f-41c4-9e9a-6269970d3940",
			"2025-06-01",
			null,
			ClueValue("light")
		)
		val clueDataEntry2 = ClueDataEntry(
			"period",
			"hyjzcizt-354c-4abd-ae8d-66c6533a376b",
			"2025-06-02",
			null,
			ClueValue("medium")
		)
		val clueDataEntry3 = ClueDataEntry(
			"period",
			"damk2ekt-4c61-493e-af46-ac66dd2fdb45",
			"2025-06-03",
			null,
			ClueValue("heavy")
		)
		val clueDataEntry4 = ClueDataEntry(
			"period",
			"jci63t1i-dd1b-4952-b330-a7b6adc3228a",
			"2025-06-04",
			null,
			null
		)
		val clueDataEntry5 = ClueDataEntry(
			"period",
			"iwdql5aj-1b28-44cb-bf95-f26c91c9fe23",
			"2025-06-05",
			null,
			ClueValue("invalid_value")
		)
		val entries = listOf(
			clueDataEntry1,
			clueDataEntry2,
			clueDataEntry3,
			clueDataEntry4,
			clueDataEntry5
		)
		val clueData = ClueData(entries)

        // When
		val actual = sut.extractBleedings(clueData)

        // Then
		Assert.assertEquals(5, actual.size)
        // Test the private method `stringToBleedingStrength`
		Assert.assertEquals(BleedingStrength.LIGHT, actual[0].strength)
		Assert.assertEquals(BleedingStrength.MEDIUM, actual[1].strength)
		Assert.assertEquals(BleedingStrength.HEAVY, actual[2].strength)
		Assert.assertEquals(null, actual[3].strength)
		Assert.assertEquals(null, actual[4].strength)
    }

    @Test
    fun extractBleedings_withValidSpottingData_returnsExpectedBleedings() {
        // Given
		val clueDataEntry = ClueDataEntry(
			"spotting",
			"przifcmq-fcca-4371-ae7a-e63e48c8a528",
			"2025-07-01",
			listOf(ClueValue("red")),
			null
		)
		val entries = listOf(clueDataEntry)
		val clueData = ClueData(entries)

        // When
		val actual = sut.extractBleedings(clueData)

        // Then
		Assert.assertEquals(1, actual.size)
		Assert.assertEquals(BleedingStrength.SPOTTING, actual[0].strength)
    }
}
