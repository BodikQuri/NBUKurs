package ua.bodikquri.kurs.feature.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import ua.bodikquri.kurs.feature.details.domain.HistoryPeriod
import ua.bodikquri.kurs.feature.details.domain.RateChange
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun DetailsRouteScreen(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshErrorMessage = stringResource(R.string.feature_details_refresh_error)
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                viewModel.events.collect { event ->
                    when (event) {
                        DetailsEvent.RefreshFailed -> snackbarHostState.showSnackbar(refreshErrorMessage)
                    }
                }
            }
        }
    }

    DetailsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onPeriodSelect = viewModel::selectPeriod,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailsScreen(
    uiState: DetailsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onPeriodSelect: (HistoryPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.currencyCode) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(KursIcons.ArrowBack),
                            contentDescription = stringResource(R.string.feature_details_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Scrollable so pull-to-refresh works and the content fits small screens.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PeriodSelector(selected = uiState.period, onSelect = onPeriodSelect)

                when (val content = uiState.content) {
                    DetailsContent.Loading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ChartHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }

                    DetailsContent.Empty -> Text(
                        text = stringResource(R.string.feature_details_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                    )

                    is DetailsContent.History -> HistoryContent(content)
                }
            }
        }
    }
}

private val ChartHeight = 200.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodSelector(
    selected: HistoryPeriod,
    onSelect: (HistoryPeriod) -> Unit,
) {
    val periods = HistoryPeriod.entries
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        periods.forEachIndexed { index, period ->
            SegmentedButton(
                selected = period == selected,
                onClick = { onSelect(period) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size),
            ) {
                Text(stringResource(period.labelRes))
            }
        }
    }
}

private val HistoryPeriod.labelRes: Int
    get() = when (this) {
        HistoryPeriod.WEEK -> R.string.feature_details_period_week
        HistoryPeriod.MONTH -> R.string.feature_details_period_month
        HistoryPeriod.QUARTER -> R.string.feature_details_period_quarter
    }

@Composable
private fun HistoryContent(content: DetailsContent.History) {
    val rateFormat = remember {
        NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 4
            maximumFractionDigits = 6
        }
    }
    val dateFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    val values = content.points.map { it.rate }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(content.name, style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.feature_details_rate_uah, rateFormat.format(content.latest.rate)),
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = stringResource(R.string.feature_details_rate_date, content.latest.date.format(dateFormatter)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content.change?.let { change ->
            Text(
                text = changeText(change, rateFormat),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }

    val minText = rateFormat.format(values.min())
    val maxText = rateFormat.format(values.max())
    RateChart(
        values = values,
        lineColor = MaterialTheme.colorScheme.primary,
        description = stringResource(
            R.string.feature_details_chart_description,
            content.points.first().date.format(dateFormatter),
            content.points.last().date.format(dateFormatter),
            minText,
            maxText,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(ChartHeight),
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = stringResource(R.string.feature_details_min, minText),
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = stringResource(R.string.feature_details_max, maxText),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun changeText(change: RateChange, rateFormat: NumberFormat): String {
    val percentFormat = remember {
        NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }
    val sign = if (change.absolute > 0) "+" else ""
    return stringResource(
        R.string.feature_details_change,
        sign + rateFormat.format(change.absolute),
        sign + percentFormat.format(change.percent),
    )
}

private fun previewRates(): List<ExchangeRate> {
    val start = LocalDate.of(2026, 11, 4)
    return listOf(44.9, 45.1, 45.0, 45.3, 45.5, 45.4, 45.2, 45.35, 45.6, 45.21).mapIndexed { i, rate ->
        ExchangeRate("USD", 840, "Долар США", rate, start.plusDays(i * 3L))
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsScreenPreview() {
    val points = previewRates()
    KursTheme(dynamicColor = false) {
        DetailsScreen(
            uiState = DetailsUiState(
                currencyCode = "USD",
                period = HistoryPeriod.MONTH,
                isRefreshing = false,
                content = DetailsContent.History(
                    name = "Долар США",
                    latest = points.last(),
                    points = points,
                    change = RateChange(absolute = 0.31, percent = 0.69),
                ),
            ),
            snackbarHostState = SnackbarHostState(),
            onBack = {},
            onRefresh = {},
            onPeriodSelect = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsScreenEmptyPreview() {
    KursTheme(dynamicColor = false) {
        DetailsScreen(
            uiState = DetailsUiState("USD", HistoryPeriod.WEEK, isRefreshing = false, DetailsContent.Empty),
            snackbarHostState = SnackbarHostState(),
            onBack = {},
            onRefresh = {},
            onPeriodSelect = {},
        )
    }
}
