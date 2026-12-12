package com.cmc.vo.user;

import lombok.Data;

@Data
public class UserFollowRecordVO {

    // 是否关注了
    private Boolean isFollow;

    // 关注量
    private Integer followCount;

    // 粉丝数
    private Integer fansCount;

}
