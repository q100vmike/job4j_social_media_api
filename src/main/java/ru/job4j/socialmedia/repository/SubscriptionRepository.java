package ru.job4j.socialmedia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.job4j.socialmedia.entity.SubscriptionEntity;

import java.util.List;
import java.util.UUID;

public interface SubscriptionRepository
        extends JpaRepository<SubscriptionEntity, SubscriptionEntity.SubscriptionId> {

    @Query("""
            SELECT s FROM SubscriptionEntity s
            WHERE s.followerId = :userId
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<SubscriptionEntity> findSubscriptions(@Param("userId") UUID userId);

    @Query("""
            SELECT s FROM SubscriptionEntity s
            WHERE s.followedId = :userId
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<SubscriptionEntity> findFollowers(@Param("userId") UUID userId);
}