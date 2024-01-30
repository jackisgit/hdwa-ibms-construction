/**
 * <pre>
 *
 * 描述：信息点定义表实体类定义
 * 表:w_infoPoint
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-09-04 16:11:36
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


/**
 * @author 孙率众
 */
@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_info_point")
public class InfoPoint extends BaseExtEntity<java.lang.String> {

    /**
     * 主键
     */
    @TableId(value = "ID_", type = IdType.ASSIGN_ID)
    @Excel(name = "主键id", orderNum = "1", width = 25)
    private String id;
    /**
     * 信息点编码,同类型下唯一,标准驼峰格式
     */
    @TableField(value = "CODE_")
    @Excel(name = "信息点编码", orderNum = "2", width = 25)
    private String code;
    /**
     * 信息点名称
     */
    @TableField(value = "NAME_")
    @Excel(name = "信息点名称", orderNum = "3", width = 25)
    private String name;
    /**
     * 类型编码
     */
    @TableField(value = "CLASS_CODE_")
    @Excel(name = "类型编码", orderNum = "4", width = 25)
    private String classCode;
    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    @Excel(name = "项目id", orderNum = "5", width = 25)
    private String projectId;
    /**
     * 单位
     */
    @TableField(value = "UNIT_")
    @Excel(name = "单位", orderNum = "6", width = 25)
    private String unit;
    /**
     * 数据类型
     */
    @TableField(value = "DATA_TYPE_")
    @Excel(name = "数据类型", orderNum = "7", width = 25)
    private String dataType;
    /**
     * 数据源取值范围/枚举值清单等,根据dataType有不同的内容
     */
    @TableField(value = "DATA_SOURCE_")
    @Excel(name = "数据源取值范围", orderNum = "8", width = 25)
    private String dataSource;
    /**
     * 信息点类型，1静态参数（基础参数）、2动态参数（设定参数、运行参数、事件记录）
     */
    @TableField(value = "TYPE_")
    @Excel(name = "信息点类型", orderNum = "9", width = 25)
    private String type;
    /**
     * 信息点类型名称
     */
    @TableField(value = "TYPE_NAME_")
    @Excel(name = "信息点类型名称", orderNum = "10", width = 25)
    private String typeName;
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
     * 排序
     */
    @TableField(value = "SORT_")
    @Excel(name = "排序", orderNum = "11", width = 25)
    private String sort;
    /**
     * 功能号
     */
    @TableField(value = "GNH_")
    @Excel(name = "功能号", orderNum = "12", width = 25)
    private String gnh;
    /**
     * 项目构建是否显示
     */
    @TableField(value = "CONSTRUCTION_SHOW_")
    @Excel(name = "项目构建是否显示", orderNum = "12", width = 25)
    private String constructionShow;
    /**
     * 是否DMP
     */
    @TableField(value = "DMP_")
    @Excel(name = "是否DMP", orderNum = "13", width = 25)
    private String dmp;
    /**
     * 慧云列表控制是否显示
     */
    @TableField(value = "HUIYUN_LIST_CONTROL_SHOW_")
    @Excel(name = "慧云列表控制是否显示", orderNum = "14", width = 25)
    private String huiyunListControlShow;
    /**
     * 慧云是否显示
     */
    @TableField(value = "HUIYUN_SHOW_")
    @Excel(name = "慧云是否显示", orderNum = "15", width = 25)
    private String huiyunShow;
    /**
     * 慧云批量控制是否显示
     */
    @TableField(value = "HUIYUN_BATCH_CONTROL_SHOW_")
    @Excel(name = "慧云批量控制是否显示", orderNum = "16", width = 25)
    private String huiyunBatchControlShow;
    /**
     * 系统，多个用，隔开,边端使用
     */
    @TableField(value = "SYSTEM_")
    @Excel(name = "系统", orderNum = "17", width = 25)
    private String system;

    @JsonCreator
    public InfoPoint() {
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



