package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SignUpRequest {

    @Schema(description = "로그인에 쓸 이메일", example = "challenger@umc.com")
    @NotEmpty(message = "이메일을 입력해주세요.")
    private String email;

    @Schema(description = "비밀번호", example = "umc1234!")
    @NotEmpty(message = "비밀번호를 입력해주세요.")
    private String password;

    @Schema(description = "닉네임 (최대 12자)", example = "영화조아")
    @NotEmpty(message = "닉네임을 입력해주세요.")
    private String nickname;
}
