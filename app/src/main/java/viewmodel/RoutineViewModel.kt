package viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.badro.hayatiai.data.model.Routine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import repository.RoutineRepository
import javax.inject.Inject

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val repo: RoutineRepository
) : ViewModel() {

    companion object {
        private const val PAGE_SIZE = 20
    }

    // 🆕 مراقبة جميع الروتينات بشكل مباشر (تحديث تلقائي بدون تحميل ثقيل)
    val allRoutinesFlow: Flow<List<Routine>> = repo.observeRoutines()

    // 🟢 قائمة الروتينات باستخدام Paging + Flow
    val routinesFlow: Flow<PagingData<Routine>> =
        repo.getPagedRoutines(PAGE_SIZE)
            .cachedIn(viewModelScope)

    // 🟢 مراقبة روتين واحد فقط باستخدام LiveData
    val singleRoutine: LiveData<Routine?> = repo.getSingleRoutine()

    // 🟢 حفظ روتين جديد محليًا، ثم رفعه إلى Firebase
    fun saveRoutine(routine: Routine) {
        viewModelScope.launch {
            val localResult = repo.saveRoutine(routine)
            if (localResult) {
                repo.uploadRoutineToFirebase(routine)
            }
        }
    }

    // 🟢 تحديث روتين
    fun updateRoutine(routine: Routine) {
        viewModelScope.launch {
            repo.updateRoutine(routine)
        }
    }

    // 🟢 حذف روتين
    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            repo.deleteRoutine(routine)
        }
    }

    // 🟢 حذف جميع الروتينات
    fun deleteAll() {
        viewModelScope.launch {
            repo.deleteAll()
        }
    }

    // 🟢 الحصول على روتين حسب ID
    suspend fun getRoutineById(id: Int): Routine? = repo.getRoutineById(id)

    // 🟢 عدد الروتينات
    suspend fun getRoutineCount(): Int = repo.count()

    // 🟢 مزامنة الروتينات من Firebase إلى قاعدة البيانات المحلية
    fun syncRoutinesFromFirebase() {
        viewModelScope.launch {
            repo.downloadAllRoutinesFromFirebase()
        }
    }
}
