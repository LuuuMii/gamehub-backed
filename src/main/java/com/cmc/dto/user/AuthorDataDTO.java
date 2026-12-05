package com.cmc.dto.user;

import lombok.Data;

@Data
public class AuthorDataDTO {

    private Integer articleCount;
    private Integer totalLikeCount;
    private Integer totalCollectCount;
    private Integer totalViewCount;

}
