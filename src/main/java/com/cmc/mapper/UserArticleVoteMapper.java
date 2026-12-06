package com.cmc.mapper;

import com.cmc.entity.UserArticleVote;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author C
 * @since 2026-12-06
 */
public interface UserArticleVoteMapper extends BaseMapper<UserArticleVote> {

    UserArticleVote selectByUserIdAndArticleId(
            @Param("userId") Long userId,
            @Param("articleId") Long articleId
    );

    int insertVote(
            @Param("userId") Long userId,
            @Param("articleId") Long articleId,
            @Param("voteType") Integer voteType
    );

    int updateVoteType(
            @Param("id") Long id,
            @Param("voteType") Integer voteType
    );

}
