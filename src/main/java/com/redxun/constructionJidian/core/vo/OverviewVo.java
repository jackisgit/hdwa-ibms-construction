package com.redxun.constructionJidian.core.vo;

import lombok.Data;

/**
 * 总览
 *
 * @author 孙率众
 */
@Data
public class OverviewVo {

    /**
     * 名称
     */
    private String name;

    /**
     * 已描点设备数量
     */
    private Integer equipmentDotted;

    /**
     * 设备总数
     */
    private Integer equipmentAll;

    /**
     * 已绑点点位
     */
    private Integer infopointTied;

    /**
     * 点位总数
     */
    private Integer infopointAll;

    /**
     * 非空值DMP点位
     */
    private Integer dmpNotNull;

    /**
     * DMP点位总数
     */
    private Integer dmpAll;

    /**
     * 在线状态
     */
    private Integer online;
}
