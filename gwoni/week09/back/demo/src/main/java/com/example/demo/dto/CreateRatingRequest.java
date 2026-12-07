package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateRatingRequest {

    @Schema(description = "TMDB 영화 ID", example = "550")
    @NotNull(message = "영화 ID를 입력해주세요.")
    private Long movieId;

    @Schema(description = "별점 1~5", example = "5")
    @NotNull(message = "별점을 입력해주세요.")
    private Integer score;

    @Schema(description = "한줄평 (선택)", example = "인생 영화")
    private String comment;
}
