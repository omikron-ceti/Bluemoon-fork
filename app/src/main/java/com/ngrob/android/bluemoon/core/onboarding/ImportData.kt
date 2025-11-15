package com.ngrob.android.bluemoon.core.onboarding

import android.content.Context
import android.net.Uri
import com.ngrob.android.bluemoon.core.database.model.Bleeding
import com.ngrob.android.bluemoon.core.model.ExternalAppData
import java.io.InputStream


interface ImportData {
    /**
     * Convert data from the user's previous period tracking app into a form that Bluemoon can work with.
     *
     * @param uri The URI of the data file.
     * @param context
     */
    fun importData(uri: Uri, context: Context): List<Bleeding>

    /**
     * Read app data from the data file.
     *
     * @param uri The URI of the data file.
     * @param context
     * @return An ExternalAppData object containing the cycle data.
     */
    fun readFile(inputStream: InputStream): ExternalAppData

    /**
     * Convert an ExternalAppData object to a List of Bleedings.
     *
     * @param externalAppData The ExternalAppData object containing the cycle data.
     * @return A list of Bleedings that represent the cycles.
     */
    fun extractBleedings(externalAppData: ExternalAppData): List<Bleeding>
}