package com.globaldelivery.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.globaldelivery.order.domain.OrderStatus;
import com.globaldelivery.order.dto.CancelOrderRequest;
import com.globaldelivery.order.dto.CreateOrderRequest;
import com.globaldelivery.order.dto.OrderResponse;
import com.globaldelivery.order.exception.OrderCancellationException;
import com.globaldelivery.order.exception.OrderNotFoundException;
import com.globaldelivery.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@DisplayName("OrderController — Tests MockMvc")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private UUID orderId;
    private UUID clientId;
    private OrderResponse orderResponse;
    private CreateOrderRequest createRequest;

    @BeforeEach
    void setUp() {
        orderId  = UUID.randomUUID();
        clientId = UUID.randomUUID();

        orderResponse = OrderResponse.builder()
                .id(orderId)
                .clientId(clientId)
                .pickupAddress("Plateau, Abidjan")
                .dropoffAddress("Cocody, Abidjan")
                .pickupLat(5.3197)
                .pickupLng(-4.0166)
                .dropoffLat(5.3787)
                .dropoffLng(-3.9676)
                .amount(new BigDecimal("2500.00"))
                .currency("XOF")
                .status(OrderStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        createRequest = CreateOrderRequest.builder()
                .clientId(clientId)
                .pickupAddress("Plateau, Abidjan")
                .dropoffAddress("Cocody, Abidjan")
                .pickupLat(5.3197)
                .pickupLng(-4.0166)
                .dropoffLat(5.3787)
                .dropoffLng(-3.9676)
                .amount(new BigDecimal("2500.00"))
                .currency("XOF")
                .notes("Fragile")
                .build();
    }

    // ════════════════════════════════════════
    // POST /api/v1/orders
    // ════════════════════════════════════════

    @Nested
    @DisplayName("POST /api/v1/orders")
    class CreateOrderTests {

        @Test
        @DisplayName("Doit retourner 201 avec la commande créée")
        void shouldReturn201WhenOrderCreated() throws Exception {
            when(orderService.createOrder(any())).thenReturn(orderResponse);

            mockMvc.perform(post("/api/v1/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(orderId.toString()))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.clientId").value(clientId.toString()))
                    .andExpect(jsonPath("$.pickupAddress").value("Plateau, Abidjan"));
        }

        @Test
        @DisplayName("Doit retourner 400 si le body est invalide (clientId manquant)")
        void shouldReturn400WhenBodyIsInvalid() throws Exception {
            CreateOrderRequest invalid = CreateOrderRequest.builder()
                    .pickupAddress("Plateau, Abidjan")
                    .dropoffAddress("Cocody, Abidjan")
                    .pickupLat(5.3197).pickupLng(-4.0166)
                    .dropoffLat(5.3787).dropoffLng(-3.9676)
                    .amount(new BigDecimal("2500.00"))
                    .currency("XOF")
                    .build(); // clientId manquant

            mockMvc.perform(post("/api/v1/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.clientId").exists());
        }

        @Test
        @DisplayName("Doit retourner 400 si la devise a une mauvaise longueur")
        void shouldReturn400WhenCurrencyIsInvalid() throws Exception {
            CreateOrderRequest invalid = CreateOrderRequest.builder()
                    .clientId(clientId)
                    .pickupAddress("Plateau, Abidjan")
                    .dropoffAddress("Cocody, Abidjan")
                    .pickupLat(5.3197).pickupLng(-4.0166)
                    .dropoffLat(5.3787).dropoffLng(-3.9676)
                    .amount(new BigDecimal("2500.00"))
                    .currency("EUROS") // trop long
                    .build();

            mockMvc.perform(post("/api/v1/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.currency").exists());
        }
    }

    // ════════════════════════════════════════
    // GET /api/v1/orders/{orderId}
    // ════════════════════════════════════════

    @Nested
    @DisplayName("GET /api/v1/orders/{orderId}")
    class GetOrderByIdTests {

        @Test
        @DisplayName("Doit retourner 200 avec la commande")
        void shouldReturn200WithOrder() throws Exception {
            when(orderService.getOrderById(orderId)).thenReturn(orderResponse);

            mockMvc.perform(get("/api/v1/orders/{orderId}", orderId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(orderId.toString()))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }

        @Test
        @DisplayName("Doit retourner 404 si la commande est introuvable")
        void shouldReturn404WhenOrderNotFound() throws Exception {
            when(orderService.getOrderById(orderId))
                    .thenThrow(new OrderNotFoundException(orderId));

            mockMvc.perform(get("/api/v1/orders/{orderId}", orderId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
    }

    // ════════════════════════════════════════
    // PATCH /api/v1/orders/{orderId}/cancel
    // ════════════════════════════════════════

    @Nested
    @DisplayName("PATCH /api/v1/orders/{orderId}/cancel")
    class CancelOrderTests {

        @Test
        @DisplayName("Doit retourner 200 quand l'annulation réussit")
        void shouldReturn200WhenCancelled() throws Exception {
            OrderResponse cancelled = OrderResponse.builder()
                    .id(orderId).clientId(clientId)
                    .status(OrderStatus.CANCELLED)
                    .build();

            when(orderService.cancelOrder(eq(orderId), eq(clientId), any()))
                    .thenReturn(cancelled);

            CancelOrderRequest request = CancelOrderRequest.builder()
                    .reason("J'ai changé d'avis")
                    .build();

            mockMvc.perform(patch("/api/v1/orders/{orderId}/cancel", orderId)
                            .header("X-Client-Id", clientId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CANCELLED"));
        }

        @Test
        @DisplayName("Doit retourner 404 si la commande est introuvable")
        void shouldReturn404WhenOrderNotFound() throws Exception {
            when(orderService.cancelOrder(eq(orderId), eq(clientId), any()))
                    .thenThrow(new OrderNotFoundException(orderId));

            CancelOrderRequest request = CancelOrderRequest.builder()
                    .reason("J'ai changé d'avis")
                    .build();

            mockMvc.perform(patch("/api/v1/orders/{orderId}/cancel", orderId)
                            .header("X-Client-Id", clientId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Doit retourner 400 si la commande n'est plus annulable")
        void shouldReturn400WhenNotCancellable() throws Exception {
            when(orderService.cancelOrder(eq(orderId), eq(clientId), any()))
                    .thenThrow(new OrderCancellationException(orderId, OrderStatus.IN_TRANSIT));

            CancelOrderRequest request = CancelOrderRequest.builder()
                    .reason("Trop tard")
                    .build();

            mockMvc.perform(patch("/api/v1/orders/{orderId}/cancel", orderId)
                            .header("X-Client-Id", clientId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ════════════════════════════════════════
    // GET /api/v1/orders/history
    // ════════════════════════════════════════

    @Nested
    @DisplayName("GET /api/v1/orders/history")
    class GetClientHistoryTests {

        @Test
        @DisplayName("Doit retourner 200 avec la liste des commandes")
        void shouldReturn200WithHistory() throws Exception {
            when(orderService.getClientHistory(clientId)).thenReturn(List.of(orderResponse));

            mockMvc.perform(get("/api/v1/orders/history")
                            .header("X-Client-Id", clientId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].clientId").value(clientId.toString()));
        }

        @Test
        @DisplayName("Doit retourner 200 avec une liste vide si aucune commande")
        void shouldReturn200WithEmptyList() throws Exception {
            when(orderService.getClientHistory(clientId)).thenReturn(List.of());

            mockMvc.perform(get("/api/v1/orders/history")
                            .header("X-Client-Id", clientId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    // ════════════════════════════════════════
    // GET /api/v1/orders/active
    // ════════════════════════════════════════

    @Nested
    @DisplayName("GET /api/v1/orders/active")
    class GetActiveOrdersTests {

        @Test
        @DisplayName("Doit retourner 200 avec les commandes actives")
        void shouldReturn200WithActiveOrders() throws Exception {
            when(orderService.getActiveOrders()).thenReturn(List.of(orderResponse));

            mockMvc.perform(get("/api/v1/orders/active"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));
        }
    }
}