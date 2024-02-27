/**
 * <pre>
 *
 * 描述：系统与设备类型实体类定义
 * 表:w_system_equipment_type
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-31 19:04:50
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
@TableName(value = "w_system_equipment_type")
public class SystemEquipmentType extends BaseExtEntity<java.lang.String> {

    //主键id
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;
    //编码
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //是否参与构建树，默认1参与
    @TableField(value = "IF_TREE_")
    private Integer ifTree;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //名称
    @TableField(value = "NAME_")
    private String name;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //类型
    @TableField(value = "TYPE_")
    private String type;
    //更新人名称
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    //版本号
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;
    //信科中心编码
    @TableField(value = "XKZX_CODE_")
    private String xkzxCode;
    //采集器系统编码
    @TableField(value = "EPC_SUBSYSTEM_")
    private String epcSubsystem;
    ////编码
    //@TableField(value = "BUSINESS_UNIT_")
    //private String businessUnit;

    @JsonCreator
    public SystemEquipmentType() {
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



