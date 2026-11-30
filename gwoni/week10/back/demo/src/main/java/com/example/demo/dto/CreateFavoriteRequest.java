package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateFavoriteRequest {

    @Schema(description = "즐겨찾기할 TMDB 영화 ID", example = "550")
    @NotNull(message = "영화 ID는 필수입니다.")
    @Positive(message = "영화 ID는 양수여야 합니다.")
    private Long movieId;
}
