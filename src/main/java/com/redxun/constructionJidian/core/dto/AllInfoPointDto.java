package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import java.util.List;

/**
 * @author 孙率众
 */
@Data
public class AllInfoPointDto {

    private String projectId;
    private String classCode;
    private String collectorCode;
    private String infoPointCode;
    private String infoPointName;
    private List<String> idList;
    private Integer pageNo;
    private Integer pageSize;
}
