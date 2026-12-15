package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.Category
import com.example.data.local.entity.CategoryWithExperiments
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

  @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
  fun getAll(): Flow<List<Category>>

  @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
  suspend fun getAllDirect(): List<Category>

  @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
  fun getById(id: String): Flow<Category?>

  @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
  suspend fun getByIdDirect(id: String): Category?

  @Query("SELECT COUNT(*) FROM categories")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM categories")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(category: Category)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(categories: List<Category>)

  @Update
  suspend fun update(category: Category)

  @Query("UPDATE categories SET completedExperiments = :completed, progressPercent = :progress, averageScore = :avgScore, lastActiveTimestamp = :timestamp WHERE id = :id")
  suspend fun updateProgress(
    id: String,
    completed: Int,
    progress: Int,
    avgScore: Int,
    timestamp: Long = System.currentTimeMillis()
  )

  @Transaction
  @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
  fun getCategoryWithExperiments(id: String): Flow<CategoryWithExperiments?>

  @Transaction
  @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
  fun getAllCategoriesWithExperiments(): Flow<List<CategoryWithExperiments>>

  @Delete
  suspend fun delete(category: Category)

  @Query("DELETE FROM categories WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM categories")
  suspend fun deleteAll()
}
