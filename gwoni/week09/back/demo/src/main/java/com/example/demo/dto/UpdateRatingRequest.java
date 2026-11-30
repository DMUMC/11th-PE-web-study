package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateRatingRequest {

    @Schema(description = "바꿀 별점 1~5", example = "4")
    @NotNull(message = "별점을 입력해주세요.")
    private Integer score;

    @Schema(description = "바꿀 한줄평 (선택)", example = "다시 보니 조금 아쉬움")
    private String comment;
}
