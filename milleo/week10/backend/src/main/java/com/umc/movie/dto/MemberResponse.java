package com.umc.movie.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.umc.movie.entity.Member;
public record MemberResponse(Long memberId, @Schema(example = "deasoon2004@gmail.com") String email, @Schema(example = "박다윗") String nickname) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getMemberId(), member.getEmail(), member.getNickname());
    }
}
