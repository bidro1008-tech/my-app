package com.badro.hayatiai.data.local

import androidx.lifecycle.LiveData
import androidx.paging.PagingSource
import androidx.room.*
import com.badro.hayatiai.data.model.Routine
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {

    // 🟢 إدخال روتين واحد
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine)

    // 🟢 إدخال قائمة من الروتينات (مثالي للمزامنة أو الاختبار)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(routines: List<Routine>)

    // 🟢 تحديث روتين
    @Update
    suspend fun updateRoutine(routine: Routine)

    // 🟢 حذف روتين
    @Delete
    suspend fun deleteRoutine(routine: Routine)

    // 🟢 حذف الكل
    @Query("DELETE FROM Routine")
    suspend fun deleteAll()

    // 🟢 الحصول على روتين واحد فقط (مثالي إذا عندك واحد فقط)
    @Query("SELECT * FROM Routine LIMIT 1")
    fun getSingleRoutine(): LiveData<Routine?>

    // 🟢 الحصول على روتين بواسطة المعرّف
    @Query("SELECT * FROM Routine WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: Int): Routine?

    // 🟢 استعلام Paging Source للـ Paging 3
    @Query("SELECT * FROM Routine ORDER BY id ASC")
    fun pagingSource(): PagingSource<Int, Routine>

    // 🟢 عدد الروتينات
    @Query("SELECT COUNT(*) FROM Routine")
    suspend fun count(): Int

    // 🆕 تحميل كل الروتينات بشكل تدريجي باستخدام Flow
    @Query("SELECT * FROM Routine ORDER BY id DESC")
    fun getAllRoutinesFlow(): Flow<List<Routine>>
}
