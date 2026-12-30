package ru.job4j.socialmedia.e2e;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.job4j.socialmedia.entity.SubscriptionEntity;
import ru.job4j.socialmedia.repository.OfferFriendshipRepository;
import ru.job4j.socialmedia.repository.SubscriptionRepository;
import ru.job4j.socialmedia.service.FriendshipService;
import ru.job4j.socialmedia.service.OfferFriendshipRequest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@Testcontainers
@SpringBootTest
@ActiveProfiles("local")
class FriendshipServiceRollbackTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    FriendshipService friendshipService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    OfferFriendshipRepository offerFriendshipRepository;

    @MockitoSpyBean
    SubscriptionRepository subscriptionRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM offer_friendships");
        jdbcTemplate.update("DELETE FROM subscriptions");
    }

    @Test
    void whenSubscriptionSaveFailsThenBothOfferAndSubscriptionRolledBack() {
        var fromUserId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        var toUserId = UUID.fromString("22222222-2222-2222-2222-222222222222");

        // Подмена: запись подписки бросает RuntimeException ПОСЛЕ вставки заявки
        doThrow(new RuntimeException("boom"))
                .when(subscriptionRepository).save(any(SubscriptionEntity.class));

        var request = new OfferFriendshipRequest(fromUserId, toUserId);

        // Вызов через Spring-бин, в собственной транзакции сервиса
        assertThatThrownBy(() -> friendshipService.createOfferFriendship(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("boom");

        // Проверка ВНЕ транзакции — после отката
        var offerCount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM offer_friendships WHERE from_user_id = ? AND to_user_id = ?",
                Integer.class, fromUserId, toUserId
        );
        var subscriptionCount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM subscriptions WHERE follower_id = ? AND followed_id = ?",
                Integer.class, fromUserId, toUserId
        );

        assertThat(offerCount).isZero();
        assertThat(subscriptionCount).isZero();
    }
}