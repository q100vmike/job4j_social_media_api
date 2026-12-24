package ru.job4j.socialmedia.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.job4j.socialmedia.entity.SubscriptionEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest
public class SubscriptionRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17");

    @Autowired
    private SubscriptionRepository repository;

    @Test
    void whenSaveSubscriptionThenReturnStoredData() {
        var id = UUID.randomUUID();
        var followerId = UUID.randomUUID();
        var followedId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        var saved = repository.save(new SubscriptionEntity(
                id, followerId, followedId, now
        ));

        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getFollowerId()).isEqualTo(followerId);
        assertThat(saved.getFollowedId()).isEqualTo(followedId);
        assertThat(saved.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void whenSaveSelfSubscriptionThenThrowException() {
        var followerId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        var self = new SubscriptionEntity(
                UUID.randomUUID(), followerId, followerId, now
        );

        assertThatThrownBy(() -> repository.saveAndFlush(self))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void whenFind2Subscriptions() {
        var id1 = UUID.randomUUID();
        var followerId = UUID.randomUUID();
        var followedId1 = UUID.randomUUID();
        var id2 = UUID.randomUUID();
        var followedId2 = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new SubscriptionEntity(
                id1, followerId, followedId1, now));
        repository.save(new SubscriptionEntity(
                id2, followerId, followedId2, now));

        var list = repository.findSubscriptions(followerId);

        var expected1 = new SubscriptionEntity(
                id1, followerId, followedId1, now);
        var expected2 = new SubscriptionEntity(
                id2, followerId, followedId2, now);

        assertThat(list)
                .hasSize(2)
                .containsExactlyInAnyOrder(expected1, expected2);
    }

    @Test
    void whenFind2Followers() {
        var id1 = UUID.randomUUID();
        var followerId1 = UUID.randomUUID();
        var followedId = UUID.randomUUID();
        var id2 = UUID.randomUUID();
        var followerId2 = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new SubscriptionEntity(
                id1, followerId1, followedId, now));
        repository.save(new SubscriptionEntity(
                id2, followerId2, followedId, now));

        var list = repository.findFollowers(followedId);

        var expected1 = new SubscriptionEntity(
                id1, followerId1, followedId, now);
        var expected2 = new SubscriptionEntity(
                id2, followerId2, followedId, now);

        assertThat(list)
                .hasSize(2)
                .containsExactlyInAnyOrder(expected1, expected2);
    }
}