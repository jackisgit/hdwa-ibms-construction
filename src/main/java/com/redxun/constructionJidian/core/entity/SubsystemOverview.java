/**
 * <pre>
 *
 * 描述：子系统概览实体类定义
 * 表:w_subsystem_overview
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-08-29 15:57:02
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
@TableName(value = "w_subsystem_overview")
public class SubsystemOverview extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SubsystemOverview() {
    }

    /**
     * 主键
     */
    @TableId(value = "ID_", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 类型编码
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;

    /**
     * 类型名称
     */
    @TableField(value = "CLASS_NAME_")
    private String className;
    /**
     * 组件颜色
     */
    @TableField(value = "COLOR_")
    private String color;
    /**
     * 创建人名称
     */
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    /**
     * 布局枚举
     */
    @TableField(value = "DATA_SOURCE_")
    private String dataSource;
    /**
     * 显示布局
     */
    @TableField(value = "DISPLAY_")
    private String display;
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
     * 组件名称
     */
    @TableField(value = "NAME_")
    private String name;
    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;
    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    /**
     * 外键
     */
    @TableField(value = "REF_ID_")
    private String refId;
    /**
     * 组件状态
     */
    @TableField(value = "SHOW_")
    private Integer show;
    /**
     * 组件排序
     */
    @TableField(value = "SORT_")
    private Integer sort;
    /**
     * 类型
     */
    @TableField(value = "TYPE_")
    private Integer type;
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



