package com.upper.trading.presentation.features.trade.detail.markets.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.PixelCopy
import android.view.View
import android.view.ViewConfiguration
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.ImageView
import com.tradingview.lightweightcharts.api.chart.models.color.IntColor
import com.tradingview.lightweightcharts.api.chart.models.color.surface.SolidColor
import com.tradingview.lightweightcharts.api.interfaces.SeriesApi
import com.tradingview.lightweightcharts.api.options.models.*
import com.tradingview.lightweightcharts.api.series.enums.LineType
import com.tradingview.lightweightcharts.api.series.enums.LineWidth
import com.tradingview.lightweightcharts.api.series.enums.PriceScaleMode
import com.tradingview.lightweightcharts.api.series.models.AreaData
import com.tradingview.lightweightcharts.api.series.models.CandlestickData
import com.tradingview.lightweightcharts.api.series.models.Time
import com.tradingview.lightweightcharts.api.series.models.PriceScaleId
import com.tradingview.lightweightcharts.api.series.models.PriceFormat
import com.tradingview.lightweightcharts.view.ChartsView
import com.upper.trading.presentation.features.trade.detail.markets.CandleUiModel
import com.upper.trading.presentation.features.trade.detail.markets.ChartRange
import com.upper.trading.presentation.features.trade.detail.markets.ChartScale
import com.upper.trading.presentation.features.trade.detail.markets.ChartType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class ChartPalette(
    val surface: Int,
    val text: Int,
    val outline: Int,
    val chart: Int,
    val bullish: Int,
    val bearish: Int,
)

internal data class ChartPriceAxisLabel(val text: String, val yPx: Float)
internal data class ChartTimeAxisLabel(val text: String, val xPx: Float)

