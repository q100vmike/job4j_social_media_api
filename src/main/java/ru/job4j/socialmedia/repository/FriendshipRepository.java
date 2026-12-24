package ru.job4j.socialmedia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.job4j.socialmedia.entity.FriendshipEntity;

import java.util.List;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<FriendshipEntity, UUID> {

    @Query("""
            SELECT f FROM FriendshipEntity f
            WHERE f.firstUserId = :userId OR f.secondUserId = :userId
            ORDER BY f.createdAt DESC, f.id DESC
            """)
    List<FriendshipEntity> findFriendships(@Param("userId") UUID userId);
}