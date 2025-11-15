package com.ngrob.android.bluemoon.core.onboarding

import com.google.gson.JsonSyntaxException
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import com.ngrob.android.bluemoon.core.model.ClueData
import com.ngrob.android.bluemoon.core.model.ClueDataEntry
import com.ngrob.android.bluemoon.core.model.CycleData
import com.ngrob.android.bluemoon.core.model.FloData
import com.ngrob.android.bluemoon.core.model.OperationalData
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
class ImportDataFromFloTest {
    /** System under test */
    private lateinit var sut: ImportDataFromFlo

    @Mock
    private lateinit var mockLogger: AppLogger

    @Before
    fun setUp() {
        sut = ImportDataFromFlo(mockLogger)
    }

    @After
    fun tearDown() {
    }

    @Test(expected = JsonSyntaxException::class)
    fun readFile_withArray_throwsJsonSyntaxException() {
        // Given
        val jsonFileContent = "[]".trimIndent()
        val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
        sut.readFile(inputStream)

        // Then (see test annotation)
    }

    @Test(expected = RuntimeException::class)
    fun readFile_withFlowDataNull_throwsRuntimeException() {
        // Given
        val jsonFileContent = "{}".trimIndent()
        val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
        sut.readFile(inputStream)

        // Then (see test annotation)
    }

    @Test
    fun readFile_withValidInput_returnsExpectedFloData() {
        // Given
        val jsonFileContent = """
        {
            "operationalData": {
                "cycles": [{
                    "source": null,
                    "period_intensity": "{\"0\": 1, \"1\": 2, \"2\": 3, \"4\": 4}",
                    "pregnancy_end_reason": 0,
                    "pregnant": false,
                    "source_client_version": "10.1.0",
                    "pregnant_start_date": null,
                    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                    "period_start_date": "2025-06-01 00:00:00.0",
                    "source_id": null,
                    "period_end_date": "2025-06-05 00:00:00.0",
                    "pregnant_end_date": null,
                    "user_id": "user-1234-5678-9101",
                    "source_client": 1,
                    "created_at": "2025-06-01 10:00:00.0",
                    "additional_fields": "{}",
                    "pregnant_due_date": null,
                    "updated_at": "2025-06-23 12:00:00.0"
                }]
            }
        }""".trimIndent()
        val inputStream = jsonFileContent.toByteArray().inputStream()

        // When
        val actual = sut.readFile(inputStream)

        // Then
        Assert.assertEquals(1, actual.operationalData?.cycles?.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun extractBleedings_withClueData_throwsException() {
        // Given
        val clueDataEntry = ClueDataEntry(
            null,
            null,
            null,
            null,
            null
        )
        val entries = ArrayList<ClueDataEntry>(1)
        entries.add(clueDataEntry)
        val clueData = ClueData(entries)

        // When
        sut.extractBleedings(clueData)

        // Then (see test annotation)
    }

    @Test
    fun extractBleedings_withFloDataWithNullOperationalData_returnsEmptyList() {
        val floData = FloData()

        val actual = sut.extractBleedings(floData)

        Assert.assertTrue(actual.isEmpty())
    }

    @Test
    fun extractBleedings_withValidFloData_returnsExpectedBleedings() {
        // Given
        val cycleData = CycleData(
            "2025-06-01 00:00:00.0",
            "2025-06-05 00:00:00.0",
            "2025-06-01 10:00:00.0",
            "{\"0\": 1, \"1\": 2, \"2\": 3, \"4\": 4}"
        )
        val cycleDataList = ArrayList<CycleData>(1)
        cycleDataList.add(cycleData)
        val operationalData = OperationalData(cycleDataList)
        val floData = FloData(operationalData)

        // When
        val actual = sut.extractBleedings(floData)

        // Then
        Assert.assertEquals(5, actual.size)
        // Test the private methods `deserializePeriodIntensities` and `intToBleedingStrength`
        Assert.assertEquals(BleedingStrength.LIGHT, actual[0].strength)
        Assert.assertEquals(BleedingStrength.MEDIUM, actual[1].strength)
        Assert.assertEquals(BleedingStrength.HEAVY, actual[2].strength)
        Assert.assertEquals(null, actual[3].strength)
        Assert.assertEquals(null, actual[4].strength)
    }
}
