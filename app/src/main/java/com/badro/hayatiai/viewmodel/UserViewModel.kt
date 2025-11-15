package com.badro.hayatiai.viewmodel

import com.badro.hayatiai.data.security.PassphraseManager
import android.app.Application
import androidx.lifecycle.*
import com.badro.hayatiai.data.local.AppDatabase
import com.badro.hayatiai.data.model.UserEntity
import com.badro.hayatiai.data.repository.UserRepository
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private var repository: UserRepository? = null

    init {
        viewModelScope.launch {
            val passphrase = PassphraseManager.getOrCreatePassphrase(application)
            val dao = AppDatabase.getDatabase(application, passphrase).userDao()
            repository = UserRepository(dao)
        }
    }

    fun saveUser(name: String, interests: List<String>, routine: List<String>) {
        val user = UserEntity(
            name = name,
            interests = interests.joinToString(","),
            routine = routine.joinToString("\n")
        )

        viewModelScope.launch {
            repository?.saveUser(user)
        }
    }

    fun loadUser(): LiveData<UserEntity?> {
        val result = MutableLiveData<UserEntity?>()
        viewModelScope.launch {
            result.value = repository?.getUser()
        }
        return result
    }
}
