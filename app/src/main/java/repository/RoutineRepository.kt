package repository

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.badro.hayatiai.data.local.RoutineDao
import com.badro.hayatiai.data.model.Routine
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val firestore: FirebaseFirestore
) {

    companion object {
        private const val TAG = "RoutineRepository"
        private const val COLLECTION_NAME = "routines"
    }

    // 🟢 إدخال روتين محلي
    suspend fun saveRoutine(routine: Routine): Boolean {
        return try {
            routineDao.insertRoutine(routine)
            Log.i(TAG, "✅ Room: Routine inserted: ${routine.id}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Room insert failed: ${e.message}", e)
            false
        }
    }

    // 🟢 مزامنة روتين إلى Firebase
    suspend fun uploadRoutineToFirebase(routine: Routine): Boolean {
        return try {
            firestore.collection(COLLECTION_NAME)
                .document(routine.id.toString())
                .set(routine)
                .await()
            Log.i(TAG, "✅ Firebase: Routine uploaded: ${routine.id}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Firebase upload failed: ${e.message}", e)
            false
        }
    }

    // 🟢 تحميل كل الروتينات من Firebase إلى Room
    suspend fun downloadAllRoutinesFromFirebase(): Boolean {
        return try {
            val snapshot = firestore.collection(COLLECTION_NAME).get().await()
            val routines = snapshot.toObjects(Routine::class.java)
            routineDao.insertAll(routines)
            Log.i(TAG, "✅ Firebase → Room: Synced ${routines.size} routines")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Firebase download failed: ${e.message}", e)
            false
        }
    }

    // 🟢 باقي دوال Room المعتادة

    suspend fun updateRoutine(routine: Routine): Boolean {
        return try {
            routineDao.updateRoutine(routine)
            Log.i(TAG, "✅ Room: Routine updated: ${routine.id}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Update failed: ${e.message}", e)
            false
        }
    }

    suspend fun deleteRoutine(routine: Routine): Boolean {
        return try {
            routineDao.deleteRoutine(routine)
            Log.i(TAG, "✅ Routine deleted: ${routine.id}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Delete failed: ${e.message}", e)
            false
        }
    }

    suspend fun deleteAll(): Boolean {
        return try {
            routineDao.deleteAll()
            Log.i(TAG, "✅ All routines deleted")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Delete all failed: ${e.message}", e)
            false
        }
    }

    fun getSingleRoutine() = routineDao.getSingleRoutine()

    suspend fun getRoutineById(id: Int): Routine? {
        return try {
            routineDao.getRoutineById(id)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Get by ID failed: ${e.message}", e)
            null
        }
    }

    fun getPagedRoutines(pageSize: Int = 20): Flow<PagingData<Routine>> {
        return Pager(
            config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
            pagingSourceFactory = { routineDao.pagingSource() }
        ).flow
            .catch { e -> Log.e(TAG, "❌ Paging error: ${e.message}", e) }
            .flowOn(Dispatchers.IO)
    }

    suspend fun count(): Int {
        return try {
            routineDao.count()
        } catch (e: Exception) {
            Log.e(TAG, "❌ Count failed: ${e.message}", e)
            0
        }
    }

    // 🆕 🔹 مراقبة الروتينات بشكل مباشر (أخف من Paging في الخلفية)
    fun observeRoutines(): Flow<List<Routine>> {
        return routineDao
            .getAllRoutinesFlow()
            .flowOn(Dispatchers.IO)
    }
}
