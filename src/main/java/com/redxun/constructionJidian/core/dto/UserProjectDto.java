package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Data
public class UserProjectDto {
    /**
     * 用户id，多个用逗号隔开
     */
    @NotBlank(message = "请选择用户")
    private String userIds;
    /**
     * 角色id
     */
    @NotBlank(message = "请选择角色")
    private String roleIds;
    /**
     * 项目id
     */
    @NotBlank(message = "请选择项目")
    private String projectId;
//    /**
//     * 组织id
//     */
//    @NotBlank(message = "请选择组织")
//    private String orgId;

}
