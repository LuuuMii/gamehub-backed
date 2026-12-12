package com.cmc.vo.article.comment;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ArticleCommentDetailVO {

    /**
     * 评论ID
     */
    private Long id;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 评论点赞数
     */
    private Integer likeCount;

    /**
     * 当前登录用户是否点赞
     */
    private Boolean isLike;

    /**
     * 回复总数
     */
    private Integer replyCount;

    /**
     * 当前已加载的回复列表（首次加载5条）
     */
    private List<ArticleCommentReplyVO> replies;

    /**
     * 评论创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}