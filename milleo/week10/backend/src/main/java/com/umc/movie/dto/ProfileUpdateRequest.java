package com.umc.movie.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
public record ProfileUpdateRequest(@Email @Size(max=254) @Schema(example = "deasoon2004@gmail.com") String email,
    @NotBlank @Size(min=2,max=12) @Schema(example = "박다윗") String nickname, @Size(max=150) String introduction) {}
