package com.badro.hayatiai.data.local

import android.content.Context
import android.util.Log
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.badro.hayatiai.data.model.Routine
import com.badro.hayatiai.data.model.UserEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [UserEntity::class, Routine::class],
    version = 2,
    exportSchema = true // ✅ احتفظ بالـ Schema لتتبع التعديلات
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun routineDao(): RoutineDao

    companion object {
        private const val TAG = "AppDatabase"
        private const val DB_NAME = "hayatiai_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val mutex = Mutex()

        /**
         * ✅ دالة الحصول على قاعدة البيانات بشكل آمن
         * تستخدم SQLCipher للتشفير وMigration للحفاظ على البيانات
         */
        suspend fun getDatabase(context: Context, passphrase: ByteArray): AppDatabase {
            return INSTANCE ?: mutex.withLock {
                INSTANCE ?: buildDatabase(context, passphrase).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context, passphrase: ByteArray): AppDatabase {
            return try {
                val factory = SupportFactory(passphrase)
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .openHelperFactory(factory)
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { Log.i(TAG, "✅ Database initialized successfully") }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Database initialization failed: ${e.message}", e)
                throw e
            }
        }

        /**
         * ✅ Migration من الإصدار 1 إلى 2 بدون حذف بيانات
         * مثال فقط — يمكنك تعديل الأعمدة أو الجداول كما تحتاج لاحقًا
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    // إضافة عمود جديد بدون فقدان البيانات القديمة
                    db.execSQL("ALTER TABLE UserEntity ADD COLUMN lastLogin TEXT DEFAULT NULL")
                    Log.i(TAG, "✅ Migration 1→2 applied successfully.")
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Migration 1→2 failed: ${e.message}", e)
                    throw e
                }
            }
        }
    }
}
