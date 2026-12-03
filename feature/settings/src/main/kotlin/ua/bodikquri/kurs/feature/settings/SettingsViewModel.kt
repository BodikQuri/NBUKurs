package ua.bodikquri.kurs.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.AnalyticsHelper
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.core.model.ThemeConfig
import javax.inject.Inject

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(val themeConfig: ThemeConfig) : SettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = userDataRepository.userData
        .map { SettingsUiState.Success(it.themeConfig) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState.Loading,
        )

    fun setThemeConfig(themeConfig: ThemeConfig) {
        viewModelScope.launch {
            userDataRepository.setThemeConfig(themeConfig)
        }
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.THEME_CHANGED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.THEME, themeConfig.name.lowercase()),
                ),
            ),
        )
    }
}
