package com.ngrob.android.bluemoon.core.util

import android.content.Context

interface TranslatableEnum {
    fun getString(context: Context): String
}