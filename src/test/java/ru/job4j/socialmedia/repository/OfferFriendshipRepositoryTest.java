package ru.job4j.socialmedia.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.job4j.socialmedia.entity.OfferFriendshipEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.job4j.socialmedia.entity.OfferFriendshipEntity.Status.PENDING;

@Testcontainers
@SpringBootTest
class OfferFriendshipRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17");

    @Autowired
    private OfferFriendshipRepository repository;

    @Test
    void whenSaveOfferFriendshipThenReturnStoredData() {
        var id = UUID.randomUUID();
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        var saved = repository.save(new OfferFriendshipEntity(
                id, fromUserId, toUserId, PENDING, now, now
        ));

        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getFromUserId()).isEqualTo(fromUserId);
        assertThat(saved.getToUserId()).isEqualTo(toUserId);
        assertThat(saved.getStatus()).isEqualTo(PENDING);
        assertThat(saved.getCreatedAt()).isEqualTo(now);
        assertThat(saved.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void whenFind2IncomingOfferFriendships() {
        var id1 = UUID.randomUUID();
        var fromUserId1 = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var id2 = UUID.randomUUID();
        var fromUserId2 = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new OfferFriendshipEntity(
                id1, fromUserId1, toUserId, PENDING, now, now));
        repository.save(new OfferFriendshipEntity(
                id2, fromUserId2, toUserId, PENDING, now, now));

        var list = repository.findIncomingOfferFriendships(toUserId);

        var expected1 = new OfferFriendshipEntity(
                id1, fromUserId1, toUserId, PENDING, now, now);
        var expected2 = new OfferFriendshipEntity(
                id2, fromUserId2, toUserId, PENDING, now, now);

        assertThat(list)
                .hasSize(2)
                .containsExactlyInAnyOrder(expected1, expected2);
    }

    @Test
    void whenFind2OutOfferFriendships() {
        var id1 = UUID.randomUUID();
        var fromUserId = UUID.randomUUID();
        var toUserId1 = UUID.randomUUID();
        var id2 = UUID.randomUUID();
        var toUserId2 = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new OfferFriendshipEntity(
                id1, fromUserId, toUserId1, PENDING, now, now));
        repository.save(new OfferFriendshipEntity(
                id2, fromUserId, toUserId2, PENDING, now, now));

        var list = repository.findOutgoingOfferFriendships(fromUserId);

        var expected1 = new OfferFriendshipEntity(
                id1, fromUserId, toUserId1, PENDING, now, now);
        var expected2 = new OfferFriendshipEntity(
                id2, fromUserId, toUserId2, PENDING, now, now);

        assertThat(list)
                .hasSize(2)
                .containsExactlyInAnyOrder(expected1, expected2);
    }

    @Test
    void whenSaveDuplicateOfferFriendshipThenThrowException() {
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new OfferFriendshipEntity(
                UUID.randomUUID(), fromUserId, toUserId, PENDING, now, now));

        var duplicate = new OfferFriendshipEntity(
                UUID.randomUUID(), fromUserId, toUserId, PENDING, now, now);

        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void whenSaveOfferFriendshipToSelfThenThrowException() {
        var userId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        var self = new OfferFriendshipEntity(
                UUID.randomUUID(), userId, userId, PENDING, now, now);

        assertThatThrownBy(() -> repository.saveAndFlush(self))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void whenUpdatePendingStatusThenStatusChanged() {
        var id = UUID.randomUUID();
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");
        repository.save(new OfferFriendshipEntity(
                id, fromUserId, toUserId, PENDING, now, now));

        var updatedAt = Instant.parse("2026-09-23T10:15:00Z");
        var updated = repository.updatePendingStatus(
                id, OfferFriendshipEntity.Status.ACCEPTED, updatedAt);

        assertThat(updated).isEqualTo(1);
        var stored = repository.findById(id).orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(OfferFriendshipEntity.Status.ACCEPTED);
        assertThat(stored.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void whenUpdatePendingStatusForNonPendingThenReturnZero() {
        var id = UUID.randomUUID();
        var fromUserId = UUID.randomUUID();
        var toUserId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");
        repository.save(new OfferFriendshipEntity(
                id, fromUserId, toUserId, OfferFriendshipEntity.Status.ACCEPTED, now, now));

        var updated = repository.updatePendingStatus(
                id, OfferFriendshipEntity.Status.REJECTED, Instant.now());

        assertThat(updated).isEqualTo(0);
    }
}