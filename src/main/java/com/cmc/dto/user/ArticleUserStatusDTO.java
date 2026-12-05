package com.cmc.dto.user;

import lombok.Data;

@Data
public class ArticleUserStatusDTO {

    // 文章交互
    private Boolean isLikeArticle = false;

    private Boolean isUnlikeArticle = false;

    private Boolean isCollectArticle = false;

    // 作者交互
    private Boolean isFollowAuthor = false;

    // 权限判断
    private Boolean isAuthor = false;

}
