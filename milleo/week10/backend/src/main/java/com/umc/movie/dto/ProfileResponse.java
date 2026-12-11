package com.umc.movie.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.umc.movie.entity.Member;
public record ProfileResponse(Long memberId, @Schema(example = "deasoon2004@gmail.com") String email, @Schema(example = "박다윗") String nickname, String introduction) {
    public static ProfileResponse from(Member m) { return new ProfileResponse(m.getMemberId(), m.getEmail(), m.getNickname(), m.getIntroduction() == null ? "" : m.getIntroduction()); }
}
