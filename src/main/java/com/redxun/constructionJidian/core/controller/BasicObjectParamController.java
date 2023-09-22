package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObjectParam")
@Api(tags = "对象点位（系统、空间、设备）")
@ClassDefine(title = "对象点位（系统、空间、设备）", alias = "BasicObjectParamController", path = "/constructionJidian/core/basicObjectParam", packages = "core", packageName = "子系统名称")
public class BasicObjectParamController extends BaseController<BasicObjectParam> {

    @Autowired
    BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseService getBaseService() {
        return basicObjectParamService;
    }

    @Override
    public String getComment() {
        return "对象点位（系统、空间、设备）";
    }

    @RequestMapping({"/exportExcelByParam"})
    public void exportExcelByParam(@RequestBody QueryData queryData, String collectorCode, String code, String name, HttpServletResponse res) {
        basicObjectParamService.exportExcelByParam(queryData, collectorCode, code, name, res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult<RelationDetailVo> importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file, @RequestParam String projectId) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        return basicObjectParamService.importExcel(file, projectId);
    }

    @RequestMapping({"/exportModel"})
    public void exportModel(HttpServletResponse res) {
        String fileName = "对象点位模板";
        FileUtil.exportExcel(new ArrayList<>(), fileName, fileName, BasicObjectParamVo.class, fileName + ".xlsx", res);
    }

    @RequestMapping({"/syncMultiple"})
    public JsonResult syncMultiple(String objectIds) throws Exception {
        basicObjectParamService.syncMultiple(objectIds);
        return JsonResult.Success("成功");
    }

    @RequestMapping({"/syncAll"})
    public JsonResult syncAll(@RequestParam String projectId, String classCode) throws Exception {
        basicObjectParamService.syncAll(projectId, classCode);
        return JsonResult.Success("成功");
    }

    @RequestMapping({"/syncSystemAll"})
    public JsonResult syncSystemAll(@RequestParam String projectId, String classCode) throws Exception {
        basicObjectParamService.syncSystemAll(projectId, classCode);
        return JsonResult.Success("成功");
    }

}

