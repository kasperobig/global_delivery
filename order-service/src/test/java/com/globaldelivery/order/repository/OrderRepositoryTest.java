package com.globaldelivery.order.repository;

import com.globaldelivery.order.domain.Order;
import com.globaldelivery.order.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("OrderRepository — Tests d'intégration JPA")
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    private UUID clientId;
    private UUID driverId;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        clientId  = UUID.randomUUID();
        driverId  = UUID.randomUUID();
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Order buildOrder(UUID cId, OrderStatus status) {
        return Order.builder()
                .clientId(cId)
                .pickupAddress("Plateau, Abidjan")
                .dropoffAddress("Cocody, Abidjan")
                .pickupLat(5.3197).pickupLng(-4.0166)
                .dropoffLat(5.3787).dropoffLng(-3.9676)
                .amount(new BigDecimal("2500.00"))
                .currency("XOF")
                .status(status)
                .build();
    }

    // ════════════════════════════════════════
    // findByClientIdOrderByCreatedAtDesc()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("findByClientIdOrderByCreatedAtDesc()")
    class FindByClientIdOrderByCreatedAtDescTests {

        @Test
        @DisplayName("Doit retourner toutes les commandes du client")
        void shouldReturnAllOrdersForClient() {
            orderRepository.save(buildOrder(clientId, OrderStatus.PENDING));
            orderRepository.save(buildOrder(clientId, OrderStatus.DELIVERED));
            orderRepository.save(buildOrder(UUID.randomUUID(), OrderStatus.PENDING)); // autre client

            List<Order> result = orderRepository.findByClientIdOrderByCreatedAtDesc(clientId);

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(o -> o.getClientId().equals(clientId));
        }

        @Test
        @DisplayName("Doit retourner une liste vide si le client n'a aucune commande")
        void shouldReturnEmptyListIfNoOrders() {
            List<Order> result = orderRepository.findByClientIdOrderByCreatedAtDesc(UUID.randomUUID());

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Doit retourner les commandes dans l'ordre décroissant de création")
        void shouldReturnOrdersSortedByCreatedAtDesc() {
            Order first = buildOrder(clientId, OrderStatus.PENDING);
            first.setCreatedAt(Instant.now().minusSeconds(60));
            orderRepository.save(first);

            Order second = buildOrder(clientId, OrderStatus.DELIVERED);
            second.setCreatedAt(Instant.now());
            orderRepository.save(second);

            List<Order> result = orderRepository
                    .findByClientIdOrderByCreatedAtDesc(clientId);

            assertThat(result.get(0).getId()).isEqualTo(second.getId());
            assertThat(result.get(1).getId()).isEqualTo(first.getId());
        }
    }

    // ════════════════════════════════════════
    // findByClientIdAndStatus()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("findByClientIdAndStatus()")
    class FindByClientIdAndStatusTests {

        @Test
        @DisplayName("Doit retourner uniquement les commandes du client avec le statut donné")
        void shouldReturnOrdersMatchingClientAndStatus() {
            orderRepository.save(buildOrder(clientId, OrderStatus.PENDING));
            orderRepository.save(buildOrder(clientId, OrderStatus.DELIVERED));
            orderRepository.save(buildOrder(clientId, OrderStatus.PENDING));

            List<Order> result = orderRepository.findByClientIdAndStatus(clientId, OrderStatus.PENDING);

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(o -> o.getStatus() == OrderStatus.PENDING);
        }

        @Test
        @DisplayName("Doit retourner une liste vide si aucun match")
        void shouldReturnEmptyIfNoMatch() {
            orderRepository.save(buildOrder(clientId, OrderStatus.DELIVERED));

            List<Order> result = orderRepository.findByClientIdAndStatus(clientId, OrderStatus.PENDING);

            assertThat(result).isEmpty();
        }
    }

    // ════════════════════════════════════════
    // findByDriverIdAndStatus()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("findByDriverIdAndStatus()")
    class FindByDriverIdAndStatusTests {

        @Test
        @DisplayName("Doit retourner les commandes assignées au livreur avec le statut donné")
        void shouldReturnOrdersForDriverAndStatus() {
            Order assigned = buildOrder(clientId, OrderStatus.ASSIGNED);
            assigned.setDriverId(driverId);
            orderRepository.save(assigned);

            Order other = buildOrder(clientId, OrderStatus.ASSIGNED);
            other.setDriverId(UUID.randomUUID()); // autre livreur
            orderRepository.save(other);

            List<Order> result = orderRepository.findByDriverIdAndStatus(driverId, OrderStatus.ASSIGNED);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getDriverId()).isEqualTo(driverId);
        }

        @Test
        @DisplayName("Doit retourner une liste vide si le livreur n'a aucune commande active")
        void shouldReturnEmptyIfDriverHasNoOrders() {
            List<Order> result = orderRepository.findByDriverIdAndStatus(UUID.randomUUID(), OrderStatus.ASSIGNED);

            assertThat(result).isEmpty();
        }
    }

    // ════════════════════════════════════════
    // findByStatusIn()
    // ════════════════════════════════════════

    @Nested
    @DisplayName("findByStatusIn()")
    class FindByStatusInTests {

        @Test
        @DisplayName("Doit retourner les commandes dont le statut est dans la liste")
        void shouldReturnOrdersWithMatchingStatuses() {
            orderRepository.save(buildOrder(clientId, OrderStatus.PENDING));
            orderRepository.save(buildOrder(clientId, OrderStatus.IN_TRANSIT));
            orderRepository.save(buildOrder(clientId, OrderStatus.DELIVERED));
            orderRepository.save(buildOrder(clientId, OrderStatus.CANCELLED));

            List<Order> result = orderRepository.findByStatusIn(
                    List.of(OrderStatus.PENDING, OrderStatus.IN_TRANSIT));

            assertThat(result).hasSize(2);
            assertThat(result).extracting(Order::getStatus)
                    .containsExactlyInAnyOrder(OrderStatus.PENDING, OrderStatus.IN_TRANSIT);
        }

        @Test
        @DisplayName("Doit retourner une liste vide si aucun statut ne correspond")
        void shouldReturnEmptyWhenNoStatusMatches() {
            orderRepository.save(buildOrder(clientId, OrderStatus.DELIVERED));

            List<Order> result = orderRepository.findByStatusIn(
                    List.of(OrderStatus.PENDING, OrderStatus.IN_TRANSIT));

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Doit retourner liste vide si liste de statuts vide")
        void shouldReturnEmptyWhenStatusListIsEmpty() {
            orderRepository.save(buildOrder(clientId, OrderStatus.PENDING));

            List<Order> result = orderRepository.findByStatusIn(
                    Collections.emptyList());

            assertThat(result).isEmpty();
        }
    }
}