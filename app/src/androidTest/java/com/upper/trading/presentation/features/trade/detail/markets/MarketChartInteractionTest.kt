package com.upper.trading.presentation.features.trade.detail.markets

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.upper.trading.presentation.features.main.MainActivity
import com.upper.trading.presentation.features.trade.detail.markets.components.ChartInteraction
import com.upper.trading.presentation.features.trade.detail.markets.components.ChartInteractionState
import com.upper.trading.presentation.features.trade.detail.markets.components.MarketChartView
import com.upper.trading.presentation.features.trade.detail.markets.components.TradeMarketDetailChart
import com.upper.trading.presentation.features.trade.detail.markets.components.marketChartTimeframes
import com.upper.trading.presentation.theme.TradingTheme
import kotlinx.collections.immutable.toPersistentList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Runtime fixtures exercise the production renderer with deterministic historical prices. */
@RunWith(AndroidJUnit4::class)
class MarketChartInteractionTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val fixture = mutableStateOf(Fixture())
    private lateinit var activity: MainActivity
    private var downTime = 0L
    private val pointers = linkedMapOf<Int, Pair<Float, Float>>()

    @Test
    fun chartLoadingAndErrorScreenshots() {
        val loading = mutableStateOf(true)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                activity = it
                it.setContent {
                    TradingTheme(darkTheme = true) {
                        Surface(Modifier.fillMaxSize()) {
                            Column(Modifier.padding(top = 48.dp, start = 16.dp, end = 16.dp)) {
                                TradeMarketDetailChart(
                                    candles = emptyList<CandleUiModel>().toPersistentList(),
                                    timeframes = marketChartTimeframes,
                                    selectedTimeframe = ChartRange.ONE_DAY,
                                    isLoading = loading.value,
                                    isError = !loading.value,
                                    onTimeframeSelected = {},
                                    onExpandClick = {},
                                )
                            }
                        }
                    }
                }
            }
            instrumentation.waitForIdleSync()
            capture("chart-loading-dark")
            instrumentation.runOnMainSync { loading.value = false }
            instrumentation.waitForIdleSync()
            capture("chart-error-dark")
            SystemClock.sleep(10_000)
        }
    }

    @Test
    fun fullScreenLayoutSmoke() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                activity = it
                it.setContent {
                    TradingTheme(darkTheme = true) {
                        TradeMarketsDetailScreen(
                            state = Fixture().state.copy(
                                instrument = MarketInstrumentUiModel(
                                    symbol = "BTC/USDT",
                                    baseAsset = "Bitcoin",
                                    quoteAsset = "USDT",
                                    marketTypeLabel = "Bitcoin · Spot",
                                    isFavorite = true,
                                ),
                                price = MarketPriceUiModel(
                                    lastPrice = "68,450.20",
                                    changeAmount = "+1,571.24",
                                    changePercent = "+2.35%",
                                    periodHigh = "69,320.00",
                                    periodLow = "66,780.00",
                                    periodVolume = "24.8K BTC",
                                ),
                                overview = MarketOverviewUiModel(
                                    statistics = OverviewUiModel("$1.35T", "19.8M BTC", "$1.69B"),
                                    periodVolume = "24.8K BTC",
                                ),
                                chart = MarketChartUiModel(candles = List(96) { index ->
                                    val close = 68_450.20 - (95 - index) * 13.0 +
                                        (kotlin.math.sin(index * 0.45) -
                                            kotlin.math.sin(95 * 0.45)) * 280.0
                                    CandleUiModel(
                                        timestampMillis = 1_797_033_600_000L - (95 - index) * 900_000L,
                                        open = close - 25.0,
                                        high = close + 50.0,
                                        low = close - 75.0,
                                        close = close,
                                        volume = 1_000.0,
                                    )
                                }.toPersistentList()),
                                isLoading = false,
                            ),
                            onBackClick = {},
                            onIntent = {},
                        )
                    }
                }
            }
            val deadline = SystemClock.uptimeMillis() + 10_000
            while (
                runCatching { pointCoordinates().isNotEmpty() }.getOrDefault(false).not() &&
                SystemClock.uptimeMillis() < deadline
            ) {
                SystemClock.sleep(100)
            }
            assertTrue(pointCoordinates().isNotEmpty())
            capture("market-detail-full-screen-dark")
            SystemClock.sleep(8_000)
        }
    }

    @Test
    fun visualMatrixAndPointerTransitions() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                activity = it
                it.setContent {
                    TradingTheme(darkTheme = fixture.value.dark) {
                        Surface(Modifier.fillMaxSize()) {
                            Column(Modifier.padding(top = 48.dp, start = 16.dp, end = 16.dp)) {
                                TradeMarketDetailChart(
                                    candles = fixture.value.state.chart.candles,
                                    timeframes = marketChartTimeframes,
                                    selectedTimeframe = ChartRange.ONE_DAY,
                                    isLoading = false,
                                    onTimeframeSelected = {},
                                    onExpandClick = {},
                                    chartType = fixture.value.type,
                                    direction = fixture.value.state.chartPerformanceDirection,
                                )
                            }
                        }
                    }
                }
            }
            listOf(false, true).forEach { dark ->
                ChartPerformanceDirection.entries.forEach { direction ->
                    setFixture(Fixture(dark, direction))
                    val prefix = "${direction.name.lowercase()}-${if (dark) "dark" else "light"}"
                    capture("$prefix-idle")
                    down(7, 0.2f)
                    assertTrue(
                        "Expected first pointer inspection, got ${interaction()}; " +
                            "chart=${chartView().width}x${chartView().height}, " +
                            "points=${pointCoordinates().size}, ready=${isInteractionReady()}",
                        interaction() is ChartInteraction.InspectingPoint,
                    )
                    capture("$prefix-inspect")
                    down(12, 0.7f)
                    assertTrue(interaction() is ChartInteraction.ComparingRange)
                    capture("$prefix-compare")
                    // Indices 2 -> 3 decrease; 1 -> 2 increase, independent of range direction.
                    moveToIndex(7, 2)
                    moveToIndex(12, 3)
                    capture("$prefix-negative-comparison")
                    moveToIndex(7, 1)
                    moveToIndex(12, 2)
                    capture("$prefix-positive-comparison")
                    moveToIndex(7, 2)
                    capture("$prefix-zero-comparison")
                    assertEquals(ChartInteraction.ComparingRange(2, 2), interaction())
                    moveToIndex(7, 5)
                    moveToIndex(12, 1)
                    assertEquals(ChartInteraction.ComparingRange(1, 5), interaction())
                    capture("$prefix-crossed")
                    up(12)
                    assertEquals(ChartInteraction.InspectingPoint(5), interaction())
                    up(7)
                    assertEquals(ChartInteraction.Idle, interaction())
                    capture("$prefix-restored")
                }
                setFixture(Fixture(dark, type = ChartType.CANDLESTICK))
                val prefix = "candles-${if (dark) "dark" else "light"}"
                capture("$prefix-idle")
                down(7, 0.25f)
                capture("$prefix-inspect")
                down(12, 0.75f)
                capture("$prefix-compare")
                cancel()
                assertEquals(ChartInteraction.Idle, interaction())
            }
            setFixture(Fixture())
            down(7, 0.2f)
            down(12, 0.8f)
            val originalView = chartView()
            val originalSelection = interaction()
            instrumentation.runOnMainSync { fixture.value = fixture.value.copy(dark = true) }
            settle()
            assertSame(originalView, chartView())
            assertEquals(originalSelection, interaction())
            capture("theme-change-active")
            move(7, -0.4f)
            move(12, 1.4f)
            assertEquals(ChartInteraction.ComparingRange(0, 6), interaction())
            capture("outside-bounds")
            instrumentation.runOnMainSync {
                fixture.value = fixture.value.copy(direction = ChartPerformanceDirection.NEGATIVE)
            }
            settle()
            assertEquals(ChartInteraction.Idle, interaction())
            capture("dataset-replaced")
            cancel()
        }
    }

    private fun setFixture(value: Fixture) {
        instrumentation.runOnMainSync { fixture.value = value }
        settle()
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (!isInteractionReady() && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(100)
        }
        assertTrue(
            "Chart overlay must be visible before injecting touch events",
            isInteractionReady(),
        )
    }

    private fun isInteractionReady(): Boolean {
        if (pointCoordinates().isEmpty()) return false
        val view = chartView()
        var overlayVisible = false
        instrumentation.runOnMainSync {
            val field = MarketChartView::class.java.getDeclaredField("overlay")
                .apply { isAccessible = true }
            val overlay = field.get(view) as View
            overlayVisible = overlay.isShown
        }
        return overlayVisible
    }

    private fun chartView(): MarketChartView {
        var result: MarketChartView? = null
        instrumentation.runOnMainSync {
            fun find(view: View) {
                if (view is MarketChartView) result = view
                if (view is ViewGroup) for (index in 0 until view.childCount) find(
                    view.getChildAt(
                        index
                    )
                )
            }
            find(activity.window.decorView)
        }
        return checkNotNull(result)
    }

    // Inspect the native boundary without introducing test-only APIs into production code.
    private fun interaction(): ChartInteraction {
        var result: ChartInteraction = ChartInteraction.Idle
        val view = chartView()
        instrumentation.runOnMainSync {
            val field = MarketChartView::class.java.getDeclaredField("interactionState")
                .apply { isAccessible = true }
            result = (field.get(view) as ChartInteractionState).interaction
        }
        return result
    }

    private fun pointCoordinates(): List<android.graphics.PointF> {
        val view = chartView()
        var result = emptyList<android.graphics.PointF>()
        instrumentation.runOnMainSync {
            val field =
                MarketChartView::class.java.getDeclaredField("points").apply { isAccessible = true }
            @Suppress("UNCHECKED_CAST")
            result = field.get(view) as List<android.graphics.PointF>
        }
        return result
    }

    private fun moveToIndex(id: Int, index: Int) {
        val view = chartView()
        move(id, pointCoordinates()[index].x / view.width)
    }

    private fun location(fraction: Float): Pair<Float, Float> {
        val view = chartView()
        return (view.width * fraction) to (view.height * 0.5f)
    }

    private fun down(id: Int, fraction: Float) {
        pointers[id] = location(fraction)
        if (pointers.size == 1) downTime = SystemClock.uptimeMillis()
        inject(
            if (pointers.size == 1) MotionEvent.ACTION_DOWN else
                MotionEvent.ACTION_POINTER_DOWN or (pointers.keys.indexOf(id) shl 8)
        )
        if (pointers.size == 1) {
            SystemClock.sleep(android.view.ViewConfiguration.getLongPressTimeout().toLong() + 100L)
            instrumentation.waitForIdleSync()
        }
    }

    private fun move(id: Int, fraction: Float) {
        pointers[id] = location(fraction)
        inject(MotionEvent.ACTION_MOVE)
    }

    private fun up(id: Int) {
        inject(
            if (pointers.size == 1) MotionEvent.ACTION_UP else
                MotionEvent.ACTION_POINTER_UP or (pointers.keys.indexOf(id) shl 8)
        )
        pointers.remove(id)
    }

    private fun cancel() {
        inject(MotionEvent.ACTION_CANCEL)
        pointers.clear()
    }

    private fun inject(action: Int) {
        val properties = pointers.keys.map { id ->
            MotionEvent.PointerProperties()
                .apply { this.id = id; toolType = MotionEvent.TOOL_TYPE_FINGER }
        }.toTypedArray()
        val coords = pointers.values.map { (px, py) ->
            MotionEvent.PointerCoords().apply { x = px; y = py; pressure = 1f; size = 0.1f }
        }.toTypedArray()
        val event = MotionEvent.obtain(
            downTime, SystemClock.uptimeMillis(), action,
            pointers.size, properties, coords, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0
        )
        val view = chartView()
        var handled = false
        instrumentation.runOnMainSync { handled = view.dispatchTouchEvent(event) }
        assertTrue(
            "Chart view must dispatch the gesture to its overlay",
            handled,
        )
        event.recycle()
        settle()
    }

    private fun settle() {
        instrumentation.waitForIdleSync()
        SystemClock.sleep(350)
    }

    private fun capture(name: String) {
        val target = File(activity.getExternalFilesDir(null), "chart-matrix/$name.png")
        target.parentFile?.mkdirs()
        val bitmap = Bitmap.createBitmap(
            activity.window.decorView.width,
            activity.window.decorView.height,
            Bitmap.Config.ARGB_8888
        )
        val copied = CountDownLatch(1)
        var result = PixelCopy.ERROR_UNKNOWN
        PixelCopy.request(activity.window, bitmap, { status ->
            result = status
            copied.countDown()
        }, Handler(Looper.getMainLooper()))
        assertTrue(copied.await(5, TimeUnit.SECONDS))
        assertEquals(PixelCopy.SUCCESS, result)
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    private data class Fixture(
        val dark: Boolean = false,
        val direction: ChartPerformanceDirection = ChartPerformanceDirection.POSITIVE,
        val type: ChartType = ChartType.AREA,
    ) {
        val state: TradeMarketsDetailState
            get() = TradeMarketsDetailState(
                chart = MarketChartUiModel(candles = listOf(
                    100.0, 105.0, 115.0, 108.0, 108.0, 112.0,
                    when (direction) {
                        ChartPerformanceDirection.POSITIVE -> 120.0
                        ChartPerformanceDirection.NEGATIVE -> 90.0
                        ChartPerformanceDirection.NEUTRAL -> 100.0
                    }
                ).mapIndexed { index, price ->
                    CandleUiModel(
                        1735689600000L + index * 86400000L,
                        price + if (index % 2 == 0) 2 else -2, price + 4, price - 4, price, 1000.0
                    )
                }.toPersistentList())
            )
    }
}
