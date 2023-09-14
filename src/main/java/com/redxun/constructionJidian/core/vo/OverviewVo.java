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
    private int equipmentDotted;

    /**
     * 设备总数
     */
    private int equipmentAll;

    /**
     * 已绑点点位数量
     */
    private int infoPointTied;

    /**
     * 点位总数
     */
    private int infoPointAll;

    /**
     * 非空值DMP点位（采集到数据）
     */
    private int dmpNotNull;

    /**
     * DMP点位总数
     */
    private int dmpAll;

    /**
     * 在线状态
     */
    private int online;
}
