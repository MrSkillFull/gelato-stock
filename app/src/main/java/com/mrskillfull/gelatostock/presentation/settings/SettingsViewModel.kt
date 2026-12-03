package com.mrskillfull.gelatostock.presentation.settings

import androidx.lifecycle.*
import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import com.mrskillfull.gelatostock.domain.model.SettingsRules
import com.mrskillfull.gelatostock.domain.repository.AppearanceRepository
import com.mrskillfull.gelatostock.domain.repository.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SettingsUiState(
    val input: String = "",
    val saved: Long? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val dirty: Boolean = false,
    val error: String? = null,
    val loadError: String? = null,
    val message: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val fontScale: AppFontScale = AppFontScale.NORMAL,
)

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val appearanceRepository: AppearanceRepository? = null,
) : ViewModel() {
    private val mutable = MutableStateFlow(
        appearanceRepository?.settings?.value?.let {
            SettingsUiState(themeMode = it.themeMode, fontScale = it.fontScale)
        } ?: SettingsUiState()
    )
    val state = mutable.asStateFlow()
    private var observation: Job? = null

    init {
        reload()
        appearanceRepository?.let { repo ->
            viewModelScope.launch {
                repo.settings.collect { appearance ->
                    mutable.update {
                        it.copy(
                            themeMode = appearance.themeMode,
                            fontScale = appearance.fontScale
                        )
                    }
                }
            }
        }
    }

    fun reload() {
        observation?.cancel()
        mutable.update { it.copy(loading = true, loadError = null) }
        observation = viewModelScope.launch {
            try {
                repository.observeLowStockThreshold().collect { value ->
                    mutable.update { it.copy(saved = value, input = if (it.dirty) it.input else value.toString(), loading = false, loadError = null) }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutable.update { it.copy(loading = false, loadError = "Não foi possível carregar a configuração. Tente novamente.") } }
        }
    }

    fun change(value: String) {
        if (!state.value.busy) mutable.update { it.copy(input = value, dirty = true, error = null, message = null) }
    }

    fun selectThemeMode(mode: AppThemeMode) {
        if (state.value.busy) return
        appearanceRepository?.setThemeMode(mode)
        mutable.update { it.copy(themeMode = mode) }
    }

    fun selectFontScale(scale: AppFontScale) {
        if (state.value.busy) return
        appearanceRepository?.setFontScale(scale)
        mutable.update { it.copy(fontScale = scale) }
    }

    fun save() {
        val current = state.value
        if (current.busy || current.loading || current.loadError != null) return
        val value = try { SettingsRules.parseThreshold(current.input) }
        catch (e: IllegalArgumentException) { mutable.update { it.copy(error = e.message, message = null) }; return }
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                repository.setLowStockThreshold(value)
                mutable.update { it.copy(saved = value, input = value.toString(), dirty = false, message = "Limite de estoque baixo salvo.") }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutable.update { it.copy(error = "Não foi possível salvar o limite. Tente novamente.") } }
            finally { mutable.update { it.copy(busy = false) } }
        }
    }

    class Factory(
        private val repository: SettingsRepository,
        private val appearanceRepository: AppearanceRepository? = null,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(SettingsViewModel::class.java))
            @Suppress("UNCHECKED_CAST") return SettingsViewModel(repository, appearanceRepository) as T
        }
    }
}
