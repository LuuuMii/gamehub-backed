package com.cmc.dto.article;

import lombok.Data;

@Data
public class ArticleVoteDTO {

    private Long articleId;

    // 1点赞 -1点踩
    private Integer voteType;

}
