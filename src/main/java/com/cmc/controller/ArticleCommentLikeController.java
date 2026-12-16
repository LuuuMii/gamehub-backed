package com.cmc.controller;


import cn.dev33.satoken.stp.StpUtil;
import com.cmc.common.R;
import com.cmc.entity.ArticleCommentLike;
import com.cmc.service.ArticleCommentLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author C
 * @since 2026-12-10
 */
@RestController
@RequestMapping("/article-comment-like")
public class ArticleCommentLikeController {

    @Autowired
    private ArticleCommentLikeService articleCommentLikeService;

    @PostMapping("/toggleCommentLike/{commentId}")
    public R toggleCommentLike(@PathVariable("commentId") Long commentId) {
        if (!StpUtil.isLogin()){
            return R.error(401,"请重新登录!");
        }
        return articleCommentLikeService.toggleCommentLike(commentId);

    }


}

