package ru.job4j.socialmedia.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestPropertySource(properties = "app.current-user-id=11111111-1111-1111-1111-111111111111")
@Testcontainers
class PostControllerMockMvcTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void whenCreatePostThenGetByLocationAndCompareFields() throws Exception {
        var authorId = UUID.fromString("11111111-1111-1111-1111-111111111111");

        var createResponse = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Мой пост","content":"Текст поста"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse();

        var location = createResponse.getHeader("Location");
        assertThat(location).isNotBlank();

        var createdJson = jsonMapper.readTree(createResponse.getContentAsString());

        var getResponse = mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();

        var fetchedJson = jsonMapper.readTree(getResponse.getContentAsString());

        assertThat(fetchedJson.get("id").asText())
                .isEqualTo(createdJson.get("id").asText());
        assertThat(fetchedJson.get("authorId").asText())
                .isEqualTo(createdJson.get("authorId").asText())
                .isEqualTo(authorId.toString());
        assertThat(fetchedJson.get("title").asText())
                .isEqualTo(createdJson.get("title").asText())
                .isEqualTo("Мой пост");
        assertThat(fetchedJson.get("content").asText())
                .isEqualTo(createdJson.get("content").asText())
                .isEqualTo("Текст поста");
    }
}