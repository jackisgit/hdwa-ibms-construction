package com.redxun.constructionJidian.core.vo;

import lombok.Data;

/**
 * 关系统计
 *
 * @author 孙率众
 */
@Data
public class RelationCountVo {

    /**
     * 关系类型
     */
    private String relCode;

    /**
     * 数量
     */
    private Integer count;
}
