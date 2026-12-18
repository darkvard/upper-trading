# Market Detail: Domain and Data Guide

> This guide describes the current Android contract and deterministic mock generator. The generated values are internally consistent demo data, not live market data. Update this guide when the backend contract changes.

## 1. What does Market Detail show?

Market Detail brings together data with different meanings and time windows:

| Data group | Question it answers | Example |
|---|---|---|
| Instrument | Which product is open, and which units does it use? | `BTC_USDT`, base BTC, quote USDT |
| Quote and daily statistics | What is the latest price and the current daily range? | Last price, 24h change, high/low, volume |
| Price history | How did the price move over the selected range? | 1D, 5D, 1M, 1Y |
| Overview | Which size or activity metrics apply to this instrument? | Market cap, turnover, supply, shares |
| Order book | What resting buy and sell orders are available? | Bids, asks, spread |
| Recent trades | Which executions occurred most recently? | Time, price, quantity, taker side |

Changing the chart range changes its history and period performance. It does not change the meaning or time window of the quote, daily statistics, order book, or recent trades.

## 2. Response concepts

The current `MarketApi` market endpoints are:

| Endpoint | Purpose |
|---|---|
| `GET markets/tickers` | Lists instruments by category and search query |
| `GET markets/symbols/{symbol}/detail` | Returns quote, daily statistics, default history, and supported detail sections |
| `GET markets/symbols/{symbol}/candles` | Returns history for a requested range |
| `GET markets/symbols/{symbol}/orderbook` | Returns an order book snapshot |
| `GET markets/symbols/{symbol}/trades` | Returns recent executions |

### 2.1. Instrument identity and units

- **Symbol / instrument ID** identifies a specific product, such as `BTC_USDT`, `AAPL`, or `EUR_USD`.
- **Base asset** is the quantity being priced. For BTC/USDT, the base asset is BTC.
- **Quote asset** is the currency used to express the price. A price of `36,000 USDT` means one BTC is priced at 36,000 USDT.
- **Asset class** identifies Crypto, Stocks, Forex, Indices, or Commodities. It does not, by itself, determine which data sections the provider supports.
- **Price precision** controls displayed decimal places. **Tick size** is the minimum price increment. Quantity precision and quantity step apply to amounts; they are not interchangeable with price precision or tick size.
- **`can_trade`** describes whether this product can be traded by the app. **Capabilities** describe available data sections. An order book or trade history does not automatically enable order placement.

### 2.2. Quote and 24-hour statistics

- **Last price** is the latest price in the quote.
- **24h high / low** are the maximum and minimum eligible prices in the mock's 24-hour statistics window. For session-based markets, a backend must define whether this means a rolling 24 hours or a market session.
- **24h change** compares the current price with a daily reference. It is separate from the performance of the selected chart range.
- **Volume** is the traded base-asset quantity, such as BTC.
- **Turnover** is the traded value in quote currency, such as USDT.
- **Statistics window / updated at** identifies the measurement window and the time at which the statistics were produced.

Turnover cannot generally be derived as `last price × volume`: executions may occur at different prices.

### 2.3. Coverage, timestamps, and capabilities

The `coverage` object describes the returned history:

| Field | Meaning |
|---|---|
| `range`, `interval` | Requested time span and candle size |
| `requested_start/end` | Requested time boundaries |
| `actual_start/end` | Boundaries covered by returned data |
| `timezone`, `session_calendar` | Time zone and applicable trading calendar |
| `partial_first/last_bucket` | Whether the first or last candle is cut by a requested boundary |
| `preceding_observation` | Observation before the range, when available as comparison context |
| `aggregation_policy` | How observations are grouped into candles |
| `volume_semantics` | Meaning or availability of historical volume |

Capabilities identify data supported for an instrument, such as `CANDLES`, `VOLUME`, `ORDER_BOOK`, and `RECENT_TRADES`. A numeric zero, an empty value, and an unsupported section are distinct:

- `0` means a value exists and is zero.
- Blank or `null` means no usable value was returned.
- A missing capability means the source does not support that section for the instrument.
- A supported section with an empty list has no rows in this snapshot.

The current DTOs also use defaults such as empty strings, empty objects, and empty lists. The detail screen derives visible tabs from actual content: an order-book tab needs valid visible book rows, a trades tab needs trade rows, and Overview needs at least one displayable metric. Capability metadata alone does not create a tab.

The following is an abbreviated example of the current detail response shape. Omitted fields make this illustrative rather than a complete fixture:

