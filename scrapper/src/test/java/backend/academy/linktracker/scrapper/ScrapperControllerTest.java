package backend.academy.linktracker.scrapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ScrapperControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void addAndGetLink() throws Exception {
        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"link\":\"https://github.com/user/repo\",\"tags\":[\"work\"],\"filters\":[]}"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "1")).andExpect(status().isOk());
    }

    @Test
    void deleteMissingChat_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/tg-chat/1")).andExpect(status().isNotFound());
    }
}
