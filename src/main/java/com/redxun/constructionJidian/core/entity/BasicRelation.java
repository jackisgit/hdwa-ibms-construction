/**
 * <pre>
 *
 * 描述：w_basic_relation实体类定义
 * 表:w_basic_relation
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-25 16:50:35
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
@TableName(value = "w_basic_relation")
public class BasicRelation extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public BasicRelation() {
    }

    //主键id
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    //公司ID
    @TableField(value = "COMPANY_ID_")
    private String companyId;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //图id
    @TableField(value = "GRAPH_CODE_")
    private String graphCode;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //主对象
    @TableField(value = "OBJECT_FROM_")
    private String objectFrom;
    //从对象
    @TableField(value = "OBJECT_TO_")
    private String objectTo;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //关系类型
    @TableField(value = "REL_CODE_")
    private String relCode;
    //状态
    @TableField(value = "STATUS_")
    private Integer status;
    //更新人名称
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    //版本号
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



