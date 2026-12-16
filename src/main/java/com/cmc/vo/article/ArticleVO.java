package com.cmc.vo.article;

import lombok.Data;

@Data
public class ArticleVO {

    private Long id;

    private String title;

    private String content;

    private String category;

    private String tags;

    private String coverImg;

    private String summary;

    private String columns;

    private String type;

    private String visibleRange;

    private Long createBy;

    private String status;

    private Integer likeCount;

    private Integer unlikeCount;

    private Integer viewCount;

    private Integer collectCount;

    private Integer commentCount;


}