```json
{
  "symbol": "BTC_USDT",
  "last_price": "36453.9",
  "change_24h_amount": "+1147.5",
  "change_24h_percent": "+3.25%",
  "high_24h": "36454.3",
  "low_24h": "34442.1",
  "volume_24h": "30390 BTC",
  "daily_base_volume": "30390",
  "daily_quote_volume": "1070000000",
  "capabilities": ["PRICE_QUOTE", "PRICE_CHANGE", "CANDLES", "ORDER_BOOK", "RECENT_TRADES", "VOLUME"],
  "market_stats": {
    "market_cap": "721790000000",
    "market_cap_currency": "USDT",
    "circulating_supply": "19800000",
    "maximum_supply": "21000000",
    "supply_unit": "BTC"
  },
  "candles": [
    {"timestamp": 1797264000, "open": "36380", "high": "36460", "low": "36320", "close": "36453.9", "volume": "12.4"}
  ],
  "order_book": {
    "symbol": "BTC_USDT",
    "venue": "UPPER_DEMO",
    "snapshot_at": "2026-12-14T16:15:00Z",
    "last_update_id": 1,
    "bids": [{"price": "36453.8", "quantity": "0.060"}],
    "asks": [{"price": "36454.0", "quantity": "0.065"}]
  },
  "recent_trades": []
}
```

Price and quantity values are decimal strings in the DTO. Candle `timestamp` is Unix time in seconds; the presentation candle model converts it to milliseconds. Order-book and statistics timestamps are ISO-8601 strings.

### 2.4. From response to displayed values

| Response data | DTO / domain model | Presentation result |
|---|---|---|
| `last_price`, `change_24h_*`, `high_24h`, `low_24h` | `MarketDetailDto` → `TradeMarketDetail` | Header values in `TradeMarketsDetailState` |
| `daily_base_volume`, `daily_quote_volume` | `MarketDetailDto` → `TradeMarketDetail` | Base-unit volume and quote-currency turnover |
| `market_stats.*` | `MarketStatsDto` → `TradeMarketStats` | Displayable metrics in `OverviewUiModel` |
| `candles[]`, `coverage` | `MarketCandleDto` → `TradeMarketCandle` | `CandleUiModel` values rendered by Area or Candlestick chart |
| `order_book` | `OrderBookSnapshotDto` → `TradeOrderBookSnapshot` | Validated rows, spread, and visible depth |
| `recent_trades[]` | `MarketTradeDto` → `TradeMarketTrade` | Execution rows in the Recent Trades tab |
| `capabilities[]` | Capability strings → `TradeMarketCapability` | Describes source support; actual row data determines whether a tab is visible |

## 3. OHLCV and mock normalization formulas

### 3.1. OHLCV meanings

| Symbol | Name | Meaning within one interval |
|---|---|---|
| O | Open | First eligible price observation in the bucket |
| H | High | Highest eligible price in the bucket |
| L | Low | Lowest eligible price in the bucket |
| C | Close | Last eligible price observation in the bucket |
| V | Volume | Sum of compatible quantities when the source provides them |

For executions `(priceᵢ, quantityᵢ)` in a bucket:

```text
O = price of the first execution by time
H = max(priceᵢ)
L = min(priceᵢ)
C = price of the last execution by time
V = Σ quantityᵢ
```

Validation invariants:

```text
H ≥ max(O, C)
L ≤ min(O, C)
H ≥ L
V ≥ 0, when V is present
```

Do not infer O/H/L from close-only data. When aggregating non-overlapping smaller candles:

```text
O = Open of the first smaller candle
H = maximum High across smaller candles
L = minimum Low across smaller candles
C = Close of the last smaller candle
V = sum of compatible Volume values, without double counting
```

Never average OHLC prices. An unfinished candle may continue changing until its interval closes.

### 3.2. Mock price and statistics formulas

The mock uses the Kotlin `MockMarketData` generator, dataset version `market-detail-v4-generated-v2`, with a fixed as-of time of `2026-12-14T16:15:00Z`. Each symbol has its own deterministic history. This is generated demo data, not a JSON fixture loaded at runtime and not a live feed.

The generator creates a price path around the configured latest price, using market-specific time scales and noise, synthetic quantities, symbol tick sizes, and a trading session for stocks. From each generated observation `(time, price, quantity)`, it derives:

```text
24h base volume    = Σ quantityᵢ within the 24-hour window
24h quote turnover = Σ (priceᵢ × quantityᵢ) within the same window
24h high           = max(priceᵢ) within the window
24h low            = min(priceᵢ) within the window
```

