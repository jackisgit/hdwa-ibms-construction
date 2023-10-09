package com.redxun.constructionJidian.core.dto;

import lombok.Data;

/**
 * 关系
 *
 * @author 孙率众
 */
@Data
public class RelationDto {
    /**
     * 主键
     */
    private String id;
    /**
     * 关系类型
     */
    private String relCode;
    /**
     * 主对象id
     */
    private String objFrom;
    /**
     * 从对象id
     */
    private String objTo;
    /**
     * 项目id
     */
    private String projectId;
}
