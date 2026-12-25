package ru.job4j.socialmedia.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.job4j.socialmedia.controller.presenter.OfferFriendshipPresenter;
import ru.job4j.socialmedia.service.FriendshipService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({FriendshipController.class, OfferFriendshipController.class})
@Import(FriendshipExceptionHandler.class)
@ActiveProfiles("local")
@TestPropertySource(properties = "app.current-user-id=11111111-1111-1111-1111-111111111111")
class FriendshipApiMockMvcTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FriendshipService friendshipService;

    @MockitoBean
    OfferFriendshipPresenter presenter;

    @Test
    void whenMalformedJsonThen400AndMalformedJsonCode() throws Exception {
        var malformedJson = """
                { "fromUserId": "not-a-uuid" }
                """;

        mockMvc.perform(post("/api/offer-friendships/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));
    }

    @Test
    void whenGetInsteadOfPostThen405WithAllowHeader() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/api/offer-friendships/create"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"));
    }

    @Test
    void whenCreateOfferFriendshipWithoutToUserIdThen400AndValidationError() throws Exception {
        var json = """
            { "fromUserId": "77926b15-870c-4366-93e3-6ac74b61b894" }
            """;

        mockMvc.perform(post("/api/offer-friendships/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.violations[0].field").value("toUserId"))
                .andExpect(jsonPath("$.violations[0].message").value("Поле обязательно"));
    }
}