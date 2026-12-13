package ua.bodikquri.kurs.feature.rates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ua.bodikquri.kurs.core.designsystem.icon.KursIcons
import ua.bodikquri.kurs.core.designsystem.theme.KursTheme
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.rates.domain.UserExchangeRate
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Stateful entry point: connects [RatesViewModel] to the stateless [RatesScreen]. */
@Composable
internal fun RatesRouteScreen(
    onRateClick: (currencyCode: String) -> Unit,
    onTodoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: RatesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshErrorMessage = stringResource(R.string.feature_rates_refresh_error)
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(viewModel, lifecycle) {
        // Collect only while visible, on Main.immediate so no event is dropped
        // between the channel and the snackbar.
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                viewModel.events.collect { event ->
                    when (event) {
                        RatesEvent.RefreshFailed -> snackbarHostState.showSnackbar(refreshErrorMessage)
                    }
                }
            }
        }
    }

    RatesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onRateClick = onRateClick,
        onTodoClick = onTodoClick,
        onSettingsClick = onSettingsClick,
        onFavoriteChange = viewModel::setFavorite,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RatesScreen(
    uiState: RatesUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onRateClick: (currencyCode: String) -> Unit,
    onTodoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFavoriteChange: (currencyCode: String, favorite: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_rates_title)) },
                actions = {
                    IconButton(onClick = onTodoClick) {
                        Icon(
                            painter = painterResource(KursIcons.Checklist),
                            contentDescription = stringResource(R.string.feature_rates_todo),
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(KursIcons.Settings),
                            contentDescription = stringResource(R.string.feature_rates_settings),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (uiState) {
            RatesUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            is RatesUiState.Empty -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.padding(innerPadding),
            ) {
                // Pull-to-refresh needs scrollable content, even for a single message.
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillParentMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!uiState.isRefreshing) {
                                Text(
                                    text = stringResource(R.string.feature_rates_empty),
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            is RatesUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.padding(innerPadding),
            ) {
                RatesList(uiState, onRateClick, onFavoriteChange)
            }
        }
    }
}

@Composable
private fun RatesList(
    state: RatesUiState.Success,
    onRateClick: (currencyCode: String) -> Unit,
    onFavoriteChange: (currencyCode: String, favorite: Boolean) -> Unit,
) {
    val dateFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "date") {
            Text(
                text = stringResource(R.string.feature_rates_date, state.date.format(dateFormatter)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        if (state.favorites.isNotEmpty()) {
            section(R.string.feature_rates_section_favorites, state.favorites, onRateClick, onFavoriteChange)
        }
        section(R.string.feature_rates_section_all, state.others, onRateClick, onFavoriteChange)
    }
}

private fun LazyListScope.section(
    titleRes: Int,
    rates: List<UserExchangeRate>,
    onRateClick: (currencyCode: String) -> Unit,
    onFavoriteChange: (currencyCode: String, favorite: Boolean) -> Unit,
) {
    item(key = "header_$titleRes") {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        )
    }
    // Keyed by currency, so moving a rate between sections animates instead of rebinding.
    items(rates, key = { it.rate.currencyCode }) { item ->
        RateItem(
            item = item,
            onFavoriteChange = onFavoriteChange,
            modifier = Modifier
                .animateItem()
                .clickable { onRateClick(item.rate.currencyCode) },
        )
        HorizontalDivider()
    }
}

@Composable
private fun RateItem(
    item: UserExchangeRate,
    onFavoriteChange: (currencyCode: String, favorite: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    // NBU publishes 4 decimals for major currencies and up to 5-6 for cheap ones
    // (e.g. 0.32804 for DZD), so show exactly that precision, in the user's locale.
    val rateFormat = remember {
        NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 4
            maximumFractionDigits = 6
        }
    }
    ListItem(
        modifier = modifier,
        supportingContent = { Text(item.rate.name) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.feature_rates_rate_uah, rateFormat.format(item.rate.rate)),
                    style = MaterialTheme.typography.titleMedium,
                )
                IconToggleButton(
                    checked = item.isFavorite,
                    onCheckedChange = { onFavoriteChange(item.rate.currencyCode, it) },
                ) {
                    Icon(
                        painter = painterResource(
                            if (item.isFavorite) KursIcons.Star else KursIcons.StarOutline,
                        ),
                        contentDescription = stringResource(
                            if (item.isFavorite) {
                                R.string.feature_rates_remove_favorite
                            } else {
                                R.string.feature_rates_add_favorite
                            },
                            item.rate.currencyCode,
                        ),
                    )
                }
            }
        },
    ) {
        // Headline: the trailing `content` lambda in Material 3 1.5+.
        Text(item.rate.currencyCode)
    }
}

private val PreviewDate: LocalDate = LocalDate.of(2026, 12, 3)

private fun previewRate(code: String, name: String, rate: Double, favorite: Boolean) =
    UserExchangeRate(ExchangeRate(code, 0, name, rate, PreviewDate), favorite)

@Preview(showBackground = true)
@Composable
private fun RatesScreenSuccessPreview() {
    KursTheme(dynamicColor = false) {
        RatesScreen(
            uiState = RatesUiState.Success(
                date = PreviewDate,
                favorites = listOf(
                    previewRate("EUR", "Євро", 44.9876, favorite = true),
                    previewRate("USD", "Долар США", 41.2345, favorite = true),
                ),
                others = listOf(
                    previewRate("GBP", "Фунт стерлінгів", 52.1234, favorite = false),
                    previewRate("PLN", "Злотий", 10.4567, favorite = false),
                ),
                isRefreshing = false,
            ),
            snackbarHostState = SnackbarHostState(),
            onRefresh = {},
            onRateClick = {},
            onTodoClick = {},
            onSettingsClick = {},
            onFavoriteChange = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RatesScreenEmptyPreview() {
    KursTheme(dynamicColor = false) {
        RatesScreen(
            uiState = RatesUiState.Empty(isRefreshing = false),
            snackbarHostState = SnackbarHostState(),
            onRefresh = {},
            onRateClick = {},
            onTodoClick = {},
            onSettingsClick = {},
            onFavoriteChange = { _, _ -> },
        )
    }
}
