package com.example.demo.controller;

import com.example.demo.auth.JwtProvider;
import com.example.demo.entity.Favorite;
import com.example.demo.entity.Member;
import com.example.demo.repository.FavoriteRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.RatingRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// [선택 미션] POST /movie-records 가 실패하면 앞서 저장한 평점까지 정말 되돌아가는지 증명
// 주의: 이 클래스에는 @Transactional을 붙이지 않는다.
//  테스트 전체를 트랜잭션으로 감싸면 서비스의 트랜잭션이 그 안에 합류해서
//  "서비스 트랜잭션이 스스로 rollback 했는지"를 확인할 수 없기 때문. 대신 @AfterEach에서 직접 지운다.
@SpringBootTest
@AutoConfigureMockMvc
class MovieRecordRollbackTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private JwtProvider jwtProvider;

    private Member member;
    private String authorizationHeader;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(Member.builder()
                .email("record@umc.com")
                .password("$2a$10$abcdefghijklmnopqrstuv")
                .nickname("기록왕")
                .build());
        authorizationHeader = "Bearer " + jwtProvider.createAccessToken(member.getMemberId());
    }

    @AfterEach
    void tearDown() {
        favoriteRepository.deleteAll();
        ratingRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    @DisplayName("이미 즐겨찾기한 영화를 addToFavorites=true로 기록하면 409 FAVORITE409_1이고, 먼저 저장한 평점도 남지 않는다")
    void movieRecordRollsBackRatingWhenFavoriteDuplicated() throws Exception {
        // given: 영화 238을 이미 즐겨찾기해 둔 상태
        favoriteRepository.save(Favorite.builder().member(member).movieId(238L).build());
        long ratingCountBefore = ratingRepository.count();

        // when: 평점 저장 → 즐겨찾기 중복으로 실패
        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "movieId": 238, "score": 5, "comment": "다시 보고 싶은 영화", "addToFavorites": true }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));

        // then: "예외가 났다"에서 멈추지 않고 "데이터가 남지 않았다"까지 확인
        assertThat(ratingRepository.count()).isEqualTo(ratingCountBefore);
        assertThat(ratingRepository.existsByMovie(member.getMemberId(), 238L)).isFalse();
        assertThat(favoriteRepository.count()).isEqualTo(1L); // 미리 넣어 둔 1건만 그대로
    }
}
