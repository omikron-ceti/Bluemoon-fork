package com.ngrob.android.bluemoon.features.settings.screens

import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngrob.android.bluemoon.MainActivity
import com.ngrob.android.bluemoon.core.data.repository.BleedingRepository
import com.ngrob.android.bluemoon.core.data.repository.SexRepository
import com.ngrob.android.bluemoon.core.database.BluemoonDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import de.raphaelebner.roomdatabasebackup.core.RoomBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val blumoonDatabase: BluemoonDatabase,
    private val bleedingRepository: BleedingRepository,
    private val sexRepository: SexRepository,
) : ViewModel() {


    fun deleteAllData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                bleedingRepository.deleteAllBleeding()
                sexRepository.deleteAllSex()
            }
        }
    }

    fun backupData(roomBackup: RoomBackup) {
        roomBackup.backupLocation(RoomBackup.BACKUP_FILE_LOCATION_CUSTOM_DIALOG)
            .database(blumoonDatabase).customBackupFileName(
            "bluemoon-backup-${
                LocalDateTime.now().format(
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME
                )
            }"
        )
            .apply {
                onCompleteListener { _, message, _ ->
                    Toast.makeText(
                        context,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }.backup()
    }

    fun restoreData(roomBackup: RoomBackup) {
        roomBackup.backupLocation(RoomBackup.BACKUP_FILE_LOCATION_CUSTOM_DIALOG)
            .database(blumoonDatabase)
            .apply {
                onCompleteListener { success, message, _ ->
                    Toast.makeText(
                        context,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                    if (success) restartApp(Intent(context, MainActivity::class.java))
                }
            }.restore()
    }
}