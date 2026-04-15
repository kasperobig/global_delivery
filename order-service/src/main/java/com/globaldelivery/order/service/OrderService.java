package com.globaldelivery.order.service;

import com.globaldelivery.order.domain.Order;
import com.globaldelivery.order.domain.OrderStatus;
import com.globaldelivery.order.dto.CancelOrderRequest;
import com.globaldelivery.order.dto.CreateOrderRequest;
import com.globaldelivery.order.dto.OrderResponse;
import com.globaldelivery.order.exception.OrderCancellationException;
import com.globaldelivery.order.exception.OrderNotFoundException;
import com.globaldelivery.order.kafka.events.OrderCancelledEvent;
import com.globaldelivery.order.kafka.events.OrderCreatedEvent;
import com.globaldelivery.order.kafka.producer.OrderEventProducer;
import com.globaldelivery.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderEventProducer eventProducer;
    private final ApplicationEventPublisher applicationEventPublisher;

    //Créer une commande
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request){
        log.info("Creating order for clientId: {}", request.getClientId());

        if (request.getPickupAddress().equalsIgnoreCase(request.getDropoffAddress())) {
            throw new IllegalArgumentException("Pickup and dropoff addresses cannot be the same");
        }

        Order order = Order.builder()
                .clientId(request.getClientId())
                .pickupAddress(request.getPickupAddress())
                .dropoffAddress(request.getDropoffAddress())
                .pickupLat(request.getPickupLat())
                .pickupLng(request.getPickupLng())
                .dropoffLat(request.getDropoffLat())
                .dropoffLng(request.getDropoffLng())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .notes(request.getNotes())
                .status(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);
        log.info("Order created with id: {}", saved.getId());

        // Publier l'event Kafka APRÈS le commit pour éviter un event fantôme si le commit échoue
        applicationEventPublisher.publishEvent(OrderCreatedEvent.builder()
                .orderId(saved.getId())
                .clientId(saved.getClientId())
                .pickupAddress(saved.getPickupAddress())
                .dropoffAddress(saved.getDropoffAddress())
                .pickupLat(saved.getPickupLat())
                .pickupLng(saved.getPickupLng())
                .dropoffLat(saved.getDropoffLat())
                .dropoffLng(saved.getDropoffLng())
                .amount(saved.getAmount())
                .currency(saved.getCurrency())
                .createdAt(saved.getCreatedAt())
                .build());

        return toResponse(saved);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        eventProducer.publishOrderCreated(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCancelled(OrderCancelledEvent event) {
        eventProducer.publishOrderCancelled(event);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, UUID clientId, CancelOrderRequest request){
        log.info("Canceling order: for clientId: {}", clientId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Vérifie que c'est bien la commande du client
        if(!order.getClientId().equals(clientId)){
            throw new OrderNotFoundException(orderId);
        }

        // Vérifie que la commande est annulable
        if(!order.isCancellable()){
            throw new OrderCancellationException(orderId, order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());

        Order saved = orderRepository.save(order);
        log.info("Order cancelled: {}", saved.getId());

        // Publier l'event Kafka APRÈS le commit — même pattern que createOrder
        applicationEventPublisher.publishEvent(OrderCancelledEvent.builder()
                .orderId(saved.getId())
                .clientId(saved.getClientId())
                .reason(request.getReason())
                .cancelledAt(saved.getCancelledAt())
                .build());

        return toResponse(saved);
    }

    //Récupérer une commande
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId){
        return orderRepository.findById(orderId)
                .map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

    }

    //Historique client
    @Transactional(readOnly = true)
    public List<OrderResponse> getClientHistory(UUID clientId){
        return orderRepository
                .findByClientIdOrderByCreatedAtDesc(clientId)
                .stream()
                .map(this::toResponse)
                .toList();

    }

    //Toutes les commandes actives (Admin)
    @Transactional(readOnly = true)
    public List<OrderResponse> getActiveOrders(){
        return orderRepository.findByStatusIn(List.of(
                OrderStatus.PENDING,
                OrderStatus.ASSIGNED,
                OrderStatus.NOT_PICKED_UP,
                OrderStatus.PICKED_UP,
                OrderStatus.IN_TRANSIT

        ))
                .stream()
                .map(this::toResponse)
                .toList();
    }



    // ── Mapper Order → OrderResponse ──
    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .clientId(order.getClientId())
                .driverId(order.getDriverId())
                .pickupAddress(order.getPickupAddress())
                .dropoffAddress(order.getDropoffAddress())
                .pickupLat(order.getPickupLat())
                .pickupLng(order.getPickupLng())
                .dropoffLat(order.getDropoffLat())
                .dropoffLng(order.getDropoffLng())
                .status(order.getStatus())
                .amount(order.getAmount())
                .currency(order.getCurrency())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .cancelledAt(order.getCancelledAt())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }
}
