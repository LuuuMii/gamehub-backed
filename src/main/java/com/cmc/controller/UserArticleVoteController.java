package com.cmc.controller;


import cn.dev33.satoken.stp.StpUtil;
import com.cmc.common.R;
import com.cmc.dto.article.ArticleVoteDTO;
import com.cmc.service.UserArticleVoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author C
 * @since 2026-12-06
 */
@RestController
@RequestMapping("/user-article-vote")
public class UserArticleVoteController {

    @Autowired
    UserArticleVoteService userArticleVoteService;

    @PostMapping("/vote")
    public R voteArticle(@RequestBody ArticleVoteDTO dto){
        // 判断登录状态
        if (!StpUtil.isLogin()){
            return R.error(401,"请先登录!");
        }

        Long userId = StpUtil.getLoginIdAsLong();

        return userArticleVoteService.voteArticle(userId,dto.getArticleId(),dto.getVoteType());


    }

}