/** Uses wrapper coordinate conversions, never card dimensions, for financial geometry. */
internal class MarketChartView(
    context: Context,
    initialSymbol: String,
    private val interactionState: ChartInteractionState,
    private val pricePrecision: Int = 2,
    private val overview: Boolean = true,
    private val onPriceAxisLabelsChanged: (List<ChartPriceAxisLabel>) -> Unit = {},
    private val onTimeAxisLabelsChanged: (List<ChartTimeAxisLabel>) -> Unit = {},
    private val onRendererReady: () -> Unit = {},
) : FrameLayout(context) {
    private var symbol = initialSymbol
    private val chart = ChartsView(context)
    private val scrollSnapshot = ImageView(context)
    private val overlay = SelectionOverlay(context)
    private var area: SeriesApi? = null
    private var candle: SeriesApi? = null
    private var source: List<CandleUiModel> = emptyList()
    private var type = ChartType.AREA
    private var scale = ChartScale.LINEAR
    private var range = ChartRange.ONE_DAY
    private var palette: ChartPalette? = null
    private var generation = 0
    private var disposed = false
    private val density = resources.displayMetrics.density
    private var points: List<PointF> = emptyList()
    private var baseCandleData: List<CandlestickData> = emptyList()
    private val linePath = Path()
    private val areaPath = Path()
    private var plotWidth = 0f
    private var plotHeight = 0f
    private var plotLeft = 0f
    private var priceAxisLabels: List<PriceAxisLabel> = emptyList()
    private var appliedSelectionKey: Any? = null
    private var appliedAreaSelectionKey: String? = null
    private var priceAxisReady = false
    private var timeAxisReady = false
    private var rendererReady = false
    private var coordinateCandidate: List<PointF>? = null
    private var geometryDeadline = 0L
    private var readyRequestGeneration = -1
    private var parentScrollInProgress = false
    private var snapshotBitmap: Bitmap? = null
    private var snapshotKey: SnapshotKey? = null
    private var capturingSnapshot = false
    private var snapshotRequestToken = 0

    private data class SnapshotKey(
        val symbol: String,
        val viewId: Int,
        val type: ChartType,
        val range: ChartRange,
        val generation: Int,
        val width: Int,
        val height: Int,
    )

    private fun currentSnapshotKey(generation: Int = this.generation): SnapshotKey = SnapshotKey(
        symbol = symbol,
        viewId = System.identityHashCode(this),
        type = type,
        range = range,
        generation = generation,
        width = width,
        height = height,
    )

    private data class PriceAxisLabel(val text: String, val y: Float)

    init {
        if (overview) chart.visibility = View.INVISIBLE
        addView(chart, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        scrollSnapshot.scaleType = ImageView.ScaleType.FIT_XY
        scrollSnapshot.visibility = View.GONE
        addView(scrollSnapshot, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        if (overview) {
            overlay.visibility = View.INVISIBLE
            addView(overlay, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        }
        chart.api.applyOptions(
            ChartOptions(
                layout = LayoutOptions(
                    attributionLogo = false,
                    fontFamily = "Roboto, sans-serif",
                    fontSize = 11,
                ),
                grid = GridOptions(
                    vertLines = GridLineOptions(visible = false),
                    horzLines = GridLineOptions(visible = false),
                ),
                rightPriceScale = PriceScaleOptions(
                    visible = false, borderVisible = false, minimumWidth = 0,
                    scaleMargins = PriceScaleMargins(top = 0.10f, bottom = 0.10f)
                ),
                leftPriceScale = PriceScaleOptions(
                    visible = false, borderVisible = false, ticksVisible = false,
                    minimumWidth = 0,
                    scaleMargins = PriceScaleMargins(top = 0.10f, bottom = 0.10f),
                ),
                timeScale = TimeScaleOptions(
                    visible = false, borderVisible = false, ticksVisible = false,
                    secondsVisible = false,
                    rightOffset = 0f,
                    rightOffsetPixels = 0f,
                    fixLeftEdge = false,
                    fixRightEdge = false,
                    tickMarkMaxCharacterLength = 6,
                ),
                handleScale = HandleScaleOptions(
                    mouseWheel = !overview, pinch = !overview,
                    axisPressedMouseMove = AxisPressedMouseMoveOptions(
                        time = !overview, price = !overview
                    ),
                    axisDoubleClickReset = AxisDoubleClickOptions(
                        time = !overview, price = !overview
                    )
                ),
                handleScroll = HandleScrollOptions(
                    !overview, !overview, !overview, !overview
                ),
                crosshair = CrosshairOptions(
                    vertLine = CrosshairLineOptions(visible = false, labelVisible = false),
                    horzLine = CrosshairLineOptions(visible = false, labelVisible = false)
                ),
            )
        )
        chart.api.addAreaSeries(
            AreaSeriesOptions(
                lineWidth = LineWidth.TWO, lineType = LineType.SIMPLE,
                priceScaleId = PriceScaleId.LEFT,
                priceFormat = PriceFormat.priceFormatBuiltIn(PriceFormat.Type.PRICE, 2, 0.01f),
                crosshairMarkerVisible = false, lastValueVisible = false, priceLineVisible = false,
            )
        ) {
            area = it
            updateSeries()
        }
        chart.api.addCandlestickSeries(
            CandlestickSeriesOptions(
                visible = false,
                priceScaleId = PriceScaleId.LEFT,
                priceFormat = PriceFormat.priceFormatBuiltIn(PriceFormat.Type.PRICE, 2, 0.01f),
                borderVisible = false,
                lastValueVisible = false,
                priceLineVisible = false,
            )
        ) {
            candle = it
            updateSeries()
        }
        chart.api.timeScale.subscribeSizeChange { refreshCoordinates() }
    }

    fun render(
        data: List<CandleUiModel>,
        chartType: ChartType,
        chartScale: ChartScale,
        chartRange: ChartRange,
        colors: ChartPalette,
    ) {
        val dataChanged = source != data
        val geometryChanged = dataChanged || type != chartType || scale != chartScale || range != chartRange
        val colorsChanged = palette != colors
        source = data
        type = chartType
        scale = chartScale
        range = chartRange
        palette = colors
        if (geometryChanged) {
            coordinateCandidate = null
            geometryDeadline = android.os.SystemClock.uptimeMillis() + 2000L
            interactionState.clear()
            snapshotRequestToken++
            rendererReady = false
            scrollSnapshot.visibility = View.GONE
            scrollSnapshot.setImageDrawable(null)
            snapshotBitmap = null
            snapshotKey = null
            points = emptyList()
            priceAxisLabels = emptyList()
            priceAxisReady = false
            timeAxisReady = false
            onTimeAxisLabelsChanged(emptyList())
            if (overview) chart.visibility = View.INVISIBLE
            if (overview) overlay.visibility = View.INVISIBLE
            generation++
            chart.api.applyOptions(
                ChartOptions(
                    leftPriceScale = PriceScaleOptions(
                        visible = false,
                        mode = chartScale.toPriceScaleMode(),
                        autoScale = true,
                        scaleMargins = PriceScaleMargins(top = 0.10f, bottom = 0.10f),
                    ),
                    timeScale = TimeScaleOptions(
                        visible = false,
                        timeVisible = data.size > 1 &&
                            data.last().timestampMillis - data.first().timestampMillis <= 6L * 86_400_000L &&
                            data[1].timestampMillis - data[0].timestampMillis < 86_400_000L,
                        secondsVisible = false,
                        tickMarkMaxCharacterLength = 6,
                        fixLeftEdge = false,
                        fixRightEdge = false,
                        rightOffset = 0f,
                        rightOffsetPixels = 0f,
                    )
                )
            )
            updateSeries()
            appliedSelectionKey = null
        } else if (colorsChanged) {
            snapshotRequestToken++
            scrollSnapshot.visibility = View.GONE
            scrollSnapshot.setImageDrawable(null)
            snapshotBitmap = null
            snapshotKey = null
            if (rendererReady) chart.visibility = View.VISIBLE
            applyPalette()
        }
        if (geometryChanged || colorsChanged) {
            applySelectionStyleIfNeeded()
            overlay.invalidate()
            postOnAnimation { captureSnapshotWhenIdle() }
        }
    }

    fun setSymbol(value: String) {
        if (symbol == value) return
        symbol = value
        generation++
        snapshotRequestToken++
        snapshotBitmap?.recycle()
        snapshotBitmap = null
        snapshotKey = null
        scrollSnapshot.setImageDrawable(null)
        scrollSnapshot.visibility = View.GONE
        chart.visibility = View.INVISIBLE
        overlay.visibility = View.INVISIBLE
        if (rendererReady) postOnAnimation { captureSnapshotWhenIdle() }
    }

    fun setParentScrollInProgress(inProgress: Boolean) {
        if (!overview || parentScrollInProgress == inProgress) return
        parentScrollInProgress = inProgress
        if (inProgress) {
            showScrollSnapshot()
        } else {
            hideScrollSnapshot()
        }
    }

    private fun showScrollSnapshot() {
        if (!rendererReady || chart.visibility != View.VISIBLE || width <= 0 || height <= 0) return
        val expectedKey = currentSnapshotKey()
        val bitmap = snapshotBitmap?.takeIf { snapshotKey == expectedKey } ?: return
        scrollSnapshot.setImageBitmap(bitmap)
        scrollSnapshot.visibility = View.VISIBLE
        chart.visibility = View.INVISIBLE
    }

    private fun captureSnapshotWhenIdle() {
        if (parentScrollInProgress || !rendererReady || chart.visibility != View.VISIBLE ||
            width <= 0 || height <= 0
        ) return
        snapshotRequestToken++
        if (type == ChartType.CANDLESTICK) {
            captureHardwareSnapshot(snapshotRequestToken)
            return
        }
        capturingSnapshot = true
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            draw(Canvas(bitmap))
        } finally {
            capturingSnapshot = false
        }
        snapshotBitmap?.recycle()
        snapshotBitmap = bitmap
        snapshotKey = currentSnapshotKey()
    }

    private fun captureHardwareSnapshot(token: Int) {
        var hostContext = context
        while (hostContext is ContextWrapper && hostContext !is Activity) {
            hostContext = hostContext.baseContext
        }
        val hostWindow = (hostContext as? Activity)?.window ?: return
        val location = IntArray(2)
        getLocationInWindow(location)
        val sourceRect = Rect(
            location[0],
            location[1],
            location[0] + width,
            location[1] + height,
        )
        val visibleBounds = Rect()
        if (!getLocalVisibleRect(visibleBounds) || visibleBounds != Rect(0, 0, width, height)) return
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val captureLocation = location.copyOf()
        val captureGeneration = generation
        val captureKey = currentSnapshotKey(captureGeneration)
        PixelCopy.request(
            hostWindow,
            sourceRect,
            bitmap,
            { result: Int ->
                getLocationInWindow(location)
                if (result != PixelCopy.SUCCESS || disposed ||
                    token != snapshotRequestToken || captureGeneration != generation ||
                    !location.contentEquals(captureLocation) || captureKey != currentSnapshotKey()
                ) {
                    bitmap.recycle()
                    return@request
                }
                snapshotBitmap = bitmap
                snapshotKey = captureKey
                if (parentScrollInProgress) showScrollSnapshot()
            },
            Handler(Looper.getMainLooper()),
        )
    }

    private fun hideScrollSnapshot() {
        scrollSnapshot.visibility = View.GONE
        if (rendererReady && !disposed) chart.visibility = View.VISIBLE
        if (snapshotBitmap == null || snapshotKey != currentSnapshotKey()) {
            postOnAnimation { captureSnapshotWhenIdle() }
        }
    }

    private fun ChartScale.toPriceScaleMode(): PriceScaleMode = when (this) {
        ChartScale.LINEAR -> PriceScaleMode.NORMAL
        ChartScale.LOGARITHMIC -> PriceScaleMode.LOGARITHMIC
    }

    private fun applyPalette() {
        val colors = palette ?: return
        chart.api.applyOptions(
            ChartOptions(
                layout = LayoutOptions(
                    background = SolidColor(colors.surface), textColor = IntColor(colors.text),
                    fontFamily = "Roboto, sans-serif",
                    fontSize = 11,
                )
            )
        )
        area?.applyOptions(
            AreaSeriesOptions(
                visible = type == ChartType.AREA,
                lineVisible = true,
                lineColor = IntColor(colors.chart),
                topColor = IntColor(withAlpha(colors.chart, 0f)),
                bottomColor = IntColor(withAlpha(colors.chart, 0f)),
            )
        )
        candle?.applyOptions(
            CandlestickSeriesOptions(
                visible = type == ChartType.CANDLESTICK,
                upColor = IntColor(colors.bullish), downColor = IntColor(colors.bearish),
                wickUpColor = IntColor(colors.bullish), wickDownColor = IntColor(colors.bearish),
            )
        )
    }

    private fun updateSeries() {
        if (area == null || candle == null || disposed) return
        applyPalette()
        val areaData = source.map {
            AreaData(
                time = Time.Utc(it.timestampMillis / 1000),
                value = it.close.toFloat()
            )
        }
        baseCandleData = source.map {
            CandlestickData(
                time = Time.Utc(it.timestampMillis / 1000), open = it.open.toFloat(),
                high = it.high.toFloat(), low = it.low.toFloat(), close = it.close.toFloat(),
            )
        }
        // Clear the inactive series as well as hiding it so stale candles cannot
        // appear underneath the native area overlay during an asynchronous switch.
        if (type == ChartType.AREA) {
            candle?.setData(emptyList<CandlestickData>())
            area?.setData(areaData)
        } else {
            area?.setData(emptyList<AreaData>())
            candle?.setData(baseCandleData)
        }
        appliedSelectionKey = null
        appliedAreaSelectionKey = null
        chart.api.timeScale.fitContent()
        // A data round trip followed by a frame lets the renderer settle its price scale.
        val renderGeneration = generation
        val renderType = type
        val afterDataApplied = {
            postOnAnimation {
                if (!disposed && generation == renderGeneration && type == renderType) {
                    val webView = chart.getChildAt(0) as? WebView
                    chart.visibility = View.INVISIBLE
                    webView?.postVisualStateCallback(renderGeneration.toLong(), object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            if (!disposed && generation == renderGeneration) refreshCoordinates()
                        }
                    })
                }
            }
        }
        if (renderType == ChartType.AREA) {
            area?.data(AreaData::class.java) { afterDataApplied() }
        } else {
            candle?.data(CandlestickData::class.java) { afterDataApplied() }
        }
    }

    private fun applySelectionStyleIfNeeded() {
        val selection = interactionState.interaction
        if (type == ChartType.AREA) {
            val key = if (selection is ChartInteraction.ComparingRange) "range" else "idle"
            if (key == appliedAreaSelectionKey) return
            appliedAreaSelectionKey = key
            val colors = palette ?: return
            area?.applyOptions(
                AreaSeriesOptions(
                    lineVisible = true,
                    lineColor = IntColor(
                        withAlpha(colors.chart, if (key == "range") 0.28f else 1f),
                    ),
                ),
            )
            return
        }
        if (type != ChartType.CANDLESTICK || source.isEmpty() || candle == null) return
        val key = when (selection) {
            ChartInteraction.Idle -> "idle"
            is ChartInteraction.InspectingPoint -> "point:${selection.index}"
            is ChartInteraction.ComparingRange -> "range:${selection.start}:${selection.end}"
        }
        if (key == appliedSelectionKey) return
        appliedSelectionKey = key
        val selected = when (selection) {
            ChartInteraction.Idle -> emptySet()
            is ChartInteraction.InspectingPoint -> setOf(selection.index)
            is ChartInteraction.ComparingRange -> (selection.start..selection.end).toSet()
        }
        val colors = palette ?: return
        if (selected.isEmpty()) {
            candle?.setData(baseCandleData)
            return
        }
        candle?.setData(source.mapIndexed { index, item ->
            val base = if (item.close >= item.open) colors.bullish else colors.bearish
            val color = withAlpha(base, if (selected.isEmpty() || index in selected) 1f else 0.30f)
            CandlestickData(
                time = Time.Utc(item.timestampMillis / 1000),
                open = item.open.toFloat(), high = item.high.toFloat(),
                low = item.low.toFloat(), close = item.close.toFloat(),
                color = IntColor(color),
                wickColor = IntColor(color),
                borderColor = IntColor(color),
            )
        })
    }

    private fun refreshCoordinates() {
        if (!overview) return
        val series = if (type == ChartType.AREA) area else candle
        if (series == null || source.isEmpty() || disposed) return
        if (geometryDeadline <= android.os.SystemClock.uptimeMillis()) {
            geometryDeadline = android.os.SystemClock.uptimeMillis() + 2000L
        }
        val token = ++generation
        val data = source
        chart.api.paneSize(0) { bounds ->
            if (token != generation || disposed) return@paneSize
            plotLeft = 0f
            val resolved = Array(data.size) { PointF(Float.NaN, Float.NaN) }
            var remaining = data.size * 2
            fun complete() {
                if (token != generation || disposed || --remaining != 0) return
                if (resolved.any { !it.x.isFinite() || !it.y.isFinite() }) return
                val previous = coordinateCandidate
                val stable = previous?.size == resolved.size && resolved.indices.all { index ->
                    kotlin.math.abs(previous[index].x - resolved[index].x) <= 1f &&
                        kotlin.math.abs(previous[index].y - resolved[index].y) <= 1f
                }
                coordinateCandidate = resolved.map { PointF(it.x, it.y) }
                if (!stable) {
                    if (android.os.SystemClock.uptimeMillis() < geometryDeadline) {
                        postOnAnimation { if (token == generation && !disposed) refreshCoordinates() }
                    } else {
                        // The WebView can keep returning slightly different coordinates while
                        // its price/time scales settle. Do not leave the whole chart hidden:
                        // the latest finite coordinates are still valid enough for rendering.
                    }
                    if (android.os.SystemClock.uptimeMillis() < geometryDeadline) return
                }
                plotWidth = bounds.width * density
                plotHeight = bounds.height * density
                points = resolved.toList()
                linePath.rewind()
                areaPath.rewind()
                points.forEachIndexed { index, point ->
                    if (index == 0) linePath.moveTo(point.x, point.y)
                    else linePath.lineTo(point.x, point.y)
                }
                if (points.isNotEmpty()) {
                    val first = points.first()
                    val latest = points.last()
                    areaPath.moveTo(first.x, first.y)
                    for (index in 1 until points.size) {
                        areaPath.lineTo(points[index].x, points[index].y)
                    }
                    areaPath.lineTo(latest.x, plotHeight)
                    areaPath.lineTo(first.x, plotHeight)
                    areaPath.close()
                }
                applySelectionStyleIfNeeded()
                overlay.invalidate()
                if (overview) {
                    refreshPriceAxis(series, token)
                    refreshTimeAxis(data, token)
                }
            }
            data.forEachIndexed { index, item ->
                chart.api.timeScale.timeToCoordinate(Time.Utc(item.timestampMillis / 1000)) { x ->
                    resolved[index].x = plotLeft + (x ?: Float.NaN) * density
                    complete()
                }
                series.priceToCoordinate(item.close.toFloat()) { y ->
                    resolved[index].y = (y ?: Float.NaN) * density
                    complete()
                }
            }
        }
    }

    private fun refreshPriceAxis(series: SeriesApi, token: Int) {
        chart.api.priceScale(PriceScaleId.LEFT).getVisibleRange { range ->
            if (token != generation || disposed) return@getVisibleRange
            if (range == null) {
                publishPriceAxisLabels(emptyList(), token)
                return@getVisibleRange
            }
            val step = (range.to - range.from) / 4f
            if (step <= 0f) {
                publishPriceAxisLabels(emptyList(), token)
                return@getVisibleRange
            }
            val values = (0..4).map { range.from + step * it }
            val labels = arrayOfNulls<PriceAxisLabel>(values.size)
            var remaining = values.size
            values.forEachIndexed { index, value ->
                series.priceToCoordinate(value) { coordinate ->
                    if (token != generation || disposed) return@priceToCoordinate
                    if (coordinate != null) {
                        labels[index] = PriceAxisLabel(
                            text = String.format(Locale.US, "%,.${pricePrecision.coerceIn(0, 8)}f", value),
                            y = coordinate * density,
                        )
                    }
                    remaining--
                    if (remaining == 0) {
                        priceAxisLabels = labels.filterNotNull()
                        publishPriceAxisLabels(
                            priceAxisLabels.map { ChartPriceAxisLabel(it.text, it.y) },
                            token,
                        )
                        overlay.invalidate()
                    }
                }
            }
        }
    }

    private fun refreshTimeAxis(data: List<CandleUiModel>, token: Int) {
        val samples = timeAxisSamples(data, range)
        if (samples.isEmpty()) {
            publishTimeAxisLabels(emptyList(), token)
            return
        }
        val labels = arrayOfNulls<ChartTimeAxisLabel>(samples.size)
        var remaining = samples.size
        samples.forEachIndexed { index, item ->
            chart.api.timeScale.timeToCoordinate(Time.Utc(item.timestampMillis / 1000)) { coordinate ->
                if (token != generation || disposed) return@timeToCoordinate
                if (coordinate != null) {
                    labels[index] = ChartTimeAxisLabel(
                        text = formatTimeAxisLabel(item.timestampMillis, range, index, samples),
                        xPx = coordinate * density,
                    )
                }
                remaining--
                if (remaining == 0) {
                    publishTimeAxisLabels(filterTimeAxisLabels(labels.filterNotNull()), token)
                }
            }
        }
    }

    private fun filterTimeAxisLabels(labels: List<ChartTimeAxisLabel>): List<ChartTimeAxisLabel> {
        if (labels.size < 2) return labels
        val minimumGap = 72f * density
        val filtered = ArrayList<ChartTimeAxisLabel>(labels.size)
        labels.forEach { label ->
            val previous = filtered.lastOrNull()
            if (previous == null || label.xPx - previous.xPx >= minimumGap) {
                filtered += label
            }
        }
        val last = labels.last()
        if (filtered.lastOrNull() != last &&
            filtered.lastOrNull()?.let { last.xPx - it.xPx < minimumGap } == true
        ) {
            filtered[filtered.lastIndex] = last
        } else if (filtered.lastOrNull() != last) {
            filtered += last
        }
        return filtered.distinctBy { it.xPx }
    }

    private fun timeAxisSamples(data: List<CandleUiModel>, range: ChartRange): List<CandleUiModel> {
        if (data.isEmpty()) return emptyList()
        if (range == ChartRange.FIVE_DAYS) {
            val dayFormatter = axisFormatter("yyyyMMdd")
            return data.groupBy { dayFormatter.format(Date(it.timestampMillis)) }
                .toSortedMap()
                .values
                .toList()
                .takeLast(5)
                .map { dayCandles: List<CandleUiModel> -> dayCandles.first() }
        }
        val count = when (range) {
            ChartRange.THREE_MONTHS -> 4
            else -> 5
        }.coerceAtMost(data.size)
        if (count == 1) return listOf(data.single())
        return (0 until count).map { index ->
            data[index * (data.lastIndex) / (count - 1)]
        }.distinctBy(CandleUiModel::timestampMillis)
    }

    private fun formatTimeAxisLabel(
        timestampMillis: Long,
        range: ChartRange,
        index: Int,
        samples: List<CandleUiModel>,
    ): String {
        val pattern = when (range) {
            ChartRange.ONE_DAY -> if (index == samples.lastIndex) "d" else "HH:mm"
            ChartRange.FIVE_DAYS -> "EEE"
            ChartRange.ONE_MONTH -> {
                val currentMonth = axisFormatter("MMM").format(Date(timestampMillis))
                val previousMonth = samples.getOrNull(index - 1)?.timestampMillis
                    ?.let { axisFormatter("MMM").format(Date(it)) }
                if (index == 0 || currentMonth != previousMonth) "MMM d" else "d"
            }
            ChartRange.THREE_MONTHS, ChartRange.YEAR_TO_DATE, ChartRange.ONE_YEAR -> "MMM"
            ChartRange.FIVE_YEARS, ChartRange.ALL -> "yyyy"
        }
        return axisFormatter(pattern).format(Date(timestampMillis))
    }

    private fun axisFormatter(pattern: String) = SimpleDateFormat(pattern, Locale.US)

    private fun publishPriceAxisLabels(labels: List<ChartPriceAxisLabel>, token: Int) {
        if (token != generation || disposed) return
        onPriceAxisLabelsChanged(labels)
        priceAxisReady = true
        publishRendererReadyIfComplete(token)
    }

    private fun publishTimeAxisLabels(labels: List<ChartTimeAxisLabel>, token: Int) {
        if (token != generation || disposed) return
        onTimeAxisLabelsChanged(labels)
        timeAxisReady = true
        publishRendererReadyIfComplete(token)
    }

    private fun publishRendererReadyIfComplete(token: Int) {
        if (token != generation || disposed || !priceAxisReady || !timeAxisReady) return
        if (readyRequestGeneration == token) return
        readyRequestGeneration = token
        val webView = chart.getChildAt(0) as? WebView ?: return
        // A data callback does not guarantee that Chromium has replaced its old frame.
        // Keep the renderer visible behind the existing loading UI while it settles.
        chart.visibility = View.INVISIBLE
        webView.postVisualStateCallback(token.toLong(), object : WebView.VisualStateCallback() {
            override fun onComplete(requestId: Long) {
                if (token != generation || disposed) return
                webView.invalidate()
                postOnAnimation {
                    if (token != generation || disposed) return@postOnAnimation
                    chart.visibility = View.VISIBLE
                    if (overview) overlay.visibility = View.VISIBLE
                    rendererReady = true
                    postOnAnimation { captureSnapshotWhenIdle() }
                    onRendererReady()
                }
            }
        })
    }

    fun release() {
        if (disposed) return
        disposed = true
        generation++
        snapshotRequestToken++
        chart.visibility = View.INVISIBLE
        overlay.visibility = View.INVISIBLE
        scrollSnapshot.setImageDrawable(null)
        scrollSnapshot.visibility = View.GONE
        interactionState.clear()
        snapshotBitmap?.recycle()
        snapshotBitmap = null
        snapshotKey = null
        chart.post { chart.api.remove() }
    }

    private inner class SelectionOverlay(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var cachedAreaGradient: LinearGradient? = null
        private var cachedAreaGradientHeight = Float.NaN
        private var cachedAreaGradientColor: Int? = null
        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
        private var downX = 0f
        private var downY = 0f
        private var firstPointerId = -1
        private var gestureActive = false
        private var gestureLocked = false
        private var selectionStyleActive = false
        private var pendingLongPress: Runnable? = null

        private fun areaGradient(color: Int, height: Float): LinearGradient {
            val cached = cachedAreaGradient
            if (
                cached != null &&
                cachedAreaGradientHeight == height &&
                cachedAreaGradientColor == color
            ) {
                return cached
            }

            return LinearGradient(
                0f,
                0f,
                0f,
                height,
                withAlpha(color, 0.24f),
                withAlpha(color, 0.01f),
                Shader.TileMode.CLAMP,
            ).also { gradient ->
                cachedAreaGradient = gradient
                cachedAreaGradientHeight = height
                cachedAreaGradientColor = color
            }
        }

        private fun cancelPendingInspection() {
            pendingLongPress?.let(::removeCallbacks)
            pendingLongPress = null
        }

        private fun updateAnchor(index: Int) {
            interactionState.anchorFraction = ((points[index].x - plotLeft) / plotWidth)
                .coerceIn(0f, 1f)
        }

        private fun updateSelection(event: MotionEvent, liftedPointer: Int = -1) {
            interactionState.update(
                (0 until event.pointerCount).filter { it != liftedPointer }.map { pointer ->
                    val x = event.getX(pointer).coerceIn(plotLeft, plotLeft + plotWidth)
                    event.getPointerId(pointer) to points.indices.minBy { index ->
                        kotlin.math.abs(points[index].x - x)
                    }
                }, points.size,
            )
            if (selectionStyleActive) applySelectionStyleIfNeeded()
            val selected = interactionState.interaction
            if (selected is ChartInteraction.InspectingPoint) {
                updateAnchor(selected.index)
            }
            invalidate()
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (points.isEmpty()) return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    // Selection is resolved by the nearest data X coordinate. The finger does
                    // not need to land on the rendered stroke (or on the exact plot Y range).
                    // This keeps inspection usable on the sparse/lower part of the chart card.
                    downX = event.x
                    downY = event.y
                    firstPointerId = event.getPointerId(0)
                    gestureActive = true
                    gestureLocked = false
                    selectionStyleActive = false
                    parent.requestDisallowInterceptTouchEvent(false)
                    cancelPendingInspection()
                    interactionState.update(
                        listOf(firstPointerId to points.indices.minBy { index ->
                            kotlin.math.abs(points[index].x - downX)
                        }), points.size,
                    )
                    val selected = interactionState.interaction
                    if (selected is ChartInteraction.InspectingPoint) {
                        updateAnchor(selected.index)
                    }
                    val longPress = Runnable {
                        if (firstPointerId != -1 && gestureActive) {
                            gestureLocked = true
                            selectionStyleActive = true
                            applySelectionStyleIfNeeded()
                            parent.requestDisallowInterceptTouchEvent(true)
                        }
                    }
                    pendingLongPress = longPress
                    postDelayed(longPress, ViewConfiguration.getLongPressTimeout().toLong())
                    invalidate()
                }

                MotionEvent.ACTION_POINTER_DOWN -> {
                    cancelPendingInspection()
                    gestureActive = true
                    gestureLocked = true
                    selectionStyleActive = true
                    parent.requestDisallowInterceptTouchEvent(true)
                    updateSelection(event)
                }

                MotionEvent.ACTION_MOVE -> {
                    val movedPastSlop = kotlin.math.abs(event.y - downY) > touchSlop ||
                        kotlin.math.abs(event.x - downX) > touchSlop
                    if (gestureActive && !gestureLocked && movedPastSlop &&
                        kotlin.math.abs(event.y - downY) > kotlin.math.abs(event.x - downX)
                    ) {
                        // Let the vertical parent scroll; inspection is cancelled for this touch.
                        cancelPendingInspection()
                        gestureActive = false
                        interactionState.clear()
                        if (selectionStyleActive) applySelectionStyleIfNeeded()
                        selectionStyleActive = false
                        postInvalidateOnAnimation()
                        parent.requestDisallowInterceptTouchEvent(false)
                    } else if (gestureActive && !gestureLocked && movedPastSlop &&
                        kotlin.math.abs(event.x - downX) > kotlin.math.abs(event.y - downY) * 1.5f
                    ) {
                        cancelPendingInspection()
                        gestureLocked = true
                        selectionStyleActive = true
                        parent.requestDisallowInterceptTouchEvent(true)
                    } else if (gestureActive && gestureLocked && movedPastSlop) {
                        // A held chart gesture owns the stream until all pointers are released.
                        parent.requestDisallowInterceptTouchEvent(true)
                    }
                    if (gestureActive && gestureLocked) updateSelection(event)
                }

                MotionEvent.ACTION_POINTER_UP -> {
                    if (gestureActive) updateSelection(event, event.actionIndex)
                }

                MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> {
                    cancelPendingInspection()
                    firstPointerId = -1
                    gestureActive = false
                    gestureLocked = false
                    interactionState.clear()
                    if (selectionStyleActive) applySelectionStyleIfNeeded()
                    selectionStyleActive = false
                    parent.requestDisallowInterceptTouchEvent(false)
                    if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
                    invalidate()
                }
            }
            return true
        }

        override fun performClick(): Boolean = super.performClick()

        override fun onDraw(canvas: Canvas) {
            val colors = palette ?: return
            if (points.isEmpty()) return
            val interaction = interactionState.interaction
            canvas.save()
            canvas.clipRect(plotLeft, 0f, plotLeft + plotWidth, plotHeight)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f * density
            paint.strokeJoin = Paint.Join.ROUND
            paint.pathEffect = null
            paint.color = colors.chart
            if (type == ChartType.AREA) {
                paint.style = Paint.Style.FILL
                paint.shader = areaGradient(colors.chart, plotHeight)
                canvas.drawPath(areaPath, paint)
                paint.shader = null
                paint.style = Paint.Style.STROKE
                paint.color = colors.chart
                paint.strokeWidth = 2f * density
                if (capturingSnapshot) {
                    canvas.drawPath(linePath, paint)
                }
                if (interaction is ChartInteraction.ComparingRange) {
                    val left = points[interaction.start].x
                    val right = points[interaction.end].x
                    paint.style = Paint.Style.STROKE
                    paint.color = colors.chart
                    paint.strokeWidth = 2f * density
                    drawLineRegion(canvas, left, right)
                }
            }
            if (interaction == ChartInteraction.Idle) {
                val latest = points.last()
                paint.strokeWidth = density
                paint.color = withAlpha(colors.chart, 0.4f)
                var dashStart = plotLeft
                while (dashStart < plotLeft + plotWidth) {
                    canvas.drawLine(
                        dashStart,
                        latest.y,
                        minOf(dashStart + 4f * density, plotLeft + plotWidth),
                        latest.y,
                        paint
                    )
                    dashStart += 8f * density
                }
                if (type == ChartType.AREA) {
                    paint.style = Paint.Style.FILL
                    paint.color = colors.chart
                    canvas.drawCircle(latest.x, latest.y, 3.5f * density, paint)
                }
            } else {
                val indices = when (interaction) {
                    is ChartInteraction.InspectingPoint -> listOf(interaction.index)
                    is ChartInteraction.ComparingRange -> listOf(
                        interaction.start,
                        interaction.end
                    ).distinct()

                    ChartInteraction.Idle -> emptyList()
                }
                indices.forEach { index ->
                    val point = points[index]
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = density
                    paint.color = withAlpha(colors.outline, 0.6f)
                    canvas.drawLine(point.x, 0f, point.x, plotHeight, paint)
                    paint.style = Paint.Style.FILL
                    paint.color = colors.surface
                    canvas.drawCircle(point.x, point.y, 6f * density, paint)
                    paint.color = if (type == ChartType.CANDLESTICK) {
                        if (source[index].close >= source[index].open) colors.bullish else colors.bearish
                    } else if (interaction is ChartInteraction.InspectingPoint) {
                        val previous = source.getOrNull(index - 1)
                        when {
                            previous == null -> colors.outline
                            source[index].close > previous.close -> colors.bullish
                            source[index].close < previous.close -> colors.bearish
                            else -> colors.outline
                        }
                    } else colors.chart
                    canvas.drawCircle(point.x, point.y, 4f * density, paint)
                }
            }
            canvas.restore()
        }

        private fun drawLineRegion(canvas: Canvas, left: Float, right: Float) {
            canvas.save()
            canvas.clipRect(left, 0f, right, plotHeight)
            canvas.drawPath(linePath, paint)
            canvas.restore()
        }
    }
}

private fun withAlpha(color: Int, alpha: Float): Int =
    Color.argb((255 * alpha).toInt(), Color.red(color), Color.green(color), Color.blue(color))
