package ru.job4j.socialmedia.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.job4j.socialmedia.entity.FriendshipEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@Testcontainers
@SpringBootTest
public class FriendshipRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17");

    @Autowired
    private FriendshipRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void whenSaveFriendshipThenReturnStoredData() {
        var id = UUID.randomUUID();
        var firstUserId = UUID.randomUUID();
        var secondUserId = UUID.randomUUID();
        var offerFriendshipId = insertOfferFriendship(firstUserId, secondUserId);
        var now = Instant.parse("2026-09-22T10:15:00Z");

        var entity = new FriendshipEntity(
                id, firstUserId, secondUserId, offerFriendshipId, now
        );
        var saved = repository.save(entity);

        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getFirstUserId()).isEqualTo(firstUserId);
        assertThat(saved.getSecondUserId()).isEqualTo(secondUserId);
        assertThat(saved.getOfferFriendshipId()).isEqualTo(offerFriendshipId);
        assertThat(saved.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void whenSaveFriendshipToSelfThenThrowException() {
        var userId = UUID.randomUUID();
        var otherId = UUID.randomUUID();
        var offerFriendshipId = insertOfferFriendship(userId, otherId);

        var entity = new FriendshipEntity(
                UUID.randomUUID(), userId, userId, offerFriendshipId,
                Instant.parse("2026-09-22T10:15:00Z")
        );

        assertThatThrownBy(() -> repository.saveAndFlush(entity))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void whenFind2FriendshipsThenReturn2Entities() {
        var firstUserId = UUID.randomUUID();
        var secondUserId1 = UUID.randomUUID();
        var secondUserId2 = UUID.randomUUID();

        var offerId1 = insertOfferFriendship(firstUserId, secondUserId1);
        var offerId2 = insertOfferFriendship(firstUserId, secondUserId2);

        var id1 = UUID.randomUUID();
        var id2 = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new FriendshipEntity(
                id1, firstUserId, secondUserId1, offerId1, now
        ));
        repository.save(new FriendshipEntity(
                id2, firstUserId, secondUserId2, offerId2, now
        ));

        var list = repository.findFriendships(firstUserId);

        var expected1 = new FriendshipEntity(
                id1, firstUserId, secondUserId1, offerId1, now
        );
        var expected2 = new FriendshipEntity(
                id2, firstUserId, secondUserId2, offerId2, now
        );

        assertThat(list)
                .hasSize(2)
                .containsExactlyInAnyOrder(expected1, expected2);
    }

    @Test
    void whenFindFriendshipsBySecondUserThenReturnEntity() {
        var firstUserId = UUID.randomUUID();
        var secondUserId = UUID.randomUUID();
        var offerId = insertOfferFriendship(firstUserId, secondUserId);
        var friendshipId = UUID.randomUUID();
        var now = Instant.parse("2026-09-22T10:15:00Z");

        repository.save(new FriendshipEntity(
                friendshipId, firstUserId, secondUserId, offerId, now
        ));

        var list = repository.findFriendships(secondUserId);

        var expected = new FriendshipEntity(
                friendshipId, firstUserId, secondUserId, offerId, now
        );

        assertThat(list).containsExactly(expected);
    }

    private UUID insertOfferFriendship(UUID fromUserId, UUID toUserId) {
        var id = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO offer_friendships (id, from_user_id, to_user_id, status, created_at, updated_at)
                VALUES (?, ?, ?, 'PENDING', now(), now())
                """, id, fromUserId, toUserId);
        return id;
    }
}