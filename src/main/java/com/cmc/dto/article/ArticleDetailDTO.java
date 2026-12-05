package com.cmc.dto.article;

import com.cmc.dto.user.ArticleUserStatusDTO;
import com.cmc.dto.user.AuthorDataDTO;
import com.cmc.dto.user.UserPublicDTO;
import com.cmc.entity.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailDTO {

    // 文章信息
    private Article article;

    // 作者公开信息
    private UserPublicDTO author;

    // 作者统计数据
    private AuthorDataDTO authorData;

    // 当前用户交互状态
    private ArticleUserStatusDTO userStatus;
}
