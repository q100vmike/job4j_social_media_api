package ru.job4j.socialmedia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@IdClass(SubscriptionEntity.SubscriptionId.class)
public class SubscriptionEntity {

    @Column(name = "id", nullable = false)
    private UUID id;

    @Id
    @Column(name = "follower_id", nullable = false)
    private UUID followerId;

    @Id
    @Column(name = "followed_id", nullable = false)
    private UUID followedId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public SubscriptionEntity() {
    }

    public SubscriptionEntity(UUID id, UUID followerId, UUID followedId, Instant createdAt) {
        this.id = id;
        this.followerId = followerId;
        this.followedId = followedId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getFollowerId() {
        return followerId;
    }

    public void setFollowerId(UUID followerId) {
        this.followerId = followerId;
    }

    public UUID getFollowedId() {
        return followedId;
    }

    public void setFollowedId(UUID followedId) {
        this.followedId = followedId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionEntity that)) {
            return false;
        }
        return Objects.equals(followerId, that.followerId)
                && Objects.equals(followedId, that.followedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(followerId, followedId);
    }

    @Override
    public String toString() {
        return "SubscriptionEntity{"
                + "id=" + id
                + ", followerId=" + followerId
                + ", followedId=" + followedId
                + ", createdAt=" + createdAt
                + '}';
    }

    public static class SubscriptionId implements Serializable {

        private UUID followerId;
        private UUID followedId;

        public SubscriptionId() {
        }

        public SubscriptionId(UUID followerId, UUID followedId) {
            this.followerId = followerId;
            this.followedId = followedId;
        }

        public UUID getFollowerId() {
            return followerId;
        }

        public void setFollowerId(UUID followerId) {
            this.followerId = followerId;
        }

        public UUID getFollowedId() {
            return followedId;
        }

        public void setFollowedId(UUID followedId) {
            this.followedId = followedId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof SubscriptionId that)) {
                return false;
            }
            return Objects.equals(followerId, that.followerId)
                    && Objects.equals(followedId, that.followedId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(followerId, followedId);
        }
    }
}