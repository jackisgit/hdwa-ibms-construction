/**
 * <pre>
 *
 * 描述：系统表实体类定义
 * 表:w_basic_system
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-08-08 17:08:05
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
@TableName(value = "w_basic_system")
public class BasicSystem extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public BasicSystem() {
    }

    /**
     * 主键id
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /**
     * 编码
     */
    @TableField(value = "LOCAL_ID_")
    private String localId;
    /**
     * 名称
     */
    @TableField(value = "LOCAL_NAME_")
    private String localName;
    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    /**
     * 对象类型编码
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    /**
     * 整体参数概览
     */
    @TableField(value = "OVERALL_OPERATING_PARAMETERS_")
    private String overallOperatingParameters;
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
    /**
     * 逻辑删除字段,1删除0正常
     */
    @TableField(value = "STATUS_")
    private Integer status;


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



