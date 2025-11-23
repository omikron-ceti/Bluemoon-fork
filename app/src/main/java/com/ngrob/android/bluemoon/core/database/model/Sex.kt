package com.ngrob.android.bluemoon.core.database.model

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.ngrob.android.bluemoon.R
import com.ngrob.android.bluemoon.core.util.TranslatableEnum

enum class ContraceptiveEnum(private val stringResId: Int) : TranslatableEnum {
    PILL(R.string.pill),
    CONDOM(R.string.condom),
    IUD(R.string.iud),
    PATCH(R.string.patch),
    RING(R.string.ring),
    IMPLANT(R.string.implant),
    DIAPHRAGM(R.string.diaphragm),
    OTHER(R.string.other);

    override fun getString(context: Context): String {
        return context.getString(stringResId)
    }

}

enum class SexType(private val stringResId: Int) : TranslatableEnum {
    SOLO(R.string.solo),
    PARTNER(R.string.partner),
    GROUP(R.string.group);

    override fun getString(context: Context): String {
        return context.getString(stringResId)
    }
}

@Entity
data class Sex(
    @PrimaryKey(autoGenerate = true) val id: Int?,
    @ColumnInfo val type: SexType,
    @ColumnInfo(defaultValue = "2023-09-04") val date: String,
    @ColumnInfo("logged_at") val loggedAt: String
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Sex::class,
            parentColumns = ["id"],
            childColumns = ["usedOnSexId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ContraceptiveUse(
    @PrimaryKey(autoGenerate = true) val id: Int?,
    @ColumnInfo val contraceptive: ContraceptiveEnum,
    @ColumnInfo val usedOnSexId: Int,

    )

data class SexWithContraceptives(
    @Embedded val sex: Sex,
    @Relation(
        parentColumn = "id",
        entityColumn = "usedOnSexId"
    )
    val contraceptives: List<ContraceptiveUse>
)
