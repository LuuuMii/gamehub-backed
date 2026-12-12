package com.cmc.controller;


import com.cmc.common.R;
import com.cmc.entity.ArticleComment;
import com.cmc.service.ArticleCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author C
 * @since 2025-10-22
 */
@RestController
@RequestMapping("/article-comment")
public class ArticleCommentController {

    @Autowired
    private ArticleCommentService articleCommentService;

    @GetMapping("/getArticleCommentByArticleId/{articleId}")
    public R getArticleCommentByArticleId(@PathVariable String articleId){
        return articleCommentService.getArticleCommentByArticleId(Long.valueOf(articleId));
    }

    @PostMapping("/addArticleComment")
    public R addArticleComment(@RequestBody ArticleComment articleComment){
        return articleCommentService.addArticleComment(articleComment);
    }

    @GetMapping("/getArticleComment/{articleId}/{userId}")
    public R getArticleComment(@PathVariable String articleId,
                               @PathVariable String userId){
        return articleCommentService.getArticleComment(Long.valueOf(articleId),Long.valueOf(userId));
    }

    @GetMapping("/articleComment/list")
    public R getArticleCommentList(@RequestParam("articleId") Long articleId,
                                   @RequestParam("pageNum") Integer pageNum,
                                   @RequestParam("pageSize") Integer pageSize){
        return articleCommentService.getArticleCommentList(articleId,pageNum,pageSize);
    }

    @GetMapping("/articleComment/replies")
    public R getArticleReplies(@RequestParam("parentId") Long parentId,
                               @RequestParam("pageNum") Integer pageNum,
                               @RequestParam("pageSize") Integer pageSize){
        return articleCommentService.getArticleReplies(parentId,pageNum,pageSize);
    }

}

