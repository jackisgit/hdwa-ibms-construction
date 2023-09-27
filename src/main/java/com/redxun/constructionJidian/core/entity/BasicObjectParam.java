/**
 * <pre>
 *
 * 描述：对象点位（系统、空间、设备）实体类定义
 * 表:w_basic_object_param
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-31 18:59:20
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


/**
 * @author 孙率众
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_basic_object_param")
public class BasicObjectParam extends BaseExtEntity<java.lang.String> {

    /**
     * 主键
     */
    @Excel(name = "对象点位id", orderNum = "6", width = 25)
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;
    /**
     * 信息点id
     */
    @TableField(value = "INFO_POINT_ID_")
    @Excel(name = "点位id", orderNum = "6", width = 25)
    @NotBlank(message = "请选择点位")
    private String infoPointId;
    /**
     * 信息点id
     */
    @TableField(value = "PROJECT_ID_")
    @NotBlank(message = "请选择项目")
    private String projectId;
    /**
     * 采集器编号，如果为空则向上查找。点位→(设备→)系统
     */
    @TableField(value = "COLLECTOR_CODE_")
    @Excel(name = "采集器编号", orderNum = "7", width = 25)
    private String collectorCode;
    /**
     * 创建人名称
     */
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    /**
     * 是否计算
     */
    @Excel(name = "是否计算", orderNum = "8", width = 25)
    @TableField(value = "IF_CALC_")
    private Integer ifCalc;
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
     * 对象id
     */
    @NotBlank(message = "对象不能为空")
    @TableField(value = "OBJECT_ID_")
    @Excel(name = "对象id", orderNum = "1", width = 25)
    private String objectId;
    /**
     * 运算符
     */
    @TableField(value = "OPERATOR_")
    @Excel(name = "运算符", orderNum = "9", width = 25)
    private String operator;
    /**
     * 参数
     */
    @TableField(value = "OPERATOR_PARAM_")
    @Excel(name = "参数", orderNum = "10", width = 25)
    private String operatorParam;
    /**
     * 控制语句
     */
    @Excel(name = "控制语句", orderNum = "11", width = 25)
    @TableField(value = "OPERATOR_CONTROL_")
    private String operatorControl;
    /**
     * 状态语句
     */
    @Excel(name = "状态语句", orderNum = "12", width = 25)
    @TableField(value = "OPERATOR_STATUS_")
    private String operatorStatus;
    /**
     * 子系统地址
     */
    @Excel(name = "子系统地址", orderNum = "13", width = 25)
    @TableField(value = "OUT_PARAM_ID_")
    private String outParamId;
    /**
     * 子系统地址
     */
    @Excel(name = "读数", orderNum = "14", width = 25)
    @TableField(value = "READING_")
    private String reading;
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

    @JsonCreator
    public BasicObjectParam() {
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



