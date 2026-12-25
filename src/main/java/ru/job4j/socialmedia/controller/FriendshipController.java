package ru.job4j.socialmedia.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.FriendshipApi;
import ru.job4j.socialmedia.controller.dto.UserResponse;
import ru.job4j.socialmedia.service.FriendshipService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@Profile("local")
public class FriendshipController implements FriendshipApi {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @Override
    public ResponseEntity<List<UserResponse>> getFriendships(UUID userId) {
        var friendships = friendshipService.findFriendships(userId);
        var response = new ArrayList<UserResponse>(friendships.size());
        for (var friendship : friendships) {
            var friendId = friendship.getFirstUserId().equals(userId)
                    ? friendship.getSecondUserId()
                    : friendship.getFirstUserId();
            var user = new UserResponse();
            user.setId(friendId);
            response.add(user);
        }
        return ResponseEntity.ok(response);
    }
}