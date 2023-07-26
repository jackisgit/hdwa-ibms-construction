/**
 * <pre>
 *
 * 描述：对象实例表实体类定义
 * 表:w_basic_object
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-25 17:01:27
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
@TableName(value = "w_basic_object")
public class BasicObject extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public BasicObject() {
    }

    //ID_
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    //对象类型编码
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    //编码
    @TableField(value = "CODE_")
    private String code;
    //名称
    @TableField(value = "NAME_")
    private String name;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //信科中心名称
    @TableField(value = "XKZX_NAME_")
    private String xkzxName;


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



