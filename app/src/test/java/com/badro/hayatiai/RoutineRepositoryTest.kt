package com.badro.hayatiai

import com.badro.hayatiai.data.local.RoutineDao
import com.badro.hayatiai.data.model.Routine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(
    private val routineDao: RoutineDao
) {

    // 🟢 إدخال روتين جديد
    suspend fun insertRoutine(routine: Routine) {
        routineDao.insertRoutine(routine)
    }

    // 🟢 إدخال قائمة من الروتينات (مفيد للمزامنة)
    suspend fun insertAll(routines: List<Routine>) {
        routineDao.insertAll(routines)
    }

    // 🟢 تحديث روتين
    suspend fun updateRoutine(routine: Routine) {
        routineDao.updateRoutine(routine)
    }

    // 🟢 حذف روتين
    suspend fun deleteRoutine(routine: Routine) {
        routineDao.deleteRoutine(routine)
    }

    // 🟢 حذف الكل
    suspend fun deleteAll() {
        routineDao.deleteAll()
    }

    // 🟢 الحصول على روتين واحد فقط
    fun getSingleRoutine() = routineDao.getSingleRoutine()

    // 🟢 الحصول على روتين حسب المعرف
    suspend fun getRoutineById(id: Int) = routineDao.getRoutineById(id)

    // 🟢 عدد الروتينات
    suspend fun count(): Int = routineDao.count()

    // 🟢 Paging Source (لـ Paging 3)
    fun getPagedRoutines(pageSize: Int) = routineDao.pagingSource()

    // 🆕 🔹 مراقبة الروتينات بشكل مباشر (أخف من Paging في الخلفية)
    fun observeRoutines(): Flow<List<Routine>> {
        return routineDao.getAllRoutinesFlow().flowOn(Dispatchers.IO)
    }
}
