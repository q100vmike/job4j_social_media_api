package ru.job4j.socialmedia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.OfferFriendshipEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OfferFriendshipRepository extends JpaRepository<OfferFriendshipEntity, UUID> {

    @Query("""
            SELECT o FROM OfferFriendshipEntity o
            WHERE o.toUserId = :userId
            ORDER BY o.createdAt DESC, o.id DESC
            """)
    List<OfferFriendshipEntity> findIncomingOfferFriendships(@Param("userId") UUID userId);

    @Query("""
            SELECT o FROM OfferFriendshipEntity o
            WHERE o.fromUserId = :userId
            ORDER BY o.createdAt DESC, o.id DESC
            """)
    List<OfferFriendshipEntity> findOutgoingOfferFriendships(@Param("userId") UUID userId);

    Optional<OfferFriendshipEntity> findByFromUserIdAndToUserId(UUID fromUserId, UUID toUserId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
            UPDATE OfferFriendshipEntity o
            SET o.status = :status, o.updatedAt = :updatedAt
            WHERE o.id = :id AND o.status = ru.job4j.socialmedia.entity.OfferFriendshipEntity.Status.PENDING
            """)
    int updatePendingStatus(@Param("id") UUID id,
                            @Param("status") OfferFriendshipEntity.Status status,
                            @Param("updatedAt") Instant updatedAt);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
            INSERT INTO offer_friendships (id, from_user_id, to_user_id, status, created_at, updated_at)
            VALUES (:id, :fromUserId, :toUserId, 'PENDING', :now, :now)
            ON CONFLICT (from_user_id, to_user_id) DO NOTHING
            """, nativeQuery = true)
    int insertOnConflictDoNothing(@Param("id") UUID id,
                                  @Param("fromUserId") UUID fromUserId,
                                  @Param("toUserId") UUID toUserId,
                                  @Param("now") Instant now);
}