For a configured percentage change `p` (in percentage points) and final price `last`, the generator derives a reference price as:

```text
reference    = last / (1 + p/100)
changeAmount = last - reference
             = last × p / (100 + p)
```

This is a mock construction rule for keeping the configured last price and daily percentage coherent. A real provider must define its reference price, timestamp, and window policy.

Mock market capitalization is:

```text
MarketCap = LastPrice × CirculatingSupply     (crypto)
MarketCap = LastPrice × SharesOutstanding     (stocks)
```

The result uses the instrument's quote currency. Real data must use compatible units, timestamps, and sources; do not assume USDT equals USD without an FX conversion policy.

### 3.3. Supply metrics

```text
SupplyFraction   = CirculatingSupply / MaximumSupply
SupplyPercentage = SupplyFraction × 100
```

The domain uses `BigDecimal`. The ratio is unavailable when either value is missing or invalid, circulating supply is negative, maximum supply is not positive, or circulating supply exceeds maximum supply. Rounding belongs at display time; do not round the fraction before calculating the percentage.

`Total supply`, `circulating supply`, and `maximum supply` are different concepts. Do not assume total equals circulating, or that maximum minus circulating equals all unissued assets unless the source defines that meaning. Stocks use shares outstanding; Forex, indices, and commodities do not use crypto supply metrics.

### 3.4. Area and candlestick charts

- Area charts use each candle's `Close` value at its timestamp.
- Candlesticks use `Open`, `High`, `Low`, and `Close`. `CandleUiModel` also carries volume, but that does not mean the current chart renders volume bars.
- Candle direction follows `C - O`: rising, falling, or unchanged/doji.
- Body size: `abs(C - O)`.
- Upper wick: `H - max(O, C)`.
- Lower wick: `min(O, C) - L`.
- Total range: `H - L = body + upper wick + lower wick`.
- Current chart performance compares the first and last closes in the returned history: `delta = lastClose - firstClose`; `percent = delta / firstClose × 100` when the first close is positive.

The generated path combines multiple time scales and seeded noise, then pins its latest price and daily reference to the ticker. A realistic-looking line is still synthetic and does not prove that real executions occurred at those prices.

### 3.5. Order book and executions

An order book represents **resting orders**, not completed trades:

```text
Best bid = highest bid price
Best ask = lowest ask price
Spread   = Best ask - Best bid
Mid      = (Best ask + Best bid) / 2
Spread%  = Spread / Mid × 100
```

The domain sorts bids descending and asks ascending, selects the nearest visible levels, and lets the UI reverse the ask rows for presentation. A book is rejected when the instrument or timestamp is invalid, a price or quantity is invalid, a price is duplicated, or the book is crossed (`best ask < best bid`). A valid one-sided snapshot may be shown; spread is unavailable without both sides.

Visible depth uses only the displayed levels. A row's background fraction is its quantity divided by the largest displayed level quantity across both sides. Buy/sell fractions use the displayed bid and ask quantity totals. These values describe visible resting liquidity, not total market depth or execution volume.

Recent trades are executions with `price`, `quantity`, `executed_at`, and `taker_side`. If a trade's quote value is needed, calculate `price × quantity`. Do not substitute order-book amounts for executed quantities or double-count both sides of one execution.

## 4. Chart ranges and intervals in the current app

A range is the period to display; an interval is the size of each history bucket. The current `ChartRange` mapping is fixed:

| Range | Interval | Requested candle count |
|---|---:|---:|
| 1D | 15m | 96 |
| 5D | 1h | 120 |
| 1M | 1d | 30 |
| 3M | 1d | 90 |
| YTD | 1w | 50 |
| 1Y | 1w | 52 |
| 5Y | 1mo | 60 |
| All | 1mo | 132 |

YTD and All are not adaptive. The mock may return fewer candles when a bucket has no observation. `1mo` means one month; it is not `1m` (one minute). Linear/logarithmic scale changes the price-to-screen mapping, not raw prices or percentage formulas. The default scale is logarithmic from 1Y onward.

## 5. Why layouts differ by market and symbol

The UI must not assume every instrument has the same data. The generator assigns statistics, volume, order-book, and trade support by symbol profile. `hasOverview` and `visibleTabs` in `TradeMarketsDetailState` derive visible content from returned values.

