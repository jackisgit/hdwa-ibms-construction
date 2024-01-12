package com.redxun.constructionJidian.core.dto;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 计算表达式
 */
@Data
public class ExpressionDto {

    private String id;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 表达式名称
     */
    private String expressionName;

    /**
     * 输出变量名
     */
    private String outputVariable;
    /**
     * 表达式值
     */
    private String expressionValue;
    /**
     * 变量
     */
    private JSONArray variable;

    /**
     * 条件
     */
    private JSONObject params;


    private Integer pageSize;

    private Integer pageNo;

}
