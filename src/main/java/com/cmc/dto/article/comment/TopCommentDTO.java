package com.cmc.dto.article.comment;

import lombok.Data;

@Data
public class TopCommentDTO {

    private Long id;
    private Long articleId;
    private Long userId;
    private String nickName;
    private String avatar;
    private String content;
    private Integer likeCount;

}
