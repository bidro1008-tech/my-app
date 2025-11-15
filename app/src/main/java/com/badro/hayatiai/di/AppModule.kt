package com.badro.hayatiai.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.badro.hayatiai.data.local.AppDatabase
import repository.RoutineRepository
import com.badro.hayatiai.data.local.RoutineDao
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // مثال على Migration من النسخة 1 إلى 2
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE routines ADD COLUMN description TEXT DEFAULT '' NOT NULL")
        }
    }

    // مثال على Migration من النسخة 2 إلى 3
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS user_settings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    dark_mode_enabled INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent())
        }
    }

    // إنشاء قاعدة البيانات مع إضافة الـ Migrations
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "hayatiai_database"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    // DAO
    @Provides
    @Singleton
    fun provideRoutineDao(db: AppDatabase): RoutineDao = db.routineDao()

    // إضافة FirebaseFirestore كمصدر بيانات (تم إضافة هذا)
    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    // تعديل لتوفير RoutineRepository مع FirebaseFirestore
    @Provides
    @Singleton
    fun provideRoutineRepository(
        dao: RoutineDao,
        firestore: FirebaseFirestore
    ): RoutineRepository = RoutineRepository(dao, firestore)
}
