package com.hdwa.constructionJidian.core.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Data
public class UserProjectDelDto {
    /**
     * 用户id，多个用逗号隔开
     */
    @NotBlank(message = "请选择用户")
    private String userIds;
    /**
     * 项目id
     */
    @NotBlank(message = "请选择项目")
    private String projectId;

    /**
     * 租户id
     */
    private String tenantId;

}
