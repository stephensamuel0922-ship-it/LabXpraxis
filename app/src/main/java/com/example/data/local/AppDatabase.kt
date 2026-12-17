package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.CategoryDao
import com.example.data.local.dao.DepartmentProgressDao
import com.example.data.local.dao.ExperimentDao
import com.example.data.local.dao.LaboratoryStatusDao
import com.example.data.local.dao.OfflineLabNoteDao
import com.example.data.local.dao.ReactionLogDao
import com.example.data.local.dao.SavedExperimentDao
import com.example.data.local.dao.SimulationNoteDao
import com.example.data.local.entity.Category
import com.example.data.local.entity.DepartmentProgress
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.LaboratoryStatus
import com.example.data.local.entity.OfflineLabNote
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.SavedExperiment
import com.example.data.local.entity.SimulationNote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
  entities = [
    Experiment::class,
    Category::class,
    LaboratoryStatus::class,
    SimulationNote::class,
    ReactionLog::class,
    SavedExperiment::class,
    DepartmentProgress::class,
    OfflineLabNote::class
  ],
  version = 5,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

  abstract fun experimentDao(): ExperimentDao
  abstract fun categoryDao(): CategoryDao
  abstract fun laboratoryStatusDao(): LaboratoryStatusDao
  abstract fun simulationNoteDao(): SimulationNoteDao
  abstract fun reactionLogDao(): ReactionLogDao
  abstract fun savedExperimentDao(): SavedExperimentDao
  abstract fun departmentProgressDao(): DepartmentProgressDao
  abstract fun offlineLabNoteDao(): OfflineLabNoteDao

  companion object {
    const val DATABASE_NAME = "scientia_lab.db"

    private val databaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(
      context: Context,
      scope: CoroutineScope = databaseScope
    ): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          DATABASE_NAME
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .addCallback(AppDatabaseCallback(scope))
          .build()
        INSTANCE = instance
        instance
      }
    }

    fun getInstance(
      context: Context,
      scope: CoroutineScope = databaseScope
    ): AppDatabase = getDatabase(context, scope)
  }

  private class AppDatabaseCallback(
    private val scope: CoroutineScope
  ) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
      super.onCreate(db)
      INSTANCE?.let { database ->
        scope.launch(Dispatchers.IO) {
          val repository = ExperimentRepository(
            database.experimentDao(),
            database.laboratoryStatusDao(),
            database.simulationNoteDao(),
            database.reactionLogDao(),
            database.categoryDao(),
            database.savedExperimentDao(),
            database.departmentProgressDao(),
            database.offlineLabNoteDao()
          )
          repository.seedCurriculumExperiments()
          repository.seedDepartmentProgress()
        }
      }
    }

    override fun onOpen(db: SupportSQLiteDatabase) {
      super.onOpen(db)
      INSTANCE?.let { database ->
        scope.launch(Dispatchers.IO) {
          val repository = ExperimentRepository(
            database.experimentDao(),
            database.laboratoryStatusDao(),
            database.simulationNoteDao(),
            database.reactionLogDao(),
            database.categoryDao(),
            database.savedExperimentDao(),
            database.departmentProgressDao(),
            database.offlineLabNoteDao()
          )
          repository.ensureSeeded()
        }
      }
    }
  }
}

typealias LabDatabase = AppDatabase
typealias ScientiaDatabase = AppDatabase
