package com.example.demo.service;

import com.example.demo.common.exception.ErrorStatus;
import com.example.demo.common.exception.GeneralException;
import com.example.demo.dto.CreateRatingRequest;
import com.example.demo.dto.UpdateRatingRequest;
import com.example.demo.entity.Member;
import com.example.demo.entity.Rating;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// [필수 미션] 평점 서비스 단위 테스트: 중복 등록(RATING409_1), 남의 평점 수정(RATING403_1)
@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private RatingService ratingService;

    private final Member owner = Member.builder()
            .email("owner@umc.com")
            .password("암호화된비밀번호")
            .nickname("평점주인")
            .build();

    @Test
    @DisplayName("같은 영화에 평점을 중복 등록하면 409 RATING409_1 예외를 던지고 저장하지 않는다")
    void createRatingWhenDuplicated() {
        // given: 회원 1이 영화 550에 이미 평점을 남겨 둔 상황
        given(memberRepository.findById(1L)).willReturn(Optional.of(owner));
        given(ratingRepository.existsByMovie(1L, 550L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> ratingService.create(1L, createRequest(550L, 5, "또 남기기")))
                .isInstanceOfSatisfying(GeneralException.class, e -> {
                    assertThat(e.getStatus()).isEqualTo(ErrorStatus.RATING_DUPLICATED);
                    assertThat(e.getStatus().getHttpStatus().value()).isEqualTo(409);
                    assertThat(e.getStatus().getCode()).isEqualTo("RATING409_1");
                });

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("남의 평점을 수정하면 403 RATING403_1 예외를 던지고 평점 내용은 바뀌지 않는다")
    void updateOthersRating() {
        // given: 평점 10번은 owner의 것이고, 수정하려는 사람은 회원 2(남)
        Rating rating = Rating.builder().member(owner).movieId(550L).score(5).comment("원래 한줄평").build();
        given(ratingRepository.findById(10L)).willReturn(Optional.of(rating));
        given(ratingRepository.isOwner(10L, 2L)).willReturn(false);

        // when & then
        assertThatThrownBy(() -> ratingService.update(2L, 10L, updateRequest(1, "남이 바꾼 한줄평")))
                .isInstanceOfSatisfying(GeneralException.class, e -> {
                    assertThat(e.getStatus()).isEqualTo(ErrorStatus.RATING_FORBIDDEN);
                    assertThat(e.getStatus().getHttpStatus().value()).isEqualTo(403);
                    assertThat(e.getStatus().getCode()).isEqualTo("RATING403_1");
                });

        assertThat(rating.getScore()).isEqualTo(5);
        assertThat(rating.getComment()).isEqualTo("원래 한줄평");
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    private CreateRatingRequest createRequest(Long movieId, Integer score, String comment) {
        CreateRatingRequest request = new CreateRatingRequest();
        ReflectionTestUtils.setField(request, "movieId", movieId);
        ReflectionTestUtils.setField(request, "score", score);
        ReflectionTestUtils.setField(request, "comment", comment);
        return request;
    }

    private UpdateRatingRequest updateRequest(Integer score, String comment) {
        UpdateRatingRequest request = new UpdateRatingRequest();
        ReflectionTestUtils.setField(request, "score", score);
        ReflectionTestUtils.setField(request, "comment", comment);
        return request;
    }
}
