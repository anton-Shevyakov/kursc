package com.example.gamestore.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gamestore.dto.OrderItemRequest;
import com.example.gamestore.dto.OrderItemResponse;
import com.example.gamestore.dto.OrderRequest;
import com.example.gamestore.dto.OrderResponse;
import com.example.gamestore.model.Game;
import com.example.gamestore.model.Order;
import com.example.gamestore.model.OrderItem;
import com.example.gamestore.repository.GameRepository;
import com.example.gamestore.repository.OrderRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final GameRepository gameRepository;

    public OrderService(OrderRepository orderRepository, GameRepository gameRepository) {
        this.orderRepository = orderRepository;
        this.gameRepository = gameRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(int skip, int limit) {
        int page = skip / Math.max(limit, 1);
        PageRequest pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "id"));
        return orderRepository.findAll(pageable)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName());
        order.setCustomerEmail(request.customerEmail());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("new");

        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest itemRequest : request.items()) {
            Game game = gameRepository.findById(itemRequest.gameId())
                    .orElseThrow(() -> new EntityNotFoundException("Game %s not found".formatted(itemRequest.gameId())));

            if (Boolean.FALSE.equals(game.getIsActive()) || game.getStock() < itemRequest.quantity()) {
                throw new IllegalArgumentException("Game %s is not available in requested quantity".formatted(game.getId()));
            }

            game.setStock(game.getStock() - itemRequest.quantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setGame(game);
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(game.getPrice());
            items.add(orderItem);
        }

        order.setItems(items);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getGame().getId(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getCreatedAt(),
                order.getStatus(),
                itemResponses
        );
    }
}

