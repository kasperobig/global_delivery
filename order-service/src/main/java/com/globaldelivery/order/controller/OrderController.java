package com.globaldelivery.order.controller;

import com.globaldelivery.order.dto.CancelOrderRequest;
import com.globaldelivery.order.dto.CreateOrderRequest;
import com.globaldelivery.order.dto.OrderResponse;
import com.globaldelivery.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Orders", description = "Gestion des commandes")
@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Créer une commande")
    @ApiResponse(responseCode = "201", description = "Commande créée avec succès")
    @ApiResponse(responseCode = "400", description = "Requête invalide")
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {

            log.info("POST /orders — clientId: {}", request.getClientId());
            OrderResponse orderResponse = orderService.createOrder(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);

        
    }

    @Operation(summary = "Récupérer une commande par ID")
    @ApiResponse(responseCode = "200", description = "Commande trouvée")
    @ApiResponse(responseCode = "404", description = "Commande introuvable")
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID orderId) {
        log.info("GET /orders/{orderId} — orderId: {}", orderId);
        OrderResponse orderResponse = orderService.getOrderById(orderId);
        return ResponseEntity.ok(orderResponse);
    }

    @Operation(summary = "Annuler une commande")
    @ApiResponse(responseCode = "200", description = "Commande annulée")
    @ApiResponse(responseCode = "400", description = "Annulation impossible")
    @ApiResponse(responseCode = "404", description = "Commande introuvable")
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID orderId, @RequestHeader("X-Client-Id") UUID clientId, @Valid @RequestBody CancelOrderRequest request) {
        log.info("PATCH /orders/{}/cancel — clientId: {}", orderId, clientId);
        OrderResponse response = orderService.cancelOrder(orderId, clientId, request);
        return ResponseEntity.ok(response);
    }


    @Operation(summary = "Historique des commandes d'un client")
    @ApiResponse(responseCode = "200", description = "Historique retourné")
    @GetMapping("/history")
    public ResponseEntity<List<OrderResponse>> getClientHistory(@RequestHeader("X-Client-Id") UUID clientId) {
        log.info("GET /orders/history — clientId: {}", clientId);
        List<OrderResponse> orderResponses = orderService.getClientHistory(clientId);
        return ResponseEntity.ok(orderResponses);
    }

    @Operation(summary = "Lister toutes les commandes actives (Admin)")
    @ApiResponse(responseCode = "200", description = "Liste des commandes actives")
    @GetMapping("/active")
    public ResponseEntity<List<OrderResponse>> getActiveOrders() {
        log.info("GET /orders/active");
        return ResponseEntity.ok(orderService.getActiveOrders());
    }


}
