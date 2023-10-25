package com.redxun.constructionJidian.core.dto;

import lombok.Data;

/**
 * @author 孙率众
 */
@Data
public class BasicObjectParamInfoPointDto {

    /**
     * 信息点类型
     */
    private String type;

    /**
     * 信息点编码
     */
    private String code;

    /**
     * 功能号
     */
    private String gnh;

    /**
     * 子系统地址
     */
    private String outParamId;
}
