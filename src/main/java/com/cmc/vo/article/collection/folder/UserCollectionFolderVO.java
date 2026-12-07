package com.cmc.vo.article.collection.folder;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class UserCollectionFolderVO {

    private Long id;

    private Long userId;

    private String name;

    private String description;

    private Integer targetCount;

    private String isDefault;

    private String visibility;

    private boolean isCollected = false;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;

}
