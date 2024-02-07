package com.ngrob.android.bluemoon.core.model

import java.time.LocalDate

data class PillRecipe(
    val numberOfPills: Int,
    val firstIntake: LocalDate,
)