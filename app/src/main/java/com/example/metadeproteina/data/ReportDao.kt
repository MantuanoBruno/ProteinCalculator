package com.example.metadeproteina.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ReportDao {
    @Query("SELECT AVG(totalProtein) FROM daily_reports WHERE date >= :startDate")
    suspend fun getAverageProtein(startDate: LocalDate): Double?

    @Query("SELECT * FROM daily_reports ORDER BY date DESC")
    fun getAllReports(): Flow<List<DailyReport>>

    @Query("SELECT * FROM daily_reports WHERE date = :date")
    suspend fun getReportForDate(date: LocalDate): DailyReport?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: DailyReport)

    @Query("DELETE FROM daily_reports WHERE date < :cutoffDate")
    suspend fun deleteOldReports(cutoffDate: LocalDate)
}
