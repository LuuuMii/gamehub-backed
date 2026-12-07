package com.cmc.dto.article.collection;

import lombok.Data;

import java.util.List;

@Data
public class CollectionUpdateDTO {

    // 收藏内容ID
    private Long targetId;

    // 内容类型：0文章 1视频
    private String targetType;

    // 最终选中的收藏夹ID集合
    private List<Long> folderIds;

}
