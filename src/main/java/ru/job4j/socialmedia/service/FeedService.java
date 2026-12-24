package ru.job4j.socialmedia.service;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.PostEntity;
import ru.job4j.socialmedia.repository.FeedRepository;

import java.util.List;
import java.util.UUID;

@Service
@Profile("local")
public class FeedService {

    private final FeedRepository feedRepository;
    private final CurrentUserProvider currentUserProvider;

    public FeedService(FeedRepository feedRepository,
                       CurrentUserProvider currentUserProvider) {
        this.feedRepository = feedRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<PostEntity> findFeed(int page, int size) {
        UUID userId = currentUserProvider.currentUserId();
        long offset = (long) page * size;
        int limit = size;

        Pageable pageable = PageRequest.of(
                (int) (offset / limit),
                limit
        );
        return feedRepository.findFeed(userId, pageable).getContent();
    }
}