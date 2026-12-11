package com.umc.movie;

import com.umc.movie.entity.Member;
import com.umc.movie.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MemberApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired MemberRepository members;

    void seedMember() {
        members.saveAndFlush(new Member("deasoon2004@gmail.com", "dummy-not-for-login", "박다윗"));
    }

    @Test
    void nicknameAvailabilityReflectsDatabase() throws Exception {
        seedMember();
        mvc.perform(get("/members/nickname/{nickname}", "박다윗"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.available").value(false));
        mvc.perform(get("/members/nickname/{nickname}", "ParkDawit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.available").value(true));
    }

    @Test
    void emailAvailabilityPreservesDotsAndAtSign() throws Exception {
        mvc.perform(get("/members/email/{email}", "deasoon2004@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.available").value(true));
        seedMember();
        mvc.perform(get("/members/email/{email}", "deasoon2004@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.available").value(false));
    }
}
