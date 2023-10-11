/**
 * <pre>
 *
 * 描述：项目构建映射实体类定义
 * 表:w_construction_mapping
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-08-08 14:39:14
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
@TableName(value = "w_construction_mapping")
public class ConstructionMapping extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public ConstructionMapping() {
    }

    /**
     * 主键ID
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /**
     * 空间编码
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    /**
     * 空间名称
     */
    @TableField(value = "NAME_")
    private String name;
    /**
     * 项目构建编码
     */
    @TableField(value = "CONSTRUCTION_CODE_")
    private String constructionCode;
    /**
     * 项目构建编码
     */
    @TableField(value = "SPACE_CODE_")
    private String spaceCode;
    /**
     * 外键
     */
    @TableField(value = "REF_ID_")
    private String refId;
    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID_")
    private String parentId;
    /**
     * 版本号
     */
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;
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
     * 创建人名称
     */
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    /**
     * 更新人名称
     */
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;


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



