package com.umc.movie.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
public record LoginRequest(@NotBlank @Email @Schema(example = "deasoon2004@gmail.com") String email, @NotBlank @Size(max=72) String password) {}
