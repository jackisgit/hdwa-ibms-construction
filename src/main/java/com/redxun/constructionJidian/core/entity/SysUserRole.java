/**
 * <pre>
 *
 * 描述：用户和角色关系表实体类定义
 * 表:w_sys_user_role
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-09-14 08:57:57
 * 版权：万达
 * </pre>
 */
package com.redxun.constructionJidian.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_sys_user_role")
public class SysUserRole extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SysUserRole() {
    }

    /**
     * 主键
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;
    /**
     * 创建人名称
     */
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    /**
     * 流程实例ID
     */
    @TableField(value = "INST_ID_")
    private String instId;
    /**
     * 状态
     */
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;
    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    @NotBlank(message = "请选择项目")
    private String projectId;
    /**
     * 外键
     */
    @TableField(value = "REF_ID_")
    private String refId;
    /**
     * 角色id
     */
    @TableField(value = "ROLE_ID_")
    @NotBlank(message = "角色不能为空")
    private String roleId;
    /**
     * 更新人名称
     */
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    /**
     * 版本号
     */
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;
    /**
     * 用户id
     */
    @TableField(value = "USER_ID_")
    @NotBlank(message = "用户不能为空")
    private String userId;


    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }


    /**
     生成子表属性的Array List
     */

}



