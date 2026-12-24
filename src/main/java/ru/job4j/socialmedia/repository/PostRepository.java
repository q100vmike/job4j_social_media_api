package ru.job4j.socialmedia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.PostEntity;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PostRepository extends JpaRepository<PostEntity, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
            UPDATE PostEntity p
            SET p.status = ru.job4j.socialmedia.entity.PostEntity.Status.DELETED,
                p.updatedAt = :updatedAt
            WHERE p.id = :id
              AND p.status = ru.job4j.socialmedia.entity.PostEntity.Status.PUBLISHED
            """)
    int markAsDeleted(@Param("id") UUID id, @Param("updatedAt") Instant updatedAt);

    Optional<PostEntity> findByIdAndStatus(UUID id, PostEntity.Status status);
}