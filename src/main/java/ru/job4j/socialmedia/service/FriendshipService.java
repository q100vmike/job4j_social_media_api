package ru.job4j.socialmedia.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.FriendshipEntity;
import ru.job4j.socialmedia.entity.OfferFriendshipEntity;
import ru.job4j.socialmedia.entity.SubscriptionEntity;
import ru.job4j.socialmedia.exception.FriendshipWrongStatusException;
import ru.job4j.socialmedia.exception.OfferFriendshipAlreadyExistsException;
import ru.job4j.socialmedia.exception.OfferFriendshipNotFoundException;
import ru.job4j.socialmedia.exception.SelfFriendshipException;
import ru.job4j.socialmedia.repository.FriendshipRepository;
import ru.job4j.socialmedia.repository.OfferFriendshipRepository;
import ru.job4j.socialmedia.repository.SubscriptionRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ru.job4j.socialmedia.entity.OfferFriendshipEntity.Status.ACCEPTED;
import static ru.job4j.socialmedia.entity.OfferFriendshipEntity.Status.PENDING;
import static ru.job4j.socialmedia.entity.OfferFriendshipEntity.Status.REJECTED;

@Service
public class FriendshipService {

    private final OfferFriendshipRepository offerFriendshipRepository;
    private final FriendshipRepository friendshipRepository;
    private final SubscriptionRepository subscriptionRepository;

    public FriendshipService(OfferFriendshipRepository offerFriendshipRepository,
                             FriendshipRepository friendshipRepository,
                             SubscriptionRepository subscriptionRepository) {
        this.offerFriendshipRepository = offerFriendshipRepository;
        this.friendshipRepository = friendshipRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public Optional<OfferFriendshipEntity> createOfferFriendship(OfferFriendshipRequest request) {
        if (request.fromUserId().equals(request.toUserId())) {
            throw new SelfFriendshipException("Нельзя отправить заявку самому себе");
        }

        var now = Instant.now();
        var id = UUID.randomUUID();

        var affectedRow = offerFriendshipRepository.insertOnConflictDoNothing(
                id, request.fromUserId(), request.toUserId(), now
        );

        if (affectedRow == 0) {
            var existing = offerFriendshipRepository
                    .findByFromUserIdAndToUserId(request.fromUserId(), request.toUserId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Строка не вставлена и не найдена: возможна гонка с удалением"));

            var status = existing.getStatus();
            if (status == PENDING || status == ACCEPTED) {
                return Optional.empty();
            }
            throw new FriendshipWrongStatusException(
                    "Заявка уже существует в статусе " + status);
        }

        // Вставка удалась — создаём подписку fromUserId → toUserId
        subscriptionRepository.save(new SubscriptionEntity(
                UUID.randomUUID(),
                request.fromUserId(),
                request.toUserId(),
                now
        ));

        return Optional.of(new OfferFriendshipEntity(
                id, request.fromUserId(), request.toUserId(), PENDING, now, now
        ));
    }

    @Transactional
    public Optional<OfferFriendshipEntity> acceptOfferFriendship(UUID offerId) {
        var offer = offerFriendshipRepository.findById(offerId)
                .orElseThrow(() -> new OfferFriendshipNotFoundException(
                        "Предложение дружбы не найдено"));

        if (offer.getStatus() == ACCEPTED) {
            return Optional.empty();   // 204
        }
        if (offer.getStatus() != PENDING) {
            throw new FriendshipWrongStatusException(
                    "Заявка в статусе " + offer.getStatus());   // 409
        }

        var now = Instant.now();
        if (offerFriendshipRepository.updatePendingStatus(offerId, ACCEPTED, now) == 0) {
            var current = offerFriendshipRepository.findById(offerId)
                    .orElseThrow(() -> new OfferFriendshipNotFoundException(
                            "Предложение дружбы исчезло: " + offerId));
            if (current.getStatus() == ACCEPTED) {
                return Optional.empty();   // 204
            }
            throw new FriendshipWrongStatusException(
                    "Заявка в статусе " + current.getStatus());   // 409
        }

        // при принятии создаём дружбу и подписки в обе стороны
        var friendship = new FriendshipEntity(
                UUID.randomUUID(),
                offer.getFromUserId(),
                offer.getToUserId(),
                offerId,
                now
        );
        friendshipRepository.save(friendship);

        subscriptionRepository.save(new SubscriptionEntity(
                UUID.randomUUID(), offer.getFromUserId(), offer.getToUserId(), now
        ));
        subscriptionRepository.save(new SubscriptionEntity(
                UUID.randomUUID(), offer.getFromUserId(), offer.getToUserId(), now
        ));

        offer.setStatus(ACCEPTED);
        offer.setUpdatedAt(now);
        return Optional.of(offer);   // 200
    }

    @Transactional
    public Optional<OfferFriendshipEntity> rejectOfferFriendship(UUID offerId) {
        var offer = offerFriendshipRepository.findById(offerId)
                .orElseThrow(() -> new OfferFriendshipNotFoundException(
                        "Предложение дружбы не найдено"));

        if (offer.getStatus() == REJECTED) {
            return Optional.empty();   // 204
        }
        if (offer.getStatus() != PENDING) {
            throw new FriendshipWrongStatusException(
                    "Заявка в статусе " + offer.getStatus());   // 409
        }

        var now = Instant.now();
        if (offerFriendshipRepository.updatePendingStatus(offerId, REJECTED, now) == 0) {
            var current = offerFriendshipRepository.findById(offerId)
                    .orElseThrow(() -> new OfferFriendshipNotFoundException(
                            "Предложение дружбы исчезло: " + offerId));
            if (current.getStatus() == REJECTED) {
                return Optional.empty();   // 204
            }
            throw new FriendshipWrongStatusException(
                    "Заявка в статусе " + current.getStatus());   // 409
        }

        offer.setStatus(REJECTED);
        offer.setUpdatedAt(now);
        return Optional.of(offer);   // 200
    }

    @Transactional(readOnly = true)
    public List<OfferFriendshipEntity> findIncomingOfferFriendships(UUID userId) {
        return offerFriendshipRepository.findIncomingOfferFriendships(userId);
    }

    @Transactional(readOnly = true)
    public List<OfferFriendshipEntity> findOutgoingOfferFriendships(UUID userId) {
        return offerFriendshipRepository.findOutgoingOfferFriendships(userId);
    }

    @Transactional(readOnly = true)
    public List<FriendshipEntity> findFriendships(UUID userId) {
        return friendshipRepository.findFriendships(userId);
    }
}