package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state.asStateFlow()

    private var isLoading = false
    private var hasStarted = false

    fun start() {
        if (hasStarted || isLoading) return
        hasStarted = true
        loadData(initial = true)
    }

    fun refresh() {
        if (isLoading) return
        val currentState = _state.value
        if (currentState is PassScreenState.Content) {
            _state.value = currentState.copy(isRefreshing = true)
            loadData(initial = false)
        }
    }

    fun retry() {
        if (isLoading) return
        if (_state.value is PassScreenState.InitialError) {
            loadData(initial = true)
        }
    }

    private fun loadData(initial: Boolean) {
        isLoading = true
        if (initial) {
            _state.value = PassScreenState.InitialLoading
        }

        scope.launch {
            val result = repository.load()
            val oldData = (_state.value as? PassScreenState.Content)?.data

            if (result.isSuccess) {
                val data = result.getOrThrow()
                _state.value = PassScreenState.Content(data, isRefreshing = false, isOffline = false)
            } else {
                val message = result.exceptionOrNull()?.message ?: "Не удалось загрузить пропуск"
                if (initial) {
                    _state.value = PassScreenState.InitialError(message)
                } else if (oldData != null) {
                    _state.value = PassScreenState.Content(oldData, isRefreshing = false, isOffline = true)
                }
            }
            isLoading = false
        }
    }
}
