package com.ngrob.android.bluemoon.core.data.di

import com.ngrob.android.bluemoon.core.data.repository.BleedingRepository
import com.ngrob.android.bluemoon.core.data.repository.OfflineBleedingRepository
import com.ngrob.android.bluemoon.core.data.repository.OfflineSexRepository
import com.ngrob.android.bluemoon.core.data.repository.SexRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    fun bindsBleedingRepository(
        bleedingRepository: OfflineBleedingRepository,
    ): BleedingRepository

    @Binds
    fun bindsSexRepository(
        sexRepository: OfflineSexRepository
    ): SexRepository
}