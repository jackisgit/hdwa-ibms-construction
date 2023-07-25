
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
import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_basic_object")
public class BasicObject  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public BasicObject() {
    }

    //ID_
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;

    //对象类型编码
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    //编码
    @TableField(value = "CODE_")
    private String code;
    //公司ID
    @TableField(value = "COMPANY_ID_")
    private String companyId;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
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
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //对象状态:1有效,0无效
    @TableField(value = "STATUS_")
    private Integer status;
    //更新人名称
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    //版本号
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;
    //信科中心名称
    @TableField(value = "XKZX_NAME_")
    private String xkzxName;



    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }


    /**
    生成子表属性的Array List
    */

}



