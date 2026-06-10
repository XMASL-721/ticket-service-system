package com.ticket.auth.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("登录响应")
public class LoginVO {

    @ApiModelProperty("访问Token")
    private String accessToken;

    @ApiModelProperty("Token类型")
    private String tokenType;

    @ApiModelProperty("过期时间（秒）")
    private Long expiresIn;

    @ApiModelProperty("用户信息")
    private UserVO user;
}
