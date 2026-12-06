package com.cmc.vo.article;

import lombok.Data;

@Data
public class ArticleVoteVO {

    private Integer voteType;
    private Integer likeCount;
    private Integer unlikeCount;

}
