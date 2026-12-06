package com.cmc.service;

import com.cmc.common.R;
import com.cmc.entity.UserArticleVote;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author C
 * @since 2026-12-06
 */
public interface UserArticleVoteService extends IService<UserArticleVote> {

    R voteArticle(Long userId, Long articleId, Integer voteType);
}
