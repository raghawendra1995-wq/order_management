package com.example.grocery.services;

import com.example.grocery.dto.OrderRequest;
import com.example.grocery.entities.Customer;
import com.example.grocery.entities.GroceryItem;
import com.example.grocery.entities.Order;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repositories.CustomerRepository;
import com.example.grocery.repositories.GroceryItemRepository;
import com.example.grocery.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final GroceryItemRepository groceryItemRepository;

    public OrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            GroceryItemRepository groceryItemRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.groceryItemRepository = groceryItemRepository;
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional
    public Order create(OrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        List<GroceryItem> items = resolveItems(request.groceryItemIds());
        LocalDateTime orderDate = request.orderDate() != null ? request.orderDate() : LocalDateTime.now();

        Order order = new Order();
        order.setCustomer(customer);
        order.setGroceryItems(new ArrayList<>(items));
        order.setOrderDate(orderDate);
        order.setTotalPrice(calculateTotal(items));
        return orderRepository.save(order);
    }

    @Transactional
    public Order update(Long id, OrderRequest request) {
        Order existing = findById(id);

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));

        List<GroceryItem> items = resolveItems(request.groceryItemIds());
        LocalDateTime orderDate = request.orderDate() != null ? request.orderDate() : existing.getOrderDate();

        existing.setCustomer(customer);
        existing.setGroceryItems(new ArrayList<>(items));
        existing.setOrderDate(orderDate);
        existing.setTotalPrice(calculateTotal(items));
        return orderRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }

    private List<GroceryItem> resolveItems(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Order must reference at least one grocery item");
        }
        List<GroceryItem> items = new ArrayList<>();
        for (Long itemId : ids) {
            GroceryItem item = groceryItemRepository.findById(itemId)
                    .orElseThrow(() -> new ResourceNotFoundException("Grocery item not found with id: " + itemId));
            items.add(item);
        }
        return items;
    }

    private static double calculateTotal(List<GroceryItem> items) {
        return items.stream()
                .mapToDouble(i -> i.getPrice() == null ? 0.0 : i.getPrice())
                .sum();
    }
}
