package com.umc.movie;

import com.umc.movie.entity.Member;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.FavoriteRepository;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.service.FavoriteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTests {
    @Mock MemberRepository members;
    @Mock FavoriteRepository favorites;
    @InjectMocks FavoriteService service;

    @Test
    void duplicateFavoriteReturnsConflict() {
        Member member = Member.builder().email("a@example.com").nickname("tester").password("test").build();
        ReflectionTestUtils.setField(member, "memberId", 1L);
        when(members.findById(1L)).thenReturn(Optional.of(member));
        when(favorites.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(true);
        Throwable error = catchThrowable(() -> service.create(1L, 550L));
        assertThat(error).isInstanceOf(ApiException.class);
        assertThat(((ApiException) error).getCode()).isEqualTo("FAVORITE409_1");
        verify(favorites, never()).saveAndFlush(any());
    }

    @Test
    void missingFavoriteReturnsNotFound() {
        when(favorites.findByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(Optional.empty());
        Throwable error = catchThrowable(() -> service.delete(1L, 550L));
        assertThat(error).isInstanceOf(ApiException.class);
        assertThat(((ApiException) error).getCode()).isEqualTo("FAVORITE404_1");
        verify(favorites, never()).delete(any());
    }
}
