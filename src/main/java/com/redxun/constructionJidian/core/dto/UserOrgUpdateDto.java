package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Data
public class UserOrgUpdateDto {
    /**
     * 用户id，多个用逗号隔开
     */
    @NotBlank(message = "请选择用户")
    private String userId;
    /**
     * 组织id
     */
    @NotBlank(message = "请选择组织")
    private String orgId;
    /**
     * 组织id
     */
    @NotBlank(message = "请选择组织")
    private String id;
    /**
     * 组织树
     */
    private String path;

}
