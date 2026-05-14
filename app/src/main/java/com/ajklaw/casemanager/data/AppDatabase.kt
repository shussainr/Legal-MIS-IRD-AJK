package com.ajklaw.casemanager.data

import android.content.Context
import androidx.room.*
import com.ajklaw.casemanager.model.CaseStatus
import com.ajklaw.casemanager.model.CourtTier

@Database(entities = [LegalCase::class, Attachment::class, User::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun caseDao(): CaseDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ajk_law_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromCourtTier(value: CourtTier): String = value.name

    @TypeConverter
    fun toCourtTier(value: String): CourtTier = CourtTier.valueOf(value)

    @TypeConverter
    fun fromCaseStatus(value: CaseStatus): String = value.name

    @TypeConverter
    fun toCaseStatus(value: String): CaseStatus = CaseStatus.valueOf(value)
}
