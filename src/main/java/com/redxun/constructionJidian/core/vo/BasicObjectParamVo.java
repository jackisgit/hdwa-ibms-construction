package com.redxun.constructionJidian.core.vo;

import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import lombok.Data;

/**
 * 信息点
 */
@Data
public class BasicObjectParamVo extends BasicObjectParam {
    /**
     * 列名
     */
    private String name;
    /**
     * 下拉框选项
     */
    private String dataSource;
}
