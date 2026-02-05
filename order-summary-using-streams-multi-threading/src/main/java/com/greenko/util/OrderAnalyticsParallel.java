package com.greenko.util;
 
import com.greenko.model.Order;
import com.greenko.model.OrderStatus;
 
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
 
public class OrderAnalyticsParallel {
 
    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);
 
    // Total revenue for DELIVERED orders 
    public Future<Double> getTotalRevenueForDeliveredOrdersAsync(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .mapToDouble(Order::getAmount)
                  .sum()
        );
    }
 
    // Revenue per city
    public Future<Map<String, Double>> getRevenuePerCityAsync(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)))
        );
    }
 
    // Top 3 categories by revenue
    public Future<Map<String, Double>> getTopCategoriesByRevenueAsync(List<Order> ords) {
        return executorService.submit(() -> 
        ords.stream()
                  .filter(ord -> ord.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
                  .entrySet()
                  .stream()
                  .sorted((ord1, ord2) -> Double.compare(ord2.getValue(), ord1.getValue()))
                  .limit(3)
                  .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new))
        );
    }
 
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        List<Order> orders = Arrays.asList(
            new Order("O1", "C1", "ELECTRONICS", 2100, "Hyderabad", OrderStatus.DELIVERED),
            new Order("O2", "C2", "MECHANICAL", 800, "Bangalore", OrderStatus.CANCELLED),
            new Order("O3", "C3", "ELECTRONICS", 2000, "Hyderabad", OrderStatus.DELIVERED),
            new Order("O4", "C4", "COMPUTERS", 6000, "Visakapatnam", OrderStatus.DELIVERED),
            new Order("O5", "C5", "COMPUTERS", 4000, "Hyderabad", OrderStatus.DELIVERED),
            new Order("O6", "C6", "BOOKS", 700, "Bangalore", OrderStatus.DELIVERED),
            new Order("O7", "C7", "IT", 1400, "Chennai", OrderStatus.DELIVERED)
        );
 
        OrderAnalyticsParallel analytics = new OrderAnalyticsParallel();
 
        Future<Double> totalRevenueFuture = analytics.getTotalRevenueForDeliveredOrdersAsync(orders);
        Future<Map<String, Double>> revenuePerCityFuture = analytics.getRevenuePerCityAsync(orders);
        Future<Map<String, Double>> topCategoriesFuture = analytics.getTopCategoriesByRevenueAsync(orders);
 
        double totalRevenue = totalRevenueFuture.get();
        Map<String, Double> revenuePerCity = revenuePerCityFuture.get();
        Map<String, Double> topCategories = topCategoriesFuture.get();
 
        
        System.out.println("Total Revenue for Delivered Orders: " + totalRevenue);
        System.out.println("Revenue Per City: " + revenuePerCity);
        System.out.println("Top Categories by Revenue: " + topCategories);
        executorService.shutdown();
    }
}