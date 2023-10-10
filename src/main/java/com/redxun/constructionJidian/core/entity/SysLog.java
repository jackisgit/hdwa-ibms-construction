/**
 * <pre>
 *
 * 描述：系统日志实体类定义
 * 表:sys_log
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-10-09 17:12:38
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
@TableName(value = "sys_log")
public class SysLog extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public SysLog() {
    }

    /**
     * 主键
     */
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    /**
     * 动作
     */
    @TableField(value = "ACTION_")
    private String action;
    /**
     * 应用名称
     */
    @TableField(value = "APP_NAME_")
    private String appName;
    /**
     * 业务类型
     */
    @TableField(value = "BUS_TYPE_")
    private String busType;
    /**
     * 类名
     */
    @TableField(value = "CLASS_NAME_")
    private String className;
    /**
     * 逻辑删除
     */
    @TableField(value = "DELETED_")
    private Integer deleted;
    /**
     * 日志明细
     */
    @TableField(value = "DETAIL_")
    private String detail;
    /**
     * 操作时长
     */
    @TableField(value = "DURATION_")
    private Integer duration;
    /**
     * 访问IP
     */
    @TableField(value = "IP_")
    private String ip;
    /**
     * 是否已恢复
     */
    @TableField(value = "IS_RESUME_")
    private String isResume;
    /**
     * 方法名
     */
    @TableField(value = "METHOD_NAME_")
    private String methodName;
    /**
     * 一级模块
     */
    @TableField(value = "MODULE_")
    private String module;
    /**
     * 操作
     */
    @TableField(value = "OPERATION_")
    private String operation;
    /**
     * 业务主键
     */
    @TableField(value = "PK_VALUE_")
    private String pkValue;
    /**
     * 子模块
     */
    @TableField(value = "SUB_MODULE_")
    private String subModule;
    /**
     * 操作用户
     */
    @TableField(value = "USER_NAME_")
    private String userName;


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



