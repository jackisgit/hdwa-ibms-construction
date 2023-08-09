package com.redxun.constructionJidian.core.vo;

import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 空间
 *
 * @author 孙率众
 */
@Data
public class ObjectVo {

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
     * 信息点
     */
    private Map<String, List<BasicObjectParamVo>> infopoint;

    /**
     * 信息点
     */
    @Data
    public static class BasicObjectParamVo extends BasicObjectParam {
        /**
         * 列名
         */
        private String name;
        /**
         * 下拉框选项
         */
        private String dataSource;
    }
}
