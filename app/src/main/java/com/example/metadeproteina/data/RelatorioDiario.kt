package com.example.metadeproteina.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_reports")
data class DailyReport(
    @PrimaryKey val date: LocalDate,  // Data única como chave (ex.: 2024-10-05)
    val totalProtein: Double,  // Total consumido no dia
    val goal: Int,  // Meta do dia
    val percentage: Int  // % atingido (ex.: 80)
)
