package com.hdwa.constructionJidian.core.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Data
public class UserOrgDelDto {
    /**
     * 用户id，多个用逗号隔开
     */
    @NotBlank(message = "请选择用户")
    private String userIds;
    /**
     * 组织id
     */
    @NotBlank(message = "请选择用户组织")
    private String jdUserOrgIds;

    /**
     * 租户id
     */
    @NotBlank(message = "租户id")
    private String tenantId;
}
