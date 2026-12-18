package com.cmc.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmc.dto.query.ArticleFromEsQueryDto;
import com.cmc.dto.user.ArticleUserStatusDTO;
import com.cmc.dto.user.AuthorDataDTO;
import com.cmc.entity.Article;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmc.vo.article.ArticleVO;
import com.cmc.vo.article.AuthorMonthlyArticleVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author C
 * @since 2025-10-06
 */
public interface ArticleMapper extends BaseMapper<Article> {


    int increaseViewCount(@Param("articleId") Long articleId);

    List<Article> getArticleFromMysql(@Param("dto") ArticleFromEsQueryDto queryDto);

    int countArticleFromMysql(@Param("dto") ArticleFromEsQueryDto queryDto);

    AuthorDataDTO getAuthorData(@Param("userId") Long userId);

    ArticleUserStatusDTO getArticleUserStatus(
            @Param("userId") Long userId,
            @Param("articleId") Long articleId,
            @Param("authorId") Long authorId
    );

    Article selectByIdForUpdate(@Param("articleId") Long articleId);

    int updateLikeCount(@Param("articleId") Long articleId, @Param("delta") Integer delta);

    int updateUnlikeCount(@Param("articleId") Long articleId, @Param("delta") Integer delta);

    int updateCollectCount(@Param("targetId") Long targetId, @Param("change") int change);

    List<ArticleVO> selectTopArticles();

    List<ArticleVO> selectAuthorTopArticles(@Param("userId") Long authorUserId);

    List<ArticleVO> selectAuthorLatestArticles(@Param("userId") Long authorUserId);

    List<AuthorMonthlyArticleVO> selectMonthlyArticleCount(
            @Param("authorId") Long authorId,
            @Param("year") Integer year
    );

    Integer selectYearArticleCount(
            @Param("authorId") Long authorId,
            @Param("year") Integer year
    );

    IPage<ArticleVO> selectRecommendedArticles(Page<ArticleVO> page,@Param("articleId") Long articleId);
}
