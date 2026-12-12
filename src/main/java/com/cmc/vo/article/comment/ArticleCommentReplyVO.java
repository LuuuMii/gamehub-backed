package com.cmc.vo.article.comment;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ArticleCommentReplyVO {

    /**
     * 回复ID
     */
    private Long id;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 回复用户ID
     */
    private Long userId;

    /**
     * 回复用户昵称
     */
    private String nickname;

    /**
     * 回复用户头像
     */
    private String avatar;

    /**
     * 被回复用户ID
     */
    private Long replyToUserId;

    /**
     * 被回复用户昵称
     */
    private String replyToNickname;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 当前登录用户是否点赞
     */
    private Boolean isLike;

    /**
     * 回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}