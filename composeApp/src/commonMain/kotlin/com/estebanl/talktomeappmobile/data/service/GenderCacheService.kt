package com.estebanl.talktomeappmobile.data.service

import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.repository.LookupRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GenderCacheService(
    private val lookupRepository: LookupRepository,
    private val logger: Logger,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) {
    companion object {
        private const val TAG = "GenderCacheService"
        private const val MAX_RETRIES = 2
        private const val RETRY_DELAY_MS = 2000L
    }

    private var loadJob: Job? = null

    private val _genders = MutableStateFlow<List<GenderModel>>(emptyList())
    val genders: StateFlow<List<GenderModel>> = _genders.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadGenders()
    }

    private fun loadGenders() {
        if (loadJob?.isActive == true) return

        loadJob = scope.launch {
            _isLoading.value = true
            _error.value = null

            var attempt = 0
            var success = false

            while (attempt <= MAX_RETRIES && !success) {
                if (attempt > 0) {
                    logger.i(TAG, "Retrying gender load (attempt ${attempt + 1}/${MAX_RETRIES + 1})")
                    delay(RETRY_DELAY_MS)
                }

                val result = lookupRepository.getGenders()
                result.fold(
                    onSuccess = { genderList ->
                        _genders.value = genderList
                        _isLoading.value = false
                        _error.value = null
                        success = true
                        logger.i(TAG, "Genders loaded successfully: ${genderList.size} items")
                    },
                    onFailure = { error ->
                        attempt++
                        if (attempt > MAX_RETRIES) {
                            val errorMsg = error.message ?: "Failed to load genders"
                            _error.value = errorMsg
                            _isLoading.value = false
                            logger.e(TAG, "Failed to load genders after $attempt attempts", error)
                        } else {
                            logger.w(TAG, "Gender load attempt $attempt failed, will retry", error)
                        }
                    }
                )
            }
        }
    }

    fun retry() {
        logger.i(TAG, "Manual retry requested")
        loadGenders()
    }
}
