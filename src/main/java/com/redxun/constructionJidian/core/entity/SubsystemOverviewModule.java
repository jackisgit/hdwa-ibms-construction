/**
 * <pre>
 *
 * 描述：子系统概览组件配置实体类定义
 * 表:w_subsystem_overview_module
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-10-09 17:12:38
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


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_subsystem_overview_module")
public class SubsystemOverviewModule extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SubsystemOverviewModule() {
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
     * 外键id
     */
    @TableField(value = "FK_ID_")
    private String fkId;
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
     * 显示名称
     */
    @TableField(value = "NAME_")
    private String name;
    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;
    /**
     * 外键
     */
    @TableField(value = "REF_ID_")
    private String refId;
    /**
     * 是否显示
     */
    @TableField(value = "SHOW_")
    private Integer show;
    /**
     * 子系统概览id
     */
    @TableField(value = "SUBSYSTEM_OVERVIEW_ID_")
    private String subsystemOverviewId;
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



