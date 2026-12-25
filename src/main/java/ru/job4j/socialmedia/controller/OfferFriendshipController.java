package ru.job4j.socialmedia.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.OfferFriendshipApi;
import ru.job4j.socialmedia.controller.dto.AcceptOfferFriendshipRequest;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendshipRequest;
import ru.job4j.socialmedia.controller.dto.CreateOfferFriendshipResponse;
import ru.job4j.socialmedia.controller.dto.OfferFriendshipResponse;
import ru.job4j.socialmedia.controller.dto.RejectOfferFriendshipRequest;
import ru.job4j.socialmedia.controller.presenter.OfferFriendshipPresenter;
import ru.job4j.socialmedia.service.FriendshipService;
import ru.job4j.socialmedia.service.OfferFriendshipRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@Profile("local")
public class OfferFriendshipController implements OfferFriendshipApi {

    private final FriendshipService friendshipService;
    private final OfferFriendshipPresenter presenter;

    public OfferFriendshipController(FriendshipService friendshipService,
                                     OfferFriendshipPresenter presenter) {
        this.friendshipService = friendshipService;
        this.presenter = presenter;
    }

    @Override
    public ResponseEntity<CreateOfferFriendshipResponse> createOfferFriendship(
            CreateOfferFriendshipRequest request) {
        var serviceRequest = new OfferFriendshipRequest(
                request.getFromUserId(),
                request.getToUserId()
        );
        var result = friendshipService.createOfferFriendship(serviceRequest);
        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        var response = presenter.toCreateResponse(result.get());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> acceptOfferFriendship(AcceptOfferFriendshipRequest request) {
        var result = friendshipService.acceptOfferFriendship(request.getOfferId());
        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> rejectOfferFriendship(RejectOfferFriendshipRequest request) {
        var result = friendshipService.rejectOfferFriendship(request.getOfferId());
        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<List<OfferFriendshipResponse>> getIncomingOfferFriendships(UUID userId) {
        var offers = friendshipService.findIncomingOfferFriendships(userId);
        var response = new ArrayList<OfferFriendshipResponse>(offers.size());
        for (var offer : offers) {
            response.add(presenter.toResponse(offer));
        }
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<OfferFriendshipResponse>> getOutgoingOfferFriendships(UUID userId) {
        var offers = friendshipService.findOutgoingOfferFriendships(userId);
        var response = new ArrayList<OfferFriendshipResponse>(offers.size());
        for (var offer : offers) {
            response.add(presenter.toResponse(offer));
        }
        return ResponseEntity.ok(response);
    }
}