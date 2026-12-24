package ru.job4j.socialmedia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.job4j.socialmedia.entity.PostEntity;

import java.util.UUID;

public interface FeedRepository extends JpaRepository<PostEntity, UUID> {

    @Query("""
            SELECT p FROM PostEntity p
            WHERE p.authorId IN (
                SELECT s.followedId FROM SubscriptionEntity s
                WHERE s.followerId = :userId
            )
            AND p.status = 'PUBLISHED'
            ORDER BY p.createdAt DESC
            """)
    Page<PostEntity> findFeed(@Param("userId") UUID userId, Pageable pageable);
}