package ua.bodikquri.kurs.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.bodikquri.kurs.core.designsystem.icon.KursIcons
import ua.bodikquri.kurs.core.designsystem.theme.KursTheme
import ua.bodikquri.kurs.core.model.ThemeConfig

@Composable
internal fun SettingsRouteScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onBack = onBack,
        onThemeConfigChange = viewModel::setThemeConfig,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onThemeConfigChange: (ThemeConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(KursIcons.ArrowBack),
                            contentDescription = stringResource(R.string.feature_settings_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            SettingsUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            is SettingsUiState.Success -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            ) {
                SectionTitle(R.string.feature_settings_theme)
                ThemeChooser(selected = uiState.themeConfig, onSelect = onThemeConfigChange)

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                SectionTitle(R.string.feature_settings_about)
                Text(
                    text = stringResource(R.string.feature_settings_data_source),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun ThemeChooser(
    selected: ThemeConfig,
    onSelect: (ThemeConfig) -> Unit,
) {
    // selectableGroup + selectable(role = RadioButton): TalkBack reads "1 of 3, selected".
    Column(modifier = Modifier.selectableGroup()) {
        ThemeConfig.entries.forEach { config ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .selectable(
                        selected = config == selected,
                        onClick = { onSelect(config) },
                        role = Role.RadioButton,
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The whole row handles the click; the radio is only visual.
                RadioButton(selected = config == selected, onClick = null)
                Text(
                    text = stringResource(config.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
        }
    }
}

private val ThemeConfig.labelRes: Int
    get() = when (this) {
        ThemeConfig.FOLLOW_SYSTEM -> R.string.feature_settings_theme_system
        ThemeConfig.LIGHT -> R.string.feature_settings_theme_light
        ThemeConfig.DARK -> R.string.feature_settings_theme_dark
    }

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    KursTheme(dynamicColor = false) {
        SettingsScreen(
            uiState = SettingsUiState.Success(ThemeConfig.FOLLOW_SYSTEM),
            onBack = {},
            onThemeConfigChange = {},
        )
    }
}
