/**
 * <pre>
 *
 * 描述：项目构建-机电——项目构建字典映射实体类定义
 * 表:w_construction_mapping
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-11-16 08:43:06
 * 版权：万达
 * </pre>
 */
package com.hdwa.constructionJidian.core.entity;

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
@TableName(value = "w_construction_mapping")
public class ConstructionMapping extends BaseExtEntity<java.lang.String> {

    /**
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;
    /**
     * 空间编码，例：ACCC
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    /**
     * 项目构建系统/设备类型编码，例：ACCC
     */
    @TableField(value = "CONSTRUCTION_CLASS_CODE_")
    private String constructionClassCode;
    /**
     * 项目构建类型编码，例：Snap，Guard
     */
    @TableField(value = "CONSTRUCTION_TYPE_")
    private String constructionType;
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
     * 空间名称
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
     * 项目构建-机电类型，例：Sp，Eq等
     */
    @TableField(value = "TYPE_")
    private String type;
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

    @JsonCreator
    public ConstructionMapping() {
    }

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }

}



