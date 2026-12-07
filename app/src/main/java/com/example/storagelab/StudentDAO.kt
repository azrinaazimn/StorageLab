package com.example.storagelab

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    // Insert student
    @Insert
    suspend fun insert(student: Student)

    // Update student
    @Update
    suspend fun update(student: Student)

    // Delete student
    @Delete
    suspend fun delete(student: Student)

    // Display all students
    @Query("SELECT * FROM students ORDER BY id ASC")
    fun all(): Flow<List<Student>>

    // Search student by name
    @Query("SELECT * FROM students WHERE name LIKE '%' || :term || '%' ORDER BY name")
    fun search(term: String): Flow<List<Student>>

    // Count students
    @Query("SELECT COUNT(*) FROM students")
    suspend fun countNow(): Int
}
