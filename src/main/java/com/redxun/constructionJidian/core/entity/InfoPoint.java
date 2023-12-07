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
    private String id;
    /**
     * 信息点编码,同类型下唯一,标准驼峰格式
     */
    @TableField(value = "CODE_")
    private String code;
    /**
     * 信息点名称
     */
    @TableField(value = "NAME_")
    private String name;
    /**
     * 类型编码
     */
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    /**
     * 项目id
     */
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    /**
     * 单位
     */
    @TableField(value = "UNIT_")
    private String unit;
    /**
     * 数据类型
     */
    @TableField(value = "DATA_TYPE_")
    private String dataType;
    /**
     * 数据源取值范围/枚举值清单等,根据dataType有不同的内容
     */
    @TableField(value = "DATA_SOURCE_")
    private String dataSource;
    /**
     * 信息点类型，1静态参数（基础参数）、2动态参数（设定参数、运行参数、事件记录）
     */
    @TableField(value = "TYPE_")
    private String type;
    /**
     * 信息点类型名称
     */
    @TableField(value = "TYPE_NAME_")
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
    private String sort;
    /**
     * 功能号
     */
    @TableField(value = "GNH_")
    private String gnh;
    /**
     * 项目构建是否显示
     */
    @TableField(value = "CONSTRUCTION_SHOW_")
    private String constructionShow;
    /**
     * 是否DMP
     */
    @TableField(value = "DMP_")
    private String dmp;
    /**
     * 慧云列表控制是否显示
     */
    @TableField(value = "HUIYUN_LIST_CONTROL_SHOW_")
    private String huiyunListControlShow;
    /**
     * 慧云是否显示
     */
    @TableField(value = "HUIYUN_SHOW_")
    private String huiyunShow;
    /**
     * 慧云批量控制是否显示
     */
    @TableField(value = "HUIYUN_BATCH_CONTROL_SHOW_")
    private String huiyunBatchControlShow;
    /**
     * 系统，多个用，隔开,边端使用
     */
    @TableField(value = "SYSTEM_")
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



