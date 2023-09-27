package com.redxun.constructionJidian.core.dto;

import lombok.Data;

/**
 * 关系
 *
 * @author 孙率众
 */
@Data
public class ObjectDto {
    /**
     * 名称
     */
    private String localName;
    /**
     * 类型
     */
    private String objType;
    /**
     * 项目id
     */
    private String projectId;
}
