package com.cmc.vo.article;

import lombok.Data;

@Data
public class AuthorMonthlyArticleVO {

    /**
     * 年份
     */
    private Integer year;

    /**
     * 月份
     */
    private Integer month;

    /**
     * 发布文章数量
     */
    private Integer articleCount;
}