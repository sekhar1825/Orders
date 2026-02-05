package com.greenko.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

public class OrderAnalytics {

	public double getTotalRevenueForDeliveredOrders(List<Order> orders) {
		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED).mapToDouble(Order::getAmount)
				.sum();
	}

	public Map<String, Double> getRevenuePerCity(List<Order> orders) {
		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED) 																		
				.collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)));
	}

	public Map<String, Double> getTopCategoriesByRevenue(List<Order> orders) {
		return orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED)
				.collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
				.entrySet().stream().sorted((entry1, entry2) -> Double.compare(entry2.getValue(), entry1.getValue()))																																																																											
				.limit(3)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
	}

}
