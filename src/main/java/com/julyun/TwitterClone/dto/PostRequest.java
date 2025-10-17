package com.julyun.TwitterClone.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostRequest {
    // 트윗 내용 필드 (기존 필드)
    @Size(max = 280, message = "게시물은 280자를 초과할 수 없습니다")
    private String content;

    // 프론트엔드 호환성을 위해 추가된 필드
    private String text;
}
