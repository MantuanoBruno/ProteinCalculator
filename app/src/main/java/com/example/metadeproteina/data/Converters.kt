package com.example.metadeproteina.data

import androidx.room.TypeConverter
import java.time.LocalDate
import android.os.Build
import androidx.annotation.RequiresApi
class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()
    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }
}