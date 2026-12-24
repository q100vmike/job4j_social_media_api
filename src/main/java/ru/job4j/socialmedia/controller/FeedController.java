package ru.job4j.socialmedia.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.FeedApi;
import ru.job4j.socialmedia.controller.dto.FeedResponse;
import ru.job4j.socialmedia.controller.dto.PostResponse1;
import ru.job4j.socialmedia.controller.presenter.PostPresenter;
import ru.job4j.socialmedia.service.FeedService;

import java.util.List;

@RestController
@Profile("local")
public class FeedController implements FeedApi {

    private final FeedService feedService;
    private final PostPresenter postPresenter;

    public FeedController(FeedService feedService, PostPresenter postPresenter) {
        this.feedService = feedService;
        this.postPresenter = postPresenter;
    }

    @Override
    public ResponseEntity<FeedResponse> getFeed(Integer page, Integer size) {
        int p = page == null ? 0 : page;
        int s = size == null ? 20 : size;

        var posts = feedService.findFeed(p, s);
        var items = posts.stream()
                .map(postPresenter::toResponse1)
                .toList();

        var response = new FeedResponse();
        response.setItems(items);
        response.setPage(p);
        response.setSize(s);
        return ResponseEntity.ok(response);
    }
}