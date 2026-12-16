package com.cmc.service;

import com.cmc.common.R;
import com.cmc.entity.ArticleCommentLike;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author C
 * @since 2026-12-10
 */
public interface ArticleCommentLikeService extends IService<ArticleCommentLike> {


    R toggleCommentLike(Long commentId);
}
