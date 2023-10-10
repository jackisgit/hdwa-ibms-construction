/**
 * <pre>
 *
 * 描述：子系统概览组件配置实体类定义
 * 表:w_subsystem_overview_component
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-08-29 15:57:02
 * 版权：万达
 * </pre>
 */
package com.redxun.constructionJidian.core.dto;

import lombok.Data;


/**
 * @author 孙率众
 */
@Data
public class SubsystemOverviewModuleDto {

    /**
     * 主键
     */
    private String id;
    /**
     * 外键id
     */
    private String fkId;
    /**
     * 类型编码
     */
    private String classCode;
    /**
     * 类型名称
     */
    private String className;
    /**
     * 显示名称
     */
    private String name;
    /**
     * 是否显示
     */
    private Integer show;
    /**
     * 子系统概览id
     */
    private String subsystemOverviewId;

}



