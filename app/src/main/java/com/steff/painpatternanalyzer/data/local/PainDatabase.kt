package com.steff.painpatternanalyzer.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.steff.painpatternanalyzer.model.PainEntry

@Database(entities = [PainEntry::class], version = 2, exportSchema = false)
abstract class PainDatabase : RoomDatabase() {

    abstract fun painEntryDao(): PainEntryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE pain_entries ADD COLUMN photoUri TEXT DEFAULT NULL"
                )
            }
        }

        @Volatile
        private var INSTANCE: PainDatabase? = null

        fun getInstance(context: Context): PainDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    PainDatabase::class.java,
                    "pain_pattern_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
