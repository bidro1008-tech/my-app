package com.badro.hayatiai

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.badro.hayatiai.data.local.RoutineDao
import com.badro.hayatiai.data.model.Routine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * FakeRoutineDao - نسخة وهمية من قاعدة البيانات لاستخدامها في Unit Tests.
 * الهدف منها اختبار المنطق بدون الحاجة لقاعدة بيانات حقيقية.
 */
class FakeRoutineDao : RoutineDao {

    private val routines = mutableListOf<Routine>()
    private val singleRoutineLiveData = MutableLiveData<Routine?>()

    override suspend fun insertRoutine(routine: Routine) {
        routines.add(routine)
        singleRoutineLiveData.postValue(routine)
    }

    override suspend fun insertAll(routines: List<Routine>) {
        this.routines.addAll(routines)
        if (routines.isNotEmpty()) {
            singleRoutineLiveData.postValue(routines.last())
        }
    }

    override suspend fun updateRoutine(routine: Routine) {
        val index = routines.indexOfFirst { it.id == routine.id }
        if (index != -1) {
            routines[index] = routine
        }
    }

    override suspend fun deleteRoutine(routine: Routine) {
        routines.removeIf { it.id == routine.id }
    }

    override suspend fun deleteAll() {
        routines.clear()
        singleRoutineLiveData.postValue(null)
    }

    override fun getSingleRoutine(): LiveData<Routine?> = singleRoutineLiveData

    override suspend fun getRoutineById(id: Int): Routine? {
        return routines.find { it.id == id }
    }

    override fun pagingSource(): PagingSource<Int, Routine> {
        return object : PagingSource<Int, Routine>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Routine> {
                return LoadResult.Page(
                    data = routines,
                    prevKey = null,
                    nextKey = null
                )
            }

            override fun getRefreshKey(state: PagingState<Int, Routine>): Int? = null
        }
    }

    override suspend fun count(): Int = routines.size

    // ✅ إضافة هذه الدالة لحل الخطأ
    override fun getAllRoutinesFlow(): Flow<List<Routine>> {
        return flowOf(routines)
    }
}
