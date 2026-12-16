package com.cmc.dto.article;

import com.cmc.dto.article.comment.TopCommentDTO;
import com.cmc.dto.user.ArticleUserStatusDTO;
import com.cmc.dto.user.AuthorDataDTO;
import com.cmc.dto.user.UserPublicDTO;
import com.cmc.entity.Article;
import com.cmc.vo.article.ArticleVO;
import com.cmc.vo.article.AuthorArticleStatisticsVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailDTO {

    // 文章信息
    private Article article;

    // 作者公开信息
    private UserPublicDTO author;

    // 作者统计数据
    private AuthorDataDTO authorData;

    // 当前用户交互状态
    private ArticleUserStatusDTO userStatus;

    // 获取热评数据
    private TopCommentDTO topCommentDTO;

    // 获取作者的热门文章(五篇)
    private List<ArticleVO> authorTopArticles;

    // 获取热门文章(展示五篇)
    private List<ArticleVO> topArticles;

    // 获取作者的热门五篇文章
    private List<ArticleVO> authorLatestArticles;

    // 获取作者近两年的文章数量 (今年按月计算 去年计算总量)
    private AuthorArticleStatisticsVO authorArticleStatisticsVO;

}
