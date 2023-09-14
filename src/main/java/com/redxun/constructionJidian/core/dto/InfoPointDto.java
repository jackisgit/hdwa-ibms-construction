package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import java.util.List;

/**
 * @author 孙率众
 */
@Data
public class InfoPointDto {

    /**
     * 项目id
     */
    private String projectId;
    /**
     * 类型编码
     */
    private String classCode;
    /**
     * 类型编码
     */
    private String code;
    /**
     * 信息点名称
     */
    private String name;
    /**
     * 信息点类型，1静态参数（基础参数）、2动态参数（设定参数、运行参数、事件记录）
     */
    private Integer type;
    /**
     * 项目构建是否显示
     */
    private Integer constructionShow;
    /**
     * 是否DMP
     */
    private Integer dmp;
    /**
     * 慧云是否显示
     */
    private Integer huiyunShow;
    /**
     * 慧云批量控制是否显示
     */
    private Integer huiyunBatchControlShow;
    /**
     * 类型编码(in条件)
     */
    private List<String> classCodes;
}
