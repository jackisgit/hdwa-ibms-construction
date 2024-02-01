/**
 * <pre>
 *
 * 描述：图片管理实体类定义
 * 表:w_photo
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-08-09 16:04:23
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

import java.io.Serializable;


/**
 * 计算表达式
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_expression")
public class Expression extends BaseExtEntity<String> implements Serializable {

    @JsonCreator
    public Expression() {
    }

    /**
     * 主键
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;

    /**
     * 表达式名称
     */
    @TableField(value = "EXPRESSION_NAME_")
    private String expressionName;

    /**
     * 输出变量名
     */
    @TableField(value = "OUTPUT_VARIABLE_")
    private String outputVariable;

    /**
     * 表达式值
     */
    @TableField(value = "EXPRESSION_VALUE_")
    private String expressionValue;

    /**
     * 变量
     */
    @TableField(value = "VARIABLE_")
    private String variable;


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
     * 外键
     */
    @TableField(value = "REF_ID_")
    private String refId;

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
        return null;
    }

    @Override
    public void setPkId(String pkId) {

    }
}



