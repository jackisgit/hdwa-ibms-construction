package com.redxun.constructionJidian.core.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 空间
 *
 * @author 孙率众
 */
@Data
public class SpaceVo {

    /**
     * 项目构建id
     */
    private String id;

    /**
     * 机电id
     */
    private String jidianId;

    /**
     * 空间类型名称
     */
    private String className;

    /**
     * 空间类型编码
     */
    private String classCode;

    /**
     * 空间名称
     */
    private String name;

    /**
     * 空间编码
     */
    private String code;

    /**
     * 所在楼层
     */
    private String floor;

    /**
     * 所在建筑
     */
    private String building;

    /**
     * 信息点
     */
    private Map<String, List<infopointVo>> infopoint;

    /**
     * 信息点
     */
    @Data
    public static class infopointVo {
        /**
         * 编码
         */
        private String code;
        /**
         * 名称
         */
        private String name;
        /**
         * 值
         */
        private String value;
        /**
         * 下拉框选项
         */
        private String dataSource;
    }
}
