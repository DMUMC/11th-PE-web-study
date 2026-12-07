package com.umc.movie;

import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.entity.Member;
import com.umc.movie.entity.Rating;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;
import com.umc.movie.service.RatingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTests {
    @Mock MemberRepository members;
    @Mock RatingRepository ratings;
    @InjectMocks RatingService service;

    @Test
    void duplicateRatingReturnsConflictCode() {
        Member member = Member.builder().email("a@example.com").nickname("tester").password("test").build();
        ReflectionTestUtils.setField(member, "memberId", 1L);
        when(members.findById(1L)).thenReturn(Optional.of(member));
        when(ratings.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(true);
        Throwable error = catchThrowable(() -> service.create(1L, new CreateRatingRequest(550L, (byte) 5, null)));
        assertThat(error).isInstanceOf(ApiException.class);
        assertThat(((ApiException) error).getCode()).isEqualTo("RATING409_1");
        verify(ratings, never()).saveAndFlush(any());
    }

    @Test
    void updatingAnotherMembersRatingReturnsForbiddenCode() {
        Member owner = Member.builder().email("a@example.com").nickname("tester").password("test").build();
        ReflectionTestUtils.setField(owner, "memberId", 1L);
        Rating rating = Rating.builder().member(owner).movieId(550L).score((byte) 5).build();
        when(ratings.findById(7L)).thenReturn(Optional.of(rating));
        Throwable error = catchThrowable(() -> service.update(2L, 7L, new UpdateRatingRequest((byte) 4, null)));
        assertThat(error).isInstanceOf(ApiException.class);
        assertThat(((ApiException) error).getCode()).isEqualTo("RATING403_1");
        verify(ratings, never()).save(any());
    }
}
