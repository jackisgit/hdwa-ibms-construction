/**
 * <pre>
 *
 * 描述：w_basic_relation实体类定义
 * 表:w_basic_relation
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-31 19:00:07
 * 版权：万达
 * </pre>
 */
package com.redxun.constructionJidian.core.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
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
@TableName(value = "w_basic_relation")
public class BasicRelation extends BaseExtEntity<java.lang.String> {

    //主键id
    @TableId(value = "ID_", type = IdType.ASSIGN_ID)
    @Excel(name = "主键id", orderNum = "1", width = 25)
    private String id;
    //主对象
    @TableField(value = "OBJ_FROM_")
    @Excel(name = "主对象id", orderNum = "1", width = 25)
    @NotBlank(message = "主对象不能为空")
    private String objFrom;
    //从对象
    @TableField(value = "OBJ_TO_")
    @Excel(name = "从对象id", orderNum = "1", width = 25)
    @NotBlank(message = "从对象不能为空")
    private String objTo;
    //项目id
    @TableField(value = "PROJECT_ID_")
    @NotBlank(message = "请选择项目")
    private String projectId;
    //关系类型
    @TableField(value = "REL_CODE_")
    @Excel(name = "关系类型", orderNum = "1", width = 25)
    @NotBlank(message = "关系类型不能为空")
    private String relCode;
    /**
     * 逻辑删除 1删除 0未删除
     */
    @TableField(value = "STATUS_")
    private Integer status;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //更新人名称
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    //版本号
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;

    @JsonCreator
    public BasicRelation() {
    }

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



