package com.cmc.service.impl;

import com.cmc.common.R;
import com.cmc.entity.Article;
import com.cmc.entity.UserArticleVote;
import com.cmc.mapper.ArticleMapper;
import com.cmc.mapper.UserArticleVoteMapper;
import com.cmc.service.UserArticleVoteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cmc.vo.article.ArticleVoteVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author C
 * @since 2026-12-06
 */
@Service
public class UserArticleVoteServiceImpl extends ServiceImpl<UserArticleVoteMapper, UserArticleVote> implements UserArticleVoteService {

    @Autowired
    private UserArticleVoteMapper userArticleVoteMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R voteArticle(Long userId, Long articleId, Integer voteType) {
        // 1.参数校验
        if (articleId == null || voteType == null || (voteType != 1 && voteType != -1)){
            return R.error("参数错误");
        }

        // 2.查询文章
        Article article = articleMapper.selectByIdForUpdate(articleId);

        if (article == null){
            return R.error("文章不存在");
        }


        // 3. 查询用户当前投票记录
        UserArticleVote record =
                userArticleVoteMapper.selectByUserIdAndArticleId(
                        userId, articleId
                );

        // 4. 当前没有点赞记录
        Integer newVoteType;
        if (record == null) {

            userArticleVoteMapper.insertVote(userId, articleId, voteType);

            updateVoteCount(articleId, voteType, 1);

            newVoteType = voteType;
        }

        // 5. 当前点赞类型与请求类型相同，取消点赞
        else if (record.getVoteType().equals(voteType)) {

            userArticleVoteMapper.deleteById(record.getId());

            updateVoteCount(articleId, voteType, -1);

            newVoteType = null;
        }

        // 6. 当前点赞类型与请求类型不同，切换点赞
        else {

            Integer oldType = record.getVoteType();

            userArticleVoteMapper.updateVoteType(record.getId(), voteType);

            // 原来的类型数量减一
            updateVoteCount(articleId, oldType, -1);

            // 新的类型数量加一
            updateVoteCount(articleId, voteType, 1);

            newVoteType = voteType;
        }

        Article latestArticle = articleMapper.selectById(articleId);
        ArticleVoteVO articleVoteVO = new ArticleVoteVO();
        articleVoteVO.setVoteType(newVoteType);
        articleVoteVO.setLikeCount(latestArticle.getLikeCount());
        articleVoteVO.setUnlikeCount(latestArticle.getUnlikeCount());

        return R.ok("操作成功",articleVoteVO);
    }

    private void updateVoteCount(
            Long articleId,
            Integer voteType,
            Integer delta) {

        if (voteType == 1) {
            articleMapper.updateLikeCount(articleId, delta);
        } else {
            articleMapper.updateUnlikeCount(articleId, delta);
        }
    }

}
