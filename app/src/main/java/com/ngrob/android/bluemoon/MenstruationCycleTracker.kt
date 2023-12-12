package com.ngrob.android.bluemoon

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class MenstruationCycle(val startDate: LocalDate, val endDate: LocalDate)


@RequiresApi(Build.VERSION_CODES.O)
class MenstruationCycleTracker (){

    private val cycles = mutableListOf<MenstruationCycle>()

    constructor(bleedingDates: List<LocalDate>) : this() {
        bleedingDates.sorted().forEach { date ->
            if (cycles.isEmpty() || date > cycles.last().endDate.plusDays(4)) {
                // Start a new cycle
                cycles.add(MenstruationCycle(startDate = date, endDate = date))
            } else {
                // Extend the current cycle
                cycles[cycles.size - 1] = cycles.last().copy(endDate = date)
            }
        }
    }

    fun getCycles(): List<MenstruationCycle> {
        return cycles.toList()
    }

    fun getRecentCycle(): MenstruationCycle? {
        return if (cycles.isEmpty()) null else cycles.last()
    }

    fun getCycleDayOfBleedingDate(bleeding: LocalDate): Long{
        val cycleOfBleeding = this.findCycleOfBleeding(bleeding)
        if (cycleOfBleeding == null){
            println(this.cycles)
            return 0L
        }

        return ChronoUnit.DAYS.between(cycleOfBleeding.startDate, bleeding) + 1
    }

    private fun findCycleOfBleeding(date: LocalDate): MenstruationCycle?{
        return this.cycles.find {
            val periodFromStart = Period.between(it.startDate.minusDays(1), date)
            val periodToEnd = Period.between(date, it.endDate.plusDays(1))
            !periodFromStart.isNegative && !periodToEnd.isNegative && !periodFromStart.isZero && !periodToEnd.isZero

        }
    }

    fun getPeriodLengthMean(): Int{
        val defaultMean = 5
        if (cycles.size < 3){
            return defaultMean
        }
        var lengthSum = 0.0
        for (cycle in cycles){
            lengthSum += Period.between(cycle.startDate, cycle.endDate).days
        }
        return (lengthSum / cycles.size).roundToInt()
    }
}

