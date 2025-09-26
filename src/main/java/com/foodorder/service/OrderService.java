package com.foodorder.service;

import com.foodorder.dto.OrderDTO;
import com.foodorder.dto.OrderItemDTO;
import com.foodorder.entity.*;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.OrderItemRepository;
import com.foodorder.repository.UserRepository;
import com.foodorder.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final FoodRepository foodRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                       UserRepository userRepository, FoodRepository foodRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
        this.foodRepository = foodRepository;
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderDTO> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<OrderDTO> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(this::convertToDTO);
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        // Validate user exists
        User user = userRepository.findById(orderDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + orderDTO.getUserId()));

        // Create order entity
        Order order = new Order();
        order.setUser(user);
        order.setDeliveryAddress(orderDTO.getDeliveryAddress());
        order.setNotes(orderDTO.getNotes());
        order.setStatus(Order.OrderStatus.PENDING);

        // Calculate total amount and create order items
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO itemDTO : orderDTO.getOrderItems()) {
            Food food = foodRepository.findById(itemDTO.getFoodId())
                    .orElseThrow(() -> new RuntimeException("Food not found with ID: " + itemDTO.getFoodId()));

            if (!food.getAvailable()) {
                throw new RuntimeException("Food item is not available: " + food.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setFood(food);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setUnitPrice(food.getPrice());

            order.addOrderItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
        }

        order.setTotalAmount(totalAmount);
        order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(30)); // Default 30 min delivery

        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public Optional<OrderDTO> updateOrderStatus(Long id, Order.OrderStatus status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    Order updatedOrder = orderRepository.save(order);
                    return convertToDTO(updatedOrder);
                });
    }

    public Optional<OrderDTO> updateEstimatedDeliveryTime(Long id, LocalDateTime deliveryTime) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setEstimatedDeliveryTime(deliveryTime);
                    Order updatedOrder = orderRepository.save(order);
                    return convertToDTO(updatedOrder);
                });
    }

    public boolean cancelOrder(Long id) {
        return orderRepository.findById(id)
                .map(order -> {
                    if (order.getStatus() == Order.OrderStatus.PENDING ||
                        order.getStatus() == Order.OrderStatus.CONFIRMED) {
                        order.setStatus(Order.OrderStatus.CANCELLED);
                        orderRepository.save(order);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }

    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(Long id) {
        return orderRepository.existsById(id);
    }

    // Helper methods for conversion
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setOrderDate(order.getOrderDate());
        dto.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setNotes(order.getNotes());

        List<OrderItemDTO> orderItemDTOs = order.getOrderItems().stream()
                .map(this::convertOrderItemToDTO)
                .collect(Collectors.toList());
        dto.setOrderItems(orderItemDTOs);

        return dto;
    }

    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setFoodId(orderItem.getFood().getId());
        dto.setFoodName(orderItem.getFood().getName());
        dto.setQuantity(orderItem.getQuantity());
        dto.setUnitPrice(orderItem.getUnitPrice());
        return dto;
    }
}