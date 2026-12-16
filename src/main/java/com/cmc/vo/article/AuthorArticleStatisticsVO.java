package com.cmc.vo.article;

import lombok.Data;

import java.util.List;

@Data
public class AuthorArticleStatisticsVO {

    /**
     * 今年
     */
    private Integer currentYear;

    /**
     * 今年每个月的文章数量
     */
    private List<AuthorMonthlyArticleVO> currentYearList;

    /**
     * 去年
     */
    private Integer lastYear;

    /**
     * 去年文章总数
     */
    private Integer lastYearCount;
}