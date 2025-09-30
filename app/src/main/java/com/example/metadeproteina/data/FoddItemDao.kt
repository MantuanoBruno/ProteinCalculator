package com.example.metadeproteina.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface FoodItemDao {
    @Insert
    suspend fun insertFoodItem(foodItem: FoodItemEntity)
    @Query("SELECT * FROM food_items WHERE date = :date ORDER BY id ASC")
    fun getFoodItemsByDate(date: String): Flow<List<FoodItemEntity>>
    @Query("DELETE FROM food_items WHERE date = :date")
    suspend fun clearFoodItemsByDate(date: String)
}
