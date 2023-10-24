package com.redxun.constructionJidian.core.vo;

import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 对象、信息点（已绑定点位）动静态对象数组
 *
 * @author 孙率众
 */
@Data
public class ObjectInfoPointListVo {

    /**
     * 机电id
     */
    private String id;

    /**
     * 项目id
     */
    private String projectId;

    /**
     * 类型名称
     */
    private String className;

    /**
     * 类型编码
     */
    private String classCode;

    /**
     * 名称
     */
    private String localName;

    /**
     * 编码
     */
    private String localId;

    /**
     * 所在楼层
     */
    private String floorName;

    /**
     * 所在建筑
     */
    private String buildingName;

    /**
     * 所在系统
     */
    private String systemName;

    /**
     * 整体运行参数
     */
    private String overallOperatingParameters;

    /**
     * 信息点
     */
    private Map<String, List<InfoPointBasicObjectParamDto>> infoPoint;

}
