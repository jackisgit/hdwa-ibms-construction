/**
 * <pre>
 *
 * 描述：系统与设备类型实体类定义
 * 表:w_system_equipment_type
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-24 19:59:36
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
@TableName(value = "w_system_equipment_type")
public class SystemEquipmentType extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SystemEquipmentType() {
    }

    //主键id
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    //编码
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    private String instStatus;
    //名称
    @TableField(value = "NAME_")
    private String name;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //类型
    @TableField(value = "TYPE_")
    private String type;
    //信科中心编码
    @TableField(value = "XKZX_CODE_")
    private String xkzxCode;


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



