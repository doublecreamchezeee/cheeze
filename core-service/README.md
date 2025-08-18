# Core Service - Matching Engine & Orderbook Service

## OVERVIEW

This `README` provides a comprehensive implementation guide for building a core matching engine service for a
cryptocurrency exchange. This is the MVP version focusing on essential functionality with room for future enterprise
scaling.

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

## 2. System Architecture & Design

### 2.1 Order Data Model & Order Book Structure

#### Order Data Model

```
id - uuid: Unique identifier (UUID or long sequence).
symbol - string: Trading pair (e.g., BTC/USDT).
side - enum: BUY or SELL.
type - enum: LIMIT, MARKET (future: STOP, IOC).
price - double: Price per unit (nullable for market orders).
quantity - double: Total amount requested.
remainingQuantity - double: How much is left unfilled.
state - enum: Lifecycle state (NEW, PARTIAL_FILLED, FILLED, CANCELLED, REJECTED).
timestamp - instant: For time-priority ordering.
ownerId - uuid: User ID (for risk & balances later).
```

#### Order Book Data Structure

- Buy Side (Bids): Sorted descending by price → best price is max.
- Sell Side (Asks): Sorted ascending by price → best price is min.
- At each price level, orders are stored in a FIFO queue (time priority).

```
Order Book (BTC/USDT)
   ├── Buy Side (Bids)
   │    ├── 45,000 → [Order1, Order2, Order3]
   │    └── 44,999 → [Order4]
   │
   └── Sell Side (Asks)
        ├── 45,001 → [Order5, Order6]
        └── 45,002 → [Order7, Order8, Order9]
 
OrderBook
 ├── Bids: TreeMap<Double, Deque<Order>> (sorted descending)
 └── Asks: TreeMap<Double, Deque<Order>> (sorted ascending)
```

### 2.2 Matching Engine (Core Service)

In this service, we will focus on how to make an **Matching Engine Algorithm**

#### The matching fundamentals (price-time algorithm)

- When a new order being inserted to the order book
    - If the order is an **buy order (bid)** → The system will check if exists an **sell order (ask)** in the order book
      that has **a lower or equal price** than the "buy order" price.
    - If the order is an **sell order (ask)** → The system will check if exists an **buy order (bid)** in the order book
      that has **a higher or equal price** than the "ask order" price.

- The matching order follows these common rules
    1. **Price priority**
        - An order, which has a better price, will have the more priority of matching in the order book.
            + Ask Order: the higher price the better.
            + Bid Order: the lower price the better.
    2. **Time priority**:
        - If there are many orders at the same price, the order, which is inserted to the order book earlier, will have
          the more priority of matching in the order book.
    3. **Consistency in the Order Book**:
        - When an order is matched (or executed), you have to update the remaining quantity of that order.
        - When the quantity of an order reach 0, it must to be deleted from the order book.
        - After performing an actions, the order book's data has to be valid: none identical order's id, none
          zero-quanity orders, and the sort of price have to be accurate.

- Some events that changes the Order Book and its basic flow
    - New Order: Add an new bid/ask order in the order book.
        - Check that if any correspond orders can match with the new order, If exists, start the matching process. If
          there still remain the quantity of the correspond order, add the remaining into the order book.
    - Match/Execution Order: When an order is matched with the correspondence order, the order must be updated or
      deleted from the order book.
        - When an buy order and ask order match:
            - Match quantity = min(buy_qty, sell_qty)
            - Reduce the quantity in the both order
            - If there is an remain
              Nếu một bên còn dư, nó tiếp tục chờ khớp. Nếu hết thì xóa khỏi sổ.
    - Cancel Order: When user cancel an order, it must be deleted from the order book.
        - Identify the order in order book by `order_id`
        - Remove the order, then update the order book.
    - Modify Order: When user modified an order (mostly the price or quantity), the order must be sorted / updated from the order book.
        - Remove the current order, add an new order with a new price/quantity and resort and update again the order book.