package com.badro.hayatiai.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.badro.hayatiai.data.local.AppDatabase
import net.sqlcipher.database.SupportFactory

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    // 🔹 هنا تضيف Migrations (مثال من الإصدار 1 إلى 2)
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // مثال: إضافة عمود جديد بدون حذف البيانات
            // db.execSQL("ALTER TABLE users ADD COLUMN age INTEGER NOT NULL DEFAULT 0")
        }
    }

    fun getDatabase(context: Context, passphrase: ByteArray): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val factory = SupportFactory(passphrase)
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "hayatiai_db"
            )
                .openHelperFactory(factory) // ✅ تشفير باستخدام SQLCipher
                .addMigrations(MIGRATION_1_2) // ✅ تحديث آمن بدون حذف
                .build()

            INSTANCE = instance
            instance
        }
    }
}
