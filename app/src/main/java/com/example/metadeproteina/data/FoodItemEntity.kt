package com.example.metadeproteina.data

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "food_items")

data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantityGrams: Int,
    val protein: Double,
    val date: String  // Armazenar data como String ISO (ex: "2024-06-15")
)
