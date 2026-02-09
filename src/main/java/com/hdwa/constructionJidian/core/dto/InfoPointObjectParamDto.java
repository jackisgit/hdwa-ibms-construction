package com.hdwa.constructionJidian.core.dto;

import lombok.Data;

/**
 * @author 孙率众
 */
@Data
public class InfoPointObjectParamDto extends InfoPointDto {

    private String objectId;

    private String collectorCode;

    private String localId;

    private String localName;
}
