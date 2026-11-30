package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MemberUpdateRequest {

    @Schema(description = "바꿀 닉네임", example = "새닉네임")
    @NotEmpty(message = "닉네임을 입력해주세요.")
    private String nickname;
}
