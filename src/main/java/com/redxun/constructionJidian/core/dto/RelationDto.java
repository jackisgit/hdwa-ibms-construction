package com.redxun.constructionJidian.core.dto;

import lombok.Data;

/**
 * 关系
 *
 * @author 孙率众
 */
@Data
public class RelationDto {
    private String id;
    private String relCode;
    private String objFrom;
    private String objTo;
    private String projectId;
}
