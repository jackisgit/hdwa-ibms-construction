package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Data
public class UserPermissionDto {
    /**
     * 用户id，多个用逗号隔开
     */
    @NotBlank(message = "请选择用户")
    private String userIds;
    /**
     * 角色id
     */
    @NotBlank(message = "请选择角色")
    private String roleId;
    /**
     * 项目id
     */
    private String projectId;
    /**
     * 组织id
     */
    private String orgId;

}
