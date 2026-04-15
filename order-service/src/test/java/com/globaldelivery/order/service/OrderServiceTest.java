package com.globaldelivery.order.service;

import com.globaldelivery.order.domain.Order;
import com.globaldelivery.order.domain.OrderStatus;
import com.globaldelivery.order.dto.*;
import com.globaldelivery.order.exception.*;
import com.globaldelivery.order.kafka.events.OrderCancelledEvent;
import com.globaldelivery.order.kafka.events.OrderCreatedEvent;
import com.globaldelivery.order.kafka.producer.OrderEventProducer;
import com.globaldelivery.order.repository.OrderRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService — Tests Unitaires")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventProducer eventProducer;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private OrderService orderService;

    // ── Données de test réutilisables ──
    private UUID orderId;
    private UUID clientId;
    private Order pendingOrder;
    private CreateOrderRequest createRequest;
    private CancelOrderRequest cancelRequest;

    @BeforeEach
    void setUp() {
        orderId  = UUID.randomUUID();
        clientId = UUID.randomUUID();

        pendingOrder = Order.builder()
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

        cancelRequest = CancelOrderRequest.builder()
                .reason("J'ai changé d'avis")
                .build();
    }

    // ════════════════════════════════════════
    // createOrder()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("createOrder()")
    class CreateOrderTests {

        @Test
        @DisplayName("Doit créer une commande avec statut PENDING")
        void shouldCreateOrderWithPendingStatus() {
            when(orderRepository.save(any(Order.class)))
                    .thenReturn(pendingOrder);

            OrderResponse response = orderService.createOrder(createRequest);

            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.getClientId()).isEqualTo(clientId);
            assertThat(response.getPickupAddress()).isEqualTo("Plateau, Abidjan");
            assertThat(response.getAmount()).isEqualByComparingTo("2500.00");
        }

        @Test
        @DisplayName("Doit publier un OrderCreatedEvent via ApplicationEventPublisher")
        void shouldPublishOrderCreatedEvent() {
            when(orderRepository.save(any(Order.class)))
                    .thenReturn(pendingOrder);

            orderService.createOrder(createRequest);

            // Le service publie via Spring; le @TransactionalEventListener se charge du Kafka
            verify(applicationEventPublisher, times(1))
                    .publishEvent(any(OrderCreatedEvent.class));
        }

        @Test
        @DisplayName("Doit sauvegarder la commande en base")
        void shouldSaveOrderToRepository() {
            when(orderRepository.save(any(Order.class)))
                    .thenReturn(pendingOrder);

            orderService.createOrder(createRequest);

            verify(orderRepository, times(1)).save(any(Order.class));
        }

        @Test
        @DisplayName("Ne doit pas publier Kafka si la sauvegarde échoue")
        void shouldNotPublishEventIfSaveFails() {
            when(orderRepository.save(any(Order.class)))
                    .thenThrow(new RuntimeException("DB connection failed"));

            assertThatThrownBy(() -> orderService.createOrder(createRequest))
                    .isInstanceOf(RuntimeException.class);

            // Kafka ne doit pas être appelé
            verifyNoInteractions(eventProducer);
        }
    }

    // ════════════════════════════════════════
    // cancelOrder()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("cancelOrder()")
    class CancelOrderTests {

        @Test
        @DisplayName("Doit annuler une commande PENDING")
        void shouldCancelPendingOrder() {
            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));
            when(orderRepository.save(any(Order.class)))
                    .thenReturn(pendingOrder);

            OrderResponse response = orderService.cancelOrder(
                    orderId, clientId, cancelRequest);

            assertThat(response).isNotNull();
            verify(orderRepository, times(1)).save(any(Order.class));
            verify(applicationEventPublisher, times(1))
                    .publishEvent(any(OrderCancelledEvent.class));
        }

        @Test
        @DisplayName("Doit annuler une commande ASSIGNED")
        void shouldCancelAssignedOrder() {
            pendingOrder.setStatus(OrderStatus.ASSIGNED);

            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));
            when(orderRepository.save(any(Order.class)))
                    .thenReturn(pendingOrder);

            assertThatNoException().isThrownBy(() ->
                    orderService.cancelOrder(orderId, clientId, cancelRequest));
        }

        @Test
        @DisplayName("Doit lever OrderNotFoundException si commande inexistante")
        void shouldThrowNotFoundIfOrderDoesNotExist() {
            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    orderService.cancelOrder(orderId, clientId, cancelRequest))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessageContaining(orderId.toString());

            verifyNoInteractions(eventProducer);
        }

        @Test
        @DisplayName("Doit lever OrderCancellationException si statut PICKED_UP")
        void shouldThrowIfOrderIsPickedUp() {
            pendingOrder.setStatus(OrderStatus.PICKED_UP);

            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));

            assertThatThrownBy(() ->
                    orderService.cancelOrder(orderId, clientId, cancelRequest))
                    .isInstanceOf(OrderCancellationException.class)
                    .hasMessageContaining("PICKED_UP");

            verifyNoInteractions(eventProducer);
        }

        @Test
        @DisplayName("Doit lever OrderCancellationException si statut DELIVERED")
        void shouldThrowIfOrderIsDelivered() {
            pendingOrder.setStatus(OrderStatus.DELIVERED);

            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));

            assertThatThrownBy(() ->
                    orderService.cancelOrder(orderId, clientId, cancelRequest))
                    .isInstanceOf(OrderCancellationException.class);

            verifyNoInteractions(eventProducer);
        }

        @Test
        @DisplayName("Doit lever OrderNotFoundException si client différent")
        void shouldThrowIfClientIdDoesNotMatch() {
            UUID wrongClientId = UUID.randomUUID();

            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));

            assertThatThrownBy(() ->
                    orderService.cancelOrder(orderId, wrongClientId, cancelRequest))
                    .isInstanceOf(OrderNotFoundException.class);

            verifyNoInteractions(eventProducer);
        }
    }

    // ════════════════════════════════════════
    // getOrder()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("getOrder()")
    class GetOrderTests {

        @Test
        @DisplayName("Doit retourner la commande si elle existe")
        void shouldReturnOrderIfExists() {
            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.of(pendingOrder));

            OrderResponse response = orderService.getOrderById(orderId);

            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(orderId);
            assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        @DisplayName("Doit lever OrderNotFoundException si inexistante")
        void shouldThrowIfOrderNotFound() {
            when(orderRepository.findById(orderId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.getOrderById(orderId))
                    .isInstanceOf(OrderNotFoundException.class)
                    .hasMessageContaining(orderId.toString());
        }
    }

    // ════════════════════════════════════════
    // getClientHistory()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("getClientHistory()")
    class GetClientHistoryTests {

        @Test
        @DisplayName("Doit retourner l'historique du client")
        void shouldReturnClientHistory() {
            Order secondOrder = Order.builder()
                    .id(UUID.randomUUID())
                    .clientId(clientId)
                    .status(OrderStatus.DELIVERED)
                    .pickupAddress("Marcory, Abidjan")
                    .dropoffAddress("Yopougon, Abidjan")
                    .amount(new BigDecimal("1500.00"))
                    .currency("XOF")
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();

            when(orderRepository.findByClientIdOrderByCreatedAtDesc(clientId))
                    .thenReturn(List.of(pendingOrder, secondOrder));

            List<OrderResponse> history = orderService.getClientHistory(clientId);

            assertThat(history).hasSize(2);
            assertThat(history.get(0).getClientId()).isEqualTo(clientId);
            assertThat(history.get(1).getStatus()).isEqualTo(OrderStatus.DELIVERED);
        }

        @Test
        @DisplayName("Doit retourner liste vide si aucune commande")
        void shouldReturnEmptyListIfNoOrders() {
            when(orderRepository.findByClientIdOrderByCreatedAtDesc(clientId))
                    .thenReturn(Collections.emptyList());

            List<OrderResponse> history = orderService.getClientHistory(clientId);

            assertThat(history).isEmpty();
        }
    }
}