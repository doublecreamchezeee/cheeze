# Core Service - Matching Engine & Orderbook Service
## OVERVIEW
This `README` provides a comprehensive implementation guide for building a core matching engine service for a 
cryptocurrency exchange. This is the MVP version focusing on essential functionality with room for future enterprise scaling.

## 1. System overview
### 1.1 Definition
- **Order Processing**: Accept, validate, and process incoming orders
- **Price-Time Priority Matching**: Match orders based on best price first, then time priority
- **Liquidity Management**: Maintain order book depth and spread
- **Trade Execution**: Execute matched trades and update balances
- **Market Data Generation**: Produce real-time market data feeds

### 1.2 Market Structure & Order Types
#### OrderTypes
- **Market Orders**: Execute immediately at the best available price
- **Limit Orders**: Execute only at specified price or better
- **Stop Orders**: Triggered when market reaches specified price (future enhancement)
- **IOC (Immediate or Cancel)**: Execute immediately, cancel remainder (future enhancement)
#### Market Participants:
- **Market Makers**: Provide liquidity by placing limit orders 
- **Market Takers**: Remove liquidity by executing against existing orders 
- **Retail Traders**: Individual investors trading smaller amounts 
- **Institutional Traders**: Large volume professional trading firms

## 2. Order Matching Engine Fundamentals
### 2.1 Order Book Structure & Mechanics
The order book is the fundamental data structure that maintains all active buy and sell orders for a trading pair.

#### Order Book Components
```
Order Book (BTC/USDT)
    ├── Buy Side (Bids) - Sorted by price DESC, then time ASC
    │   ├── Price Level 45,000 USDT → [Order1, Order2, Order3] (FIFO queue)
    │   ├── Price Level 44,999 USDT → [Order4, Order5]
    │   └── Price Level 44,998 USDT → [Order6]
    │
    └── Sell Side (Asks) - Sorted by price ASC, then time ASC
        ├── Price Level 45,001 USDT → [Order7, Order8]
        ├── Price Level 45,002 USDT → [Order9]
        └── Price Level 45,003 USDT → [Order10, Order11, Order12]
```
#### Price-Time Priority Algorithm
1. **Price Priority**: Better prices get execution preference
   - **Buy orders**: Higher prices execute first
   - **Sell orders**: Lower prices execute first

2. **Time Priority**: Within same price level, earlier orders execute first
3. **Pro-Rata**: Alternative algorithm where large orders get proportional fills (not implemented in core)

### 2.2 Order Lifecycle & State Management
#### Order State
- **NEW**: Order received and validated, ready for matching 
- **PARTIAL_FILLED**: Order partially executed, remainder stays in book 
- **FILLED**: Order completely executed 
- **CANCELLED**: Order cancelled by user or system 
- **REJECTED**: Order rejected due to validation failure 
- **EXPIRED**: Order expired due to time constraints (future enhancement)

```
Incoming Order → Validation → Risk Check → Matching → Settlement → Response

1. Order Reception: REST API receives order JSON
2. Format Validation: Check required fields, data types
3. Business Validation: Price limits, quantity limits, symbol validation
4. Risk Management: Balance check, position limits, rate limiting
5. Order Matching: Execute against opposite side of order book
6. Trade Settlement: Update user balances, record trades
7. Market Data: Publish order book updates and trade data
8. Response: Return order status and execution details to client
```

### 2.3 Matching Algorithm
Step by step Matching Process
```
1. Check Sell Side Order Book:
   - Best Ask: 45,001 USDT (no match - price too high)
   - If Market Order: match against 45,001 USDT
   - If Limit Order: add to buy side at 45,000 USDT

2. For Market Buy Order (1.5 BTC at market price):
   - Match 0.8 BTC @ 45,001 USDT (from Order7)
   - Match 0.5 BTC @ 45,002 USDT (from Order9)  
   - Match 0.2 BTC @ 45,003 USDT (partial fill of Order10)
   - Total: 1.5 BTC filled across multiple price levels

3. Trade Generation:
   - Trade 1: 0.8 BTC @ 45,001 USDT
   - Trade 2: 0.5 BTC @ 45,002 USDT
   - Trade 3: 0.2 BTC @ 45,003 USDT

4. Order Book Updates:
   - Remove fully filled orders (Order7, Order9)
   - Update partially filled orders (Order10: 0.8 BTC remaining)
   - Update price level volumes
```
## 3. System Architecture & Design
### 3.1 High-level System Architecture
![img.png](img.png)

### 3.2 Component Interaction Flow
#### Order Processing Flow
```
1. Client Request → Load Balancer → Order API Service
2. Order API → Order Validation Service (validate format & business rules)
3. Order Validation → Risk Management Service (check balances & limits)
4. Risk Management → Matching Engine Service (core matching logic)
5. Matching Engine → PostgreSQL (persist orders & trades)
6. Matching Engine → Market Data Publisher → Redis (publish updates)
7. Market Data Publisher → Market Data API → Client (real-time feeds)
8. Matching Engine → Order API → Client (order response)
```

#### Data Consistency Flow
```
1. All database operations within transactions
2. Order book state kept in-memory for performance
3. Periodic snapshots to database for recovery
4. Write-ahead logging for crash recovery
5. Idempotent operations for retry safety
```


