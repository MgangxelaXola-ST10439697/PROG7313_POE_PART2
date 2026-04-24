package com.example.prog7313_poe_part2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query


@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense)

    @Query("SELECT * FROM Expense ORDER BY date DESC")
    suspend fun getAllExpense(): List<Expense>

    @Query("SELECT SUM(amount) FROM Expense")
    suspend fun getTotalSpending(): Double?
}