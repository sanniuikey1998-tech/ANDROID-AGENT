package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.db.dao.AgentDao
import com.example.data.db.entities.ActionLogEntity
import com.example.data.db.entities.ComposedMemoryEntity
import com.example.data.db.entities.KnowledgeEntityDb
import com.example.data.db.entities.MemoryEntity
import com.example.data.db.entities.MemoryRelationshipEntity
import com.example.data.db.entities.RoutineEntity
import com.example.data.db.entities.SkillEntity
import com.example.data.db.entities.TaskEntity
import com.example.data.db.entities.UserPreferenceEntity
import com.example.data.db.entities.WorkflowEntity

@Database(
    entities = [
        TaskEntity::class,
        ActionLogEntity::class,
        WorkflowEntity::class,
        UserPreferenceEntity::class,
        MemoryEntity::class,
        MemoryRelationshipEntity::class,
        ComposedMemoryEntity::class,
        SkillEntity::class,
        KnowledgeEntityDb::class,
        RoutineEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AgentDatabase : RoomDatabase() {
    abstract fun agentDao(): AgentDao

    companion object {
        @Volatile
        private var INSTANCE: AgentDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routines` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `triggerType` TEXT NOT NULL,
                        `triggerValue` TEXT NOT NULL,
                        `goalInstruction` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `executionCount` INTEGER NOT NULL,
                        `lastExecutedTimestamp` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AgentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgentDatabase::class.java,
                    "agent_database"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
