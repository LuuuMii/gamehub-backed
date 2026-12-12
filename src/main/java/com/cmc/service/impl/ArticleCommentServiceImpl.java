package com.cmc.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmc.common.R;
import com.cmc.entity.Article;
import com.cmc.entity.ArticleComment;
import com.cmc.entity.UserLikeRecord;
import com.cmc.entity.Users;
import com.cmc.enums.type.LikeTypeEnum;
import com.cmc.mapper.ArticleCommentMapper;
import com.cmc.mapper.ArticleMapper;
import com.cmc.mapper.UsersMapper;
import com.cmc.service.ArticleCommentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cmc.vo.ArticleCommentVO;
import com.cmc.vo.article.comment.AddArticleCommentVO;
import com.cmc.vo.article.comment.ArticleCommentDetailVO;
import com.cmc.vo.article.comment.ArticleCommentReplyVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author C
 * @since 2025-10-22
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ArticleCommentServiceImpl extends ServiceImpl<ArticleCommentMapper, ArticleComment> implements ArticleCommentService {

    @Autowired
    private ArticleCommentMapper articleCommentMapper;
    @Autowired
    private UsersMapper usersMapper;
    @Autowired
    private ArticleMapper articleMapper;


    @Override
    public R getArticleCommentByArticleId(Long articleId) {
        List<ArticleCommentVO> list = new ArrayList<>();

        List<ArticleComment> commentList = articleCommentMapper.selectList(new QueryWrapper<ArticleComment>()
                .eq("article_id", articleId)
                .eq("is_deleted", "0")
                .eq("status", "0")
                .orderByDesc("create_time"));

        if (commentList.isEmpty()) {
            return R.ok(list);
        }

        // 获取所有相关用户 id（包括评论人 + 被回复人）
        List<Long> userIds = commentList.stream()
                .flatMap(c -> Stream.of(c.getUserId(), c.getReplyUserId()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 查询用户信息
        List<Users> userList = usersMapper.selectList(new QueryWrapper<Users>().in("id", userIds));
        Map<Long, Users> userMap = userList.stream()
                .collect(Collectors.toMap(Users::getId, u -> u));

        // 获取父评论
        List<ArticleComment> parentCommentList = commentList.stream()
                .filter(comment -> comment.getParentId() == null)
                .collect(Collectors.toList());

        for (ArticleComment parent : parentCommentList) {
            ArticleCommentVO parentVO = new ArticleCommentVO();
            BeanUtils.copyProperties(parent, parentVO);
            Users user = userMap.get(parent.getUserId());
            parentVO.setUsername(user != null ? user.getNickname() : "未知用户");
            parentVO.setUserAvatar(user != null ? user.getAvatar() : "");

            // 获取子评论
            List<ArticleComment> children = commentList.stream()
                    .filter(comment -> parent.getId().equals(comment.getParentId()))
                    .collect(Collectors.toList());

            if (!children.isEmpty()) {
                List<ArticleCommentVO> childVOList = new ArrayList<>();
                for (ArticleComment child : children) {
                    ArticleCommentVO vo = new ArticleCommentVO();
                    BeanUtils.copyProperties(child, vo);

                    Users commentUser = userMap.get(child.getUserId());
                    vo.setUsername(commentUser != null ? commentUser.getNickname() : "未知用户");
                    vo.setUserAvatar(commentUser != null ? commentUser.getAvatar() : "");

                    if (child.getReplyUserId() != null) {
                        Users replyUser = userMap.get(child.getReplyUserId());
                        vo.setReplyUsername(replyUser != null ? replyUser.getNickname() : null);
                    }

                    childVOList.add(vo);
                }
                childVOList.sort(Comparator.comparing(ArticleCommentVO::getCreateTime));
                parentVO.setChildrenList(childVOList);
            }

            list.add(parentVO);
        }

        return R.ok(list);
    }

    @Override
    public R addArticleComment(ArticleComment articleComment) {
        if (!StpUtil.isLogin()){
            return R.error(401,"请重新登录!");
        }
        long userId = StpUtil.getLoginIdAsLong();
        articleComment.setUserId(userId);
        articleComment.setStatus("0");
        articleComment.setIsDeleted("0");
        articleComment.setLikeCount(0);
        articleCommentMapper.insert(articleComment);

        // 文章表 关于这篇文章 comment_count 记录
        UpdateWrapper<Article> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", articleComment.getArticleId());
        wrapper.setSql("comment_count = comment_count + 1");
        articleMapper.update(new Article(),wrapper);

        AddArticleCommentVO vo = new AddArticleCommentVO();
        vo.setCommentCount(articleMapper.selectOne(new QueryWrapper<Article>()
                .eq("id",articleComment.getArticleId())).getCommentCount());

        return R.ok("success",vo);

    }

    @Override
    public R getArticleComment(Long articleId, Long userId) {
        R result = getArticleCommentByArticleId(articleId);
        List<ArticleCommentVO> commentVOList = (List<ArticleCommentVO>) result.getData();
        // 获取当前用户 关于这个 评论的所有点赞信息

        // 获取到的数据 对 评论是否点赞进行判断
        for (ArticleCommentVO articleCommentVO : commentVOList) {

        }
        return null;
    }

    @Override
    public R getArticleCommentList(Long articleId, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            return R.error("分页参数异常");
        }

        if (pageSize == null || pageSize < 1) {
            return R.error("分页参数异常");
        }

        Long userId = StpUtil.isLogin()? StpUtil.getLoginIdAsLong() : null;

        Page<ArticleCommentDetailVO> page = new Page<>(pageNum, pageSize);

        IPage<ArticleCommentDetailVO> result = articleCommentMapper.selectMainComment(page,articleId,userId);
        List<ArticleCommentDetailVO> records = result.getRecords();

        for (ArticleCommentDetailVO record : records) {
            // 加载主评论下的回复评论  首次加载 五条
            Page<ArticleCommentReplyVO> replyVOPage = new Page<>(1, 5);
            IPage<ArticleCommentReplyVO> replyVOResult = articleCommentMapper.selectReplyComment(replyVOPage,record.getId(),userId);
            record.setReplies(replyVOResult.getRecords());
        }

        Integer allCommentCount = articleCommentMapper.selectCount(new QueryWrapper<ArticleComment>()
                .eq("article_id", articleId));

        Map<String,Object> map = new HashMap<>();
        map.put("record",records);
        map.put("total",result.getTotal());
        map.put("allCommentCount",allCommentCount);
        map.put("page",result.getCurrent());
        map.put("size",result.getSize());

        return R.ok(map);
    }

    @Override
    public R getArticleReplies(Long parentId, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            return R.error("分页参数异常");
        }

        if (pageSize == null || pageSize < 1) {
            return R.error("分页参数异常");
        }

        Long userId = StpUtil.isLogin()? StpUtil.getLoginIdAsLong() : null;

        Page<ArticleCommentReplyVO> replyVOPage = new Page<>(pageNum, pageSize);
        IPage<ArticleCommentReplyVO> replyVOResult = articleCommentMapper.selectReplyComment(replyVOPage,parentId,userId);

        Map<String,Object> map = new HashMap<>();
        map.put("record",replyVOResult.getRecords());
        map.put("total",replyVOResult.getTotal());
        map.put("page",replyVOResult.getCurrent());
        map.put("size",replyVOResult.getSize());


        return R.ok(map);
    }
}
