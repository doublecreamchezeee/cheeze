package backend.util;

import backend.model.Order;
import backend.model.OrderSide;
import backend.model.OrderType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Utility class for order-related operations
 */
public final class OrderUtils {
    
    private OrderUtils() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Validate order matching and switch expressions
     */
    public static ValidationResult validateOrder(Order order) {
        // Java 21 enhanced pattern matching in switch expressions
        return switch (order.getType()) {
            case MARKET -> validateMarketOrder(order);
            case LIMIT -> validateLimitOrder(order);
            // Future order types can be added here
        };
    }
    
    /**
     * Validate market order
     */
    private static ValidationResult validateMarketOrder(Order order) {
        var errors = new java.util.ArrayList<String>();
        
        // Java 21: Using var for local variable type inference
        if (order.getQuantity() == null || order.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Market order quantity must be positive");
        }
        
        if (order.getSymbol() == null || order.getSymbol().isBlank()) {
            errors.add("Market order must have a valid symbol");
        }
        
        return errors.isEmpty() ? 
            ValidationResult.success() : 
            ValidationResult.failure(errors);
    }
    
    /**
     * Validate limit order
     */
    private static ValidationResult validateLimitOrder(Order order) {
        var errors = new java.util.ArrayList<String>();
        
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Limit order must have a positive price");
        }
        
        if (order.getQuantity() == null || order.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Limit order quantity must be positive");
        }
        
        if (order.getSymbol() == null || order.getSymbol().isBlank()) {
            errors.add("Limit order must have a valid symbol");
        }
        
        return errors.isEmpty() ? 
            ValidationResult.success() : 
            ValidationResult.failure(errors);
    }
    
    /**
     * Check if two orders can match
     */
    public static boolean canMatch(Order order1, Order order2) {
        // Ensure orders are for the same symbol
        if (!order1.getSymbol().equals(order2.getSymbol())) {
            return false;
        }
        
        // Java 21 pattern matching in switch
        return switch (order1.getSide()) {
            case BUY -> order2.getSide() == OrderSide.SELL && 
                       canBuyMatchSell(order1, order2);
            case SELL -> order2.getSide() == OrderSide.BUY && 
                        canSellMatchBuy(order1, order2);
        };
    }
    
    private static boolean canBuyMatchSell(Order buyOrder, Order sellOrder) {
        // Market orders can always match
        if (buyOrder.getType() == OrderType.MARKET || sellOrder.getType() == OrderType.MARKET) {
            return true;
        }
        
        // For limit orders, buy price must be >= sell price
        return buyOrder.getPrice().compareTo(sellOrder.getPrice()) >= 0;
    }
    
    private static boolean canSellMatchBuy(Order sellOrder, Order buyOrder) {
        return canBuyMatchSell(buyOrder, sellOrder);
    }
    
    /**
     * Calculate execution price 
     */
    public static BigDecimal calculateExecutionPrice(Order aggressiveOrder, Order passiveOrder) {
        // Java 21 switch expression with pattern matching
        return switch (aggressiveOrder.getType()) {
            case MARKET -> Optional.ofNullable(passiveOrder.getPrice())
                                 .orElse(BigDecimal.ZERO);
            case LIMIT -> switch (passiveOrder.getType()) {
                case MARKET -> aggressiveOrder.getPrice();
                case LIMIT -> passiveOrder.getPrice(); // Price-time priority
            };
        };
    }
    
    /**
     * Validation result record
     */
    public static sealed interface ValidationResult 
        permits ValidationResult.Success, ValidationResult.Failure {
        
        record Success() implements ValidationResult {
            public boolean isValid() { return true; }
        }
        
        record Failure(List<String> errors) implements ValidationResult {
            public boolean isValid() { return false; }
        }
        
        static ValidationResult success() {
            return new Success();
        }
        
        static ValidationResult failure(List<String> errors) {
            return new Failure(List.copyOf(errors));
        }
        
        boolean isValid();
    }
}
