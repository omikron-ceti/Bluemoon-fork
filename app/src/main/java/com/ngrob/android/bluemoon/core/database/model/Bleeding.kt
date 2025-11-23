package com.ngrob.android.bluemoon.core.database.model

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ngrob.android.bluemoon.R
import com.ngrob.android.bluemoon.core.util.TranslatableEnum


enum class BleedingStrength(private val stringResId: Int) : TranslatableEnum {
    SPOTTING(R.string.spotting),
    LIGHT(R.string.light),
    MEDIUM(R.string.medium),
    HEAVY(R.string.heavy);

    override fun getString(context: Context): String {
        return context.getString(stringResId)
    }

}
@Entity(indices = [Index(value = ["date"], unique = true)])
data class Bleeding(
    @PrimaryKey(autoGenerate = true) val id: Int?,
    @ColumnInfo(name = "strength") var strength: BleedingStrength?,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "logged_at") var loggedAt: String,
    )