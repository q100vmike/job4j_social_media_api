package ru.job4j.socialmedia.service;

import java.util.UUID;

public record OfferFriendshipRequest(UUID fromUserId, UUID toUserId) {
}