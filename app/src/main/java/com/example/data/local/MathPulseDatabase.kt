package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuizAttemptEntity::class,
        QuestionMasteryEntity::class,
        BookmarkedFormulaEntity::class,
        SolvedAiProblemEntity::class,
        StudyPlanEntity::class,
        StudyPlanTaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MathPulseDatabase : RoomDatabase() {
    abstract fun mathPulseDao(): MathPulseDao

    companion object {
        @Volatile
        private var INSTANCE: MathPulseDatabase? = null

        fun getInstance(context: Context): MathPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MathPulseDatabase::class.java,
                    "mathpulse_offline.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
