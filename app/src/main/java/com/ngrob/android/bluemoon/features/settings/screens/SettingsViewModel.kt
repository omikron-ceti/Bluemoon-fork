package com.ngrob.android.bluemoon.features.settings.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngrob.android.bluemoon.core.data.repository.BleedingRepository
import com.ngrob.android.bluemoon.core.data.repository.SexRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
@RequiresApi(Build.VERSION_CODES.O)
class SettingsViewModel @Inject constructor(
    private val bleedingRepository: BleedingRepository,
    private val sexRepository: SexRepository,
) : ViewModel() {


    fun deleteAllData(){
        viewModelScope.launch {
            withContext(Dispatchers.IO){
                bleedingRepository.deleteAllBleeding()
                sexRepository.deleteAllSex()
            }
        }
    }
}