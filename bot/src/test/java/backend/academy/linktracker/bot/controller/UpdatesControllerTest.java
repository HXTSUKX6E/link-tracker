package backend.academy.linktracker.bot.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UpdatesControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void validRequest_returnsOk() throws Exception {
        mockMvc.perform(post("/updates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
    {
      "id": 1,
      "url": "https://github.com/a/b",
      "description": "updated",
      "tgChatIds": [1,2]
    }
    """))
            .andExpect(status().isOk());
    }

    @Test
    void invalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/updates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":1}"))
            .andExpect(status().isBadRequest());
    }
}
