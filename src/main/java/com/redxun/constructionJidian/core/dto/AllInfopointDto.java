package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import java.util.List;

@Data
public class AllInfopointDto {

    private String projectId;
    private String classCode;
    private String collectorCode;
    private String infopointCode;
    private String infopointName;
    private List<String> idList;
    private Integer pageNo;
    private Integer pageSize;
}
