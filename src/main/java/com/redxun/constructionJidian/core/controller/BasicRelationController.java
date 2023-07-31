package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.base.search.QueryFilter;
import com.redxun.common.base.search.QueryFilterBuilder;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.po.RelationCount;
import com.redxun.constructionJidian.core.service.BasicRelationServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationDetail;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * 关系维护
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicRelation")
@Api(tags = "w_basic_relation")
@ClassDefine(title = "w_basic_relation", alias = "BasicRelationController", path = "/constructionJidian/core/basicRelation", packages = "core", packageName = "子系统名称")
public class BasicRelationController extends BaseController<BasicRelation> {

    @Autowired
    BasicRelationServiceImpl basicRelationService;


    @Override
    public BaseService getBaseService() {
        return basicRelationService;
    }

    @Override
    public String getComment() {
        return "w_basic_relation";
    }

    /**
     * 根据关系类型分组统计（关系总览）
     *
     * @param projectId 项目id
     * @return
     */
    @RequestMapping("/groupByRelCode")
    public JsonPageResult groupByRelCode(@RequestParam String projectId) {
        List<RelationCount> data = basicRelationService.groupByRelCode(projectId);
        // todo 调用中台接口进行取并集返回给前端
        JsonPageResult result = new JsonPageResult();
        result.setData(data);
        result.setShow(false);
        return result;
    }

    @Override
    @PostMapping({"/query"})
    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            QueryFilter filter = QueryFilterBuilder.createQueryFilter(queryData);
            this.handleFilter(filter);
            IPage page = this.getBaseService().query(filter);
            // todo 查询中台项目构建的对象数据

            // todo 本项目和中台项目构建数据集取合集
            if (page == null) {
                return null;
            }
            List<RelationDetail> data = new ArrayList<>();
            for (Object obj : page.getRecords()) {
                BasicRelation basicRelation = JSON.parseObject(JSON.toJSONString(obj), BasicRelation.class);
                // todo 根据类型查询项目、建筑、空间、楼层、系统、设备等显示名称、类型等显示数据。
                RelationDetail relationDetail = RelationDetail.basicRelation2RelationDetail(basicRelation);
                data.add(relationDetail);
            }
            page.setRecords(data);
            this.handlePage(page);
            jsonResult.setPageData(page);
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception var10) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(var10));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(var10));
        }

        return jsonResult;
    }

    @RequestMapping({"/exportExcelByProjectIdAndRelCode"})
    public void exportExcelByProjectIdAndRelCode(@RequestParam String projectId, @RequestParam String relCode, String objectFrom, String objectTo, HttpServletResponse res) {
        List<RelationDetail> data = basicRelationService.listByProjectIdAndRelCode(projectId, relCode, objectFrom, objectTo);
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        //导出的excel的名称
        String fileName = "关系";
        FileUtil.exportExcel(data, fileName, fileName, RelationDetail.class, fileName + System.currentTimeMillis() + ".xlsx", res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult<RelationDetail> importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file, @RequestParam String projectId) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        return basicRelationService.importTotalBudgetStatisticsList(file, projectId);
    }

}

