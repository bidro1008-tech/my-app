package com.badro.hayatiai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "routine")
data class Routine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val interests: String,
    val dailyRoutine: String,
    val weeklyRoutine: String,
    val monthlyRoutine: String
)
