package com.cmc.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cmc.common.R;
import com.cmc.entity.ArticleComment;
import com.cmc.entity.ArticleCommentLike;
import com.cmc.mapper.ArticleCommentLikeMapper;
import com.cmc.mapper.ArticleCommentMapper;
import com.cmc.service.ArticleCommentLikeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cmc.vo.article.comment.ArticleCommentLikeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author C
 * @since 2026-12-10
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ArticleCommentLikeServiceImpl extends ServiceImpl<ArticleCommentLikeMapper, ArticleCommentLike> implements ArticleCommentLikeService {

    @Autowired
    private ArticleCommentLikeMapper articleCommentLikeMapper;
    @Autowired
    private ArticleCommentMapper articleCommentMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public R toggleCommentLike(Long commentId) {

        Long userId = StpUtil.getLoginIdAsLong();

        // 查询是否已经点赞
        ArticleCommentLike record = articleCommentLikeMapper.selectOne(
                new LambdaQueryWrapper<ArticleCommentLike>()
                        .eq(ArticleCommentLike::getUserId, userId)
                        .eq(ArticleCommentLike::getCommentId, commentId)
        );

        boolean isLiked;

        if (record != null) {
            // 已经点赞，取消点赞
            articleCommentLikeMapper.deleteById(record.getId());

            // 点赞数 -1
            UpdateWrapper<ArticleComment> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", commentId);
            updateWrapper.setSql("like_count = GREATEST(like_count - 1, 0)");

            articleCommentMapper.update(new ArticleComment(), updateWrapper);

            isLiked = false;

        } else {
            // 没有点赞，新增点赞记录
            ArticleCommentLike articleCommentLike = new ArticleCommentLike();
            articleCommentLike.setCommentId(commentId);
            articleCommentLike.setUserId(userId);

            articleCommentLikeMapper.insert(articleCommentLike);

            // 点赞数 +1
            UpdateWrapper<ArticleComment> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", commentId);
            updateWrapper.setSql("like_count = like_count + 1");

            articleCommentMapper.update(new ArticleComment(), updateWrapper);

            isLiked = true;
        }

        // 查询最新点赞数
        ArticleComment comment = articleCommentMapper.selectById(commentId);

        ArticleCommentLikeVO vo = new ArticleCommentLikeVO();
        vo.setIsLiked(isLiked);
        vo.setLikeCount(comment.getLikeCount());

        return R.ok(vo);
    }
}
