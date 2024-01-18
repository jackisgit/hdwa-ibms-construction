package com.redxun.constructionJidian.core.util;

import com.redxun.common.base.entity.JsonPage;
import org.apache.poi.ss.formula.functions.T;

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
}
