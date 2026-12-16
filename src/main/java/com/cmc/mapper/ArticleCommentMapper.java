package com.cmc.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmc.dto.article.comment.TopCommentDTO;
import com.cmc.entity.ArticleComment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmc.vo.article.ArticleVO;
import com.cmc.vo.article.comment.ArticleCommentDetailVO;
import com.cmc.vo.article.comment.ArticleCommentReplyVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author C
 * @since 2025-10-22
 */
public interface ArticleCommentMapper extends BaseMapper<ArticleComment> {

    Boolean isLikeComment(@Param("userId") Long userId, @Param("commentId") Long commentId);


    IPage<ArticleCommentDetailVO> selectMainComment(Page<ArticleCommentDetailVO> page, @Param("articleId") Long articleId, @Param("userId")Long userId);

    IPage<ArticleCommentReplyVO> selectReplyComment(Page<ArticleCommentReplyVO> replyVOPage,@Param("commentId") Long commentId, @Param("userId")Long userId);

    TopCommentDTO selectTopComment(@Param("articleId") Long articleId);

}
