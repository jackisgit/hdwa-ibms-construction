package com.hdwa.constructionJidian.core.util;

import com.hdwa.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.common.base.entity.JsonPage;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.util.CollectionUtils;

import java.util.List;

public class CommonUtil {

    /**
     * 手动分页
     *
     * @param list
     * @param pageNo
     * @param pageSize
     * @return
     */
    public static JsonPage page(List list, int pageNo, int pageSize) {
        // 一共多少条记录
        int totalRecord = list.size();
        if (totalRecord == 0) {
            return null;
        }
        // 一共多少页
        int totalPage = totalRecord % pageSize;
        if (totalPage > 0) {
            totalPage = totalRecord / pageSize + 1;
        } else {
            totalPage = totalRecord / pageSize;
        }
        // 当前第几页数据
        int currentPage = totalPage < pageNo ? totalPage : pageNo;
        // 起始索引
        int fromIndex = pageSize * (currentPage - 1);
        // 结束索引
        int toIndex = pageSize * currentPage > totalRecord ? totalRecord : pageSize * currentPage;
        List<T> pageList = list.subList(fromIndex, toIndex);
        JsonPage jsonPage = new JsonPage(
                Long.valueOf(pageSize), Long.valueOf(pageNo), Long.valueOf(totalRecord), Long.valueOf(totalPage), pageList);
        return jsonPage;
    }

    /**
     * 通过类型和编码从数据库中获取映射的名称
     *
     * @param constructionMappings
     * @param constructionType
     * @param constructionClassCode
     * @return
     */
    public static ConstructionMapping getConstructionMapping(List<ConstructionMapping> constructionMappings,
                                                      String constructionType, String constructionClassCode) {
        if (CollectionUtils.isEmpty(constructionMappings)) {
            return null;
        }
        for (ConstructionMapping constructionMapping : constructionMappings) {
            if (constructionType.equalsIgnoreCase(constructionMapping.getConstructionType()) &&
                    constructionClassCode.equalsIgnoreCase(constructionMapping.getConstructionClassCode())) {
                return constructionMapping;
            }
        }
        return null;
    }
}
