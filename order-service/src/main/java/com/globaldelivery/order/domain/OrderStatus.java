package com.globaldelivery.order.domain;

public enum OrderStatus {
    PENDING,        // commande créée, pas encore assignée
    ASSIGNED,       // livreur assigné, pas encore parti
    NOT_PICKED_UP,  // livreur en route vers pickup
    PICKED_UP,      // livreur a récupéré la commande
    IN_TRANSIT,     // en route vers le client
    DELIVERED,      // livré avec succès
    CANCELLED       // annulé par le client
}