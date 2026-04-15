package com.globaldelivery.order.repository;

import com.globaldelivery.order.domain.Order;
import com.globaldelivery.order.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    // Toutes les commandes d'un client
    List<Order> findByClientIdOrderByCreatedAtDesc(UUID clientId);

    // Commandes d'un client par statut
    List<Order> findByClientIdAndStatus(UUID clientId, OrderStatus status);

    // Commandes assignées à un livreur
    List<Order> findByDriverIdAndStatus(UUID driverId, OrderStatus status);

    // Commandes actives()
    List<Order> findByStatusIn(List<OrderStatus> statuses);
}
