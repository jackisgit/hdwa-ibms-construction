package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.tool.BeanUtil;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.log.annotation.AuditLog;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/infoPoint")
@Api(tags = "信息点定义表")
@ClassDefine(title = "信息点定义表", alias = "InfoPointController", path = "/constructionJidian/core/infoPoint", packages = "core", packageName = "项目构建-机电")
public class InfoPointController extends BaseController<InfoPoint> {

    @Resource
    InfoPointServiceImpl infoPointService;

    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseService getBaseService() {
        return infoPointService;
    }

    @Override
    public String getComment() {
        return "信息点定义表";
    }

    /**
     * 获取慧云显示信息点
     *
     * @param projectId
     * @param classCode
     * @return
     * @throws Exception
     */
    @RequestMapping({"/listByParamHuiyun"})
    public JsonResult<InfoPoint> listByParamHuiyun(@RequestParam @NotBlank(message = "请选择项目") String projectId, String classCode) throws Exception {
        InfoPointDto infoPointDto = new InfoPointDto();
        infoPointDto.setClassCode(classCode);
        infoPointDto.setProjectId(projectId);
        List<InfoPoint> infoPoints = infoPointService.listByInfoPointDto(infoPointDto);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(infoPoints);
        return jsonResult;
    }

    @RequestMapping({"/exportExcel"})
    public void exportExcel(String projectId, String classCode, String code, String name, HttpServletResponse res) {
        infoPointService.exportExcel(projectId, classCode, code, name, res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file,
                                  @RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        // 先将excel数据转换为list集合数据
        List<InfoPoint> list = FileUtil.importExcel(file, 1, 1, InfoPoint.class);
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }
        return infoPointService.importExcel(list, projectId);
    }

    @RequestMapping({"/importList"})
    public JsonResult importList(@RequestParam List<InfoPoint> list,
                                 @RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        return infoPointService.importExcel(list, projectId);
    }

    /**
     * 根据项目id和类型编码获取已绑定和待绑定点位
     *
     * @param projectId
     * @param classCode
     * @return
     * @throws Exception
     */
    @RequestMapping({"/listByParams"})
    public JsonResult<InfoPoint> listByParams(@RequestParam @NotBlank(message = "请选择项目") String projectId,
                                              @RequestParam @NotBlank(message = "请选择类型") String classCode) throws Exception {
        Map<String, List<InfoPointBasicObjectParamDto>> map = basicObjectParamService.buildParamOrInfoPoint(
                projectId, null, null, classCode, false);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(map);
        return jsonResult;
    }

    /**
     * 保存
     *
     * @param entity
     * @param validResult
     * @return
     * @throws Exception
     */
    @MethodDefine(title = "保存数据", path = "/saveAll", method = HttpMethodConstants.POST, params = {@ParamDefine(title = "实体数据JSON", varName = "entity")})
    @ApiOperation(value = "保存数据", notes = "根据提交的业务JSON数据保存业务数据记录")
    @AuditLog(operation = "保存数据")
    @PostMapping({"/saveOrUpdate"})
    public JsonResult saveOrUpdate(@Validated @ApiParam @RequestBody InfoPoint entity, BindingResult validResult, String projectId) throws Exception {
        if (validResult.hasErrors()) {
            final List<ObjectError> objectErrors = validResult.getAllErrors();
            String msg = "";
            for (int i = 0; i < objectErrors.size(); i++) {
                msg += objectErrors.get(i).getDefaultMessage() + ";";
            }
            return JsonResult.Fail(msg);
        }
        JsonResult result;
        Serializable pkId = entity.getPkId();
        String str = "";
        String operation = "";

        String fieldInfo;
        try {
            if (BeanUtil.isEmpty(pkId)) {
                fieldInfo = "添加" + this.getComment() + ":" + EntityUtil.getInfo(entity, true);
                entity.setParentId("0");
                this.getBaseService().save(entity);
                LogContext.put("PK", entity.getPkId());
                LogContext.put("action", "ADD");
                LogContext.put("detail", fieldInfo);
                str = "添加" + this.getComment() + "成功";
                operation = "添加" + this.getComment();
                LogContext.put("operation", operation);
            } else {
                InfoPoint oldEnt = (InfoPoint) this.getBaseService().get(pkId);
                fieldInfo = EntityUtil.getUpdInfo(oldEnt, entity);
                LogContext.put("action", "UPD");
                LogContext.put("PK", pkId);
                LogContext.put("detail", "更新" + this.getComment() + ":" + fieldInfo);
                if ("0".equals(entity.getProjectId())) {
                    infoPointService.updateInfoPointAndObjectParam(entity, projectId);
                } else {
                    this.getBaseService().update(entity);
                }
                str = "更新" + this.getComment() + "成功";
                operation = "更新" + this.getComment();
                LogContext.put("operation", operation);
            }
            result = JsonResult.getSuccessResult(str);
            result.setData(entity);
        } catch (Exception e) {
            log.error("保存数据异常", e);
            fieldInfo = ExceptionUtil.getExceptionMessage(e);
            if (BeanUtil.isEmpty(pkId)) {
                str = "添加" + this.getComment() + "失败!";
            } else {
                str = "更新" + this.getComment() + "失败!";
            }
            LogContext.put("operation", operation);
            LogContext.put("detail", fieldInfo);
            result = JsonResult.getFailResult(str);
            result.setData(fieldInfo);
        }

        return result;
    }

}

