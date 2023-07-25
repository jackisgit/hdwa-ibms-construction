
/**
 * <pre>
 *
 * 描述：对象点位（系统、空间、设备）实体类定义
 * 表:w_basic_object_param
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
@TableName(value = "w_basic_object_param")
public class BasicObjectParam  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public BasicObjectParam() {
    }

    //主键
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;

    //采集器编号，如果为空则向上查找。点位→(设备→)系统
    @TableField(value = "COLLECT_CODE_")
    private String collectCode;
    //公司ID
    @TableField(value = "COMPANY_ID_")
    private String companyId;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //是否计算
    @TableField(value = "IF_CALC_")
    private String ifCalc;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //设备id
    @TableField(value = "OBJECT_ID_")
    private String objectId;
    //运算符
    @TableField(value = "OPERATOR")
    private String operator;
    //参数
    @TableField(value = "OPERATOR_PARAM_")
    private String operatorParam;
    //控制语句
    @TableField(value = "OPRATOR_CONTROL_")
    private String opratorControl;
    //状态语句
    @TableField(value = "OPRATOR_STATUS_")
    private String opratorStatus;
    //子系统地址
    @TableField(value = "OUT_PARAM_ID_")
    private String outParamId;
    //点位id
    @TableField(value = "PARAM_ID_")
    private String paramId;
    //点位名称
    @TableField(value = "PARAM_NAME_")
    private String paramName;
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