| Current profile | Representative symbols | Overview data | Bottom tabs |
|---|---|---|---|
| Crypto with a valid maximum supply | BTC_USDT, XRP_USDT, SOL_USDT | Market cap, turnover, circulating supply, volume, maximum supply, and a valid ratio | Overview, Order Book, Recent Trades |
| Crypto without maximum supply | ETH_USDT, DOGE_USDT, DOT_USDT, ATOM_USDT | Market cap, turnover, circulating supply, and volume; no maximum-supply ratio | Overview, Order Book, Recent Trades |
| Crypto with inconsistent supply | ICP_USDT | Available metrics remain visible; the ratio is unavailable when circulating supply exceeds maximum supply | Overview, Order Book, Recent Trades |
| Stocks | AAPL, MSFT, NVDA, AMZN, TSLA, GOOGL | Market cap, turnover/volume, and shares outstanding; no crypto supply metrics | Overview, Order Book, Recent Trades |
| Forex quote-only | AUD_USD, EUR_USD, GBP_USD | No market statistics or volume in the current profile | No bottom tabs |
| Index quote-only | SPX, NDX, DAX | No Overview statistics in the current profile | No bottom tabs |
| Commodity quote-only | XAU_USD, XAG_USD, WTI, BRENT | No Overview statistics in the current profile | No bottom tabs |

Important details:

- `can_trade` is independent of market data support. The generator provides book/trades for stocks while setting stock `can_trade` to false.
- The generator has no current symbol with exactly one Overview metric. XMY has both circulating and maximum supply, so it is not a single-metric example.
- For ICP, the UI can show individual supply values while hiding the invalid ratio.
- Quote and chart data still exist for Forex, indices, and commodities. No bottom tabs means the current profiles do not provide the detail sections that create those tabs.
- These capabilities describe this demo provider, not universal rules for real markets. A production backend must define them by venue, product, and provider.

## 6. DTO, domain model, and UI state

### 6.1. Data flow

```text
HTTP or mock response
    ↓ deserialize
MarketDetailDto / MarketCandleDto / MarketStatsDto / OrderBookSnapshotDto / MarketTradeDto
    ↓ toDomain() mapping
TradeMarketDetail / TradeMarketCandle / TradeMarketStats / TradeOrderBookSnapshot / TradeMarketTrade
    ↓ ViewModel calculations and presentation mapping
TradeMarketsDetailState
    ↓ Compose rendering and chart adapter
```

### 6.2. Model glossary

| Model | Plain-language meaning |
|---|---|
| `MarketDetailDto` | The API response shape. Price and quantity fields are decimal strings to avoid losing precision during parsing. |
| `TradeMarketDetail` | Mapped domain data: quote, instrument metadata, capabilities, coverage, candles, book, and executions. |
| `TradeMarketCandle` | One raw domain candle with timestamp and OHLCV. |
| `TradeMarketStats` | Asset-size data such as market cap, supply, or shares outstanding. |
| `TradeOrderBookSnapshot` | An order-book snapshot at a specific time, containing bid and ask levels. |
| `TradeMarketTrade` | One completed execution with ID, price, quantity, time, and taker side. |
| `TradeMarketsDetailState` | The screen **UiState**: current values needed to render the screen, including quote, chart range/type, section data, and loading/error status. Derived `hasOverview`, `visibleTabs`, and `selectedTab` keep tab visibility and selection consistent. |
| `CandleUiModel` | A chart-ready candle. Timestamp is converted to milliseconds and OHLCV values to numbers at the presentation boundary. |
| `OverviewUiModel` | Display-ready Overview metrics, such as compact market-cap and supply strings; it is not an API contract. |
| `OrderBookEntryUiModel` | One formatted order-book row with side, stable identity, and displayed depth fraction. |
| `OrderBookSpreadUiModel` | Formatted absolute spread and percentage. |
| `VisibleDepthUiModel` | Bid/ask proportions of the visible order-book levels, not total market depth. |
| `MarketTradeUiModel` | One formatted Recent Trades row with time, price, amount, and side. |
| `ChartRange` | The selected time span plus its default interval and requested count. A range is not an interval. |
| `TradeMarketCapability` | The data sections supported for an instrument, such as candles, volume, order book, or recent trades. |
| `ChartInteractionState` | Temporary chart-touch state: idle, inspecting one point, or comparing two selected points. It is local interaction state, not market data. |

`UiState` answers “what can this screen render right now?” A DTO answers “which fields did the server send?” A domain model answers “what do those fields mean?” Keep formatted text, colors, and Compose visibility decisions out of the API response.
