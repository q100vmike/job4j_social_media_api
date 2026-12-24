package ru.job4j.socialmedia.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.job4j.socialmedia.entity.PostEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Execution(ExecutionMode.SAME_THREAD)
@Testcontainers
@SpringBootTest
public class PostRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17");

    @Autowired
    private PostRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM posts");
    }

    @Test
    void whenSavePostThenReturnStoredData() {
        var id = UUID.randomUUID();
        var authorId = UUID.randomUUID();
        var now = Instant.parse("2026-01-01T10:00:00Z");

        var entity = new PostEntity(
                id, authorId, "title", "content",
                PostEntity.Status.PUBLISHED, now, now
        );
        var saved = repository.save(entity);

        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getAuthorId()).isEqualTo(authorId);
        assertThat(saved.getTitle()).isEqualTo("title");
        assertThat(saved.getContent()).isEqualTo("content");
        assertThat(saved.getStatus()).isEqualTo(PostEntity.Status.PUBLISHED);
        assertThat(saved.getCreatedAt()).isEqualTo(now);
        assertThat(saved.getUpdatedAt()).isEqualTo(now);
        assertThat(countPosts()).isEqualTo(1);
    }

    @Test
    void whenSaveTwoPostsThenReturnBoth() {
        var authorId = UUID.randomUUID();
        var now = Instant.parse("2026-01-01T10:00:00Z");

        var first = repository.save(new PostEntity(
                UUID.randomUUID(), authorId, "first", "content",
                PostEntity.Status.PUBLISHED, now, now
        ));
        var second = repository.save(new PostEntity(
                UUID.randomUUID(), authorId, "second", "content",
                PostEntity.Status.PUBLISHED, now, now
        ));

        assertThat(first.getId()).isNotEqualTo(second.getId());
        assertThat(countPosts()).isEqualTo(2);
    }

    @Test
    void whenMarkAsDeletedPublishedPostThenStatusChanged() {
        var id = UUID.randomUUID();
        var authorId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        repository.save(new PostEntity(
                id, authorId, "title", "content",
                PostEntity.Status.PUBLISHED, createdAt, createdAt
        ));

        var deletedAt = Instant.parse("2026-01-02T10:00:00Z");
        var updated = repository.markAsDeleted(id, deletedAt);

        assertThat(updated).isEqualTo(1);
        var stored = repository.findById(id).orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(PostEntity.Status.DELETED);
        assertThat(stored.getUpdatedAt()).isEqualTo(deletedAt);
    }

    @Test
    void whenMarkAsDeletedAlreadyDeletedPostThenReturnZero() {
        var id = UUID.randomUUID();
        var authorId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        repository.save(new PostEntity(
                id, authorId, "title", "content",
                PostEntity.Status.PUBLISHED, createdAt, createdAt
        ));
        repository.markAsDeleted(id, Instant.parse("2026-01-02T10:00:00Z"));

        var updated = repository.markAsDeleted(id, Instant.parse("2026-01-03T10:00:00Z"));

        assertThat(updated).isEqualTo(0);
    }

    @Test
    void whenMarkAsDeletedMissingPostThenReturnZero() {
        var updated = repository.markAsDeleted(UUID.randomUUID(), Instant.now());

        assertThat(updated).isEqualTo(0);
    }

    @Test
    void whenFindByIdThenReturnStoredPost() {
        var id = UUID.randomUUID();
        var authorId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        repository.save(new PostEntity(
                id, authorId, "title", "content",
                PostEntity.Status.PUBLISHED, createdAt, createdAt
        ));

        var found = repository.findById(id);

        assertThat(found).isPresent();
        assertThat(found.get().getAuthorId()).isEqualTo(authorId);
        assertThat(found.get().getTitle()).isEqualTo("title");
    }

    private int countPosts() {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM posts", Integer.class);
    }
}