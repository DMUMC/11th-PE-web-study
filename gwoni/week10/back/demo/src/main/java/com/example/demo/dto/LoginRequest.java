package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LoginRequest {

    @Schema(description = "가입한 이메일", example = "challenger@umc.com")
    @NotEmpty(message = "이메일을 입력해주세요.")
    private String email;

    @Schema(description = "비밀번호", example = "umc1234!")
    @NotEmpty(message = "비밀번호를 입력해주세요.")
    private String password;
}
