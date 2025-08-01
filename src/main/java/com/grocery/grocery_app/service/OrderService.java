package com.grocery.grocery_app.service;

import com.grocery.grocery_app.dto.OrderDetailsDto;
import com.grocery.grocery_app.dto.OrderItemDto;
import com.grocery.grocery_app.exception.ResourceNotFoundException;
import com.grocery.grocery_app.model.Customer;
import com.grocery.grocery_app.model.Order;
// import com.grocery.grocery_app.model.OrderItem;
import com.grocery.grocery_app.repository.CustomerRepository;
import com.grocery.grocery_app.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public List<OrderDetailsDto> getCustomerOrderDetails(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        List<Order> orders = orderRepository.findByCustomer(customer);

        return orders.stream().map(order -> {
            OrderDetailsDto dto = new OrderDetailsDto();
            dto.setOrderId(order.getId());
            dto.setCustomerId(order.getCustomer().getId());
            dto.setCustomerName(order.getCustomer().getFullName());
            dto.setOrderDate(order.getOrderDate());
            dto.setTotalAmount(order.getTotalAmount());
            dto.setItems(order.getOrderItems().stream().map(item -> {
                OrderItemDto itemDto = new OrderItemDto();
                itemDto.setProductId(item.getProduct().getId());
                itemDto.setProductName(item.getProduct().getProductName());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setPriceAtOrder(item.getPriceAtOrder());
                return itemDto;
            }).collect(Collectors.toList()));
            return dto;
        }).collect(Collectors.toList());
    }
    // Add methods for creating orders if needed later (e.g., placeOrder, addToCart)
}