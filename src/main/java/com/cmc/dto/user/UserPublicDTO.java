package com.cmc.dto.user;



import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class UserPublicDTO {

    private Long id;

    private String nickname;

    private String avatar;

    private String gender;

    private Integer fansCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
