package com.badro.hayatiai.data.repository

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.badro.hayatiai.data.local.RoutineDao
import com.badro.hayatiai.data.model.Routine
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(
    private val dao: RoutineDao
) {

    // إدخال روتين واحد
    suspend fun saveRoutine(routine: Routine) = dao.insertRoutine(routine)

    // إدخال قائمة من الروتينات
    suspend fun insertAll(routines: List<Routine>) = dao.insertAll(routines)

    // تحديث روتين
    suspend fun updateRoutine(routine: Routine) = dao.updateRoutine(routine)

    // حذف روتين
    suspend fun deleteRoutine(routine: Routine) = dao.deleteRoutine(routine)

    // حذف الكل
    suspend fun deleteAll() = dao.deleteAll()

    // الحصول على روتين واحد فقط (LiveData)
    fun getSingleRoutine(): LiveData<Routine?> = dao.getSingleRoutine()

    // الحصول على روتين حسب المعرف
    suspend fun getRoutineById(id: Int): Routine? = dao.getRoutineById(id)

    // الحصول على عدد الروتينات
    suspend fun count(): Int = dao.count()

    // Paging للروتينات
    fun getPagedRoutines(pageSize: Int = 20): Flow<PagingData<Routine>> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = { dao.pagingSource() }
        ).flow
    }
}
