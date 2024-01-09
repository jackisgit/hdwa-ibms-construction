package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.tool.BeanUtil;
import com.redxun.common.tool.StringUtils;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.service.BasicSystemServiceImpl;
import com.redxun.log.annotation.AuditLog;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicSystem")
@Api(tags = "系统表")
@ClassDefine(title = "系统表", alias = "BasicSystemController", path = "/constructionJidian/core/basicSystem", packages = "core", packageName = "项目构建-机电")
public class BasicSystemController extends BaseController<BasicSystem> {

    @Resource
    BasicSystemServiceImpl basicSystemService;


    @Override
    public BaseService getBaseService() {
        return basicSystemService;
    }

    @Override
    public String getComment() {
        return "系统表";
    }

    /**
     * 保存
     *
     * @param entity
     * @param validResult
     * @return
     * @throws Exception
     */
    @MethodDefine(title = "保存数据", path = "/saveAll", method = HttpMethodConstants.POST, params = {@ParamDefine(
            title = "实体数据JSON",
            varName = "entity"
    )}
    )
    @ApiOperation(value = "保存数据", notes = "根据提交的业务JSON数据保存业务数据记录")
    @AuditLog(operation = "保存数据")
    @Override
    @PostMapping({"/save"})
    public JsonResult save(@Validated @ApiParam @RequestBody BasicSystem entity, BindingResult validResult) throws Exception {
        if (validResult.hasErrors()) {
            final List<ObjectError> objectErrors = validResult.getAllErrors();
            String msg = "";
            for (int i = 0; i < objectErrors.size(); i++) {
                msg += objectErrors.get(i).getDefaultMessage() + ";";
            }
            return JsonResult.Fail(msg);
        }
        JsonResult result = null;
        Serializable pkId = entity.getPkId();
        String str = "";
        String operation = "";

        String fieldInfo;
        try {
            if (BeanUtil.isEmpty(pkId)) {
                fieldInfo = "添加" + this.getComment() + ":" + EntityUtil.getInfo(entity, true);
                entity.setId(entity.getProjectId().toLowerCase().replace("pj", "Sy")
                        + UUID.randomUUID().toString().replace("-", ""));
                entity.setStatus(0);
                this.getBaseService().insert(entity);
                LogContext.put("PK", entity.getPkId());
                LogContext.put("action", "ADD");
                LogContext.put("detail", fieldInfo);
                str = "添加" + this.getComment() + "成功";
                operation = "添加" + this.getComment();
                LogContext.put("operation", operation);
            } else {
                BasicSystem oldEnt = (BasicSystem) this.getBaseService().get(pkId);
                fieldInfo = EntityUtil.getUpdInfo(oldEnt, entity);
                LogContext.put("action", "UPD");
                LogContext.put("PK", pkId);
                LogContext.put("detail", "更新" + this.getComment() + ":" + fieldInfo);
                this.getBaseService().update(entity);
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

    /**
     * 删除
     *
     * @param ids 1,2
     * @return
     */
    @MethodDefine(title = "删除记录", path = "/del", method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "实体主键ID",
                    varName = "ids"
            )}
    )
    @ApiOperation(value = "ID删除记录", notes = "根据主键ID删除记录,parameters is {ids:'1,2'}")
    @AuditLog(operation = "删除记录")
    @Override
    @PostMapping({"/del"})
    public JsonResult del(@RequestParam("ids") String ids) {
        if (StringUtils.isEmpty(ids)) {
            return new JsonResult(false, "参数不能为空");
        }
        String[] list = ids.split(",");
        JsonResult result = JsonResult.getSuccessResult("删除" + this.getComment() + "成功!");
        LogContext.put("operation", "删除" + this.getComment());
        String detail = "";
        LogContext.put("action", "DEL");
        List<BasicSystem> BasicSystemList = new ArrayList<>();
        for (String id : list) {
            BasicSystem ent = (BasicSystem) this.getBaseService().get(id);
            ent.setStatus(1);
            BasicSystemList.add(ent);
            if (ent != null) {
                String fieldInfo = EntityUtil.getInfo(ent, false);
                detail = detail + fieldInfo + "\r\n";
            }
        }
        LogContext.put("detail", detail);
        basicSystemService.updateBatchById(BasicSystemList);
        return result;
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @Override
    @PostMapping({"/query"})
    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功!");
        jsonPageResult.setPageData(basicSystemService.list(queryData, true));
        return jsonPageResult;
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @PostMapping({"/queryNoParam"})
    public JsonPageResult queryNoParam(@RequestBody QueryData queryData) {
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功!");
        jsonPageResult.setPageData(basicSystemService.list(queryData, false));
        return jsonPageResult;
    }

    /**
     * 统计数量
     *
     * @param projectId
     * @return
     * @throws Exception
     */
    @RequestMapping({"/count"})
    public JsonResult count(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        final int count = basicSystemService.count(new LambdaQueryWrapper<BasicSystem>()
                .eq(BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0));
        return JsonResult.Success("成功").setData(count).setShow(false);
    }

    @PostMapping({"/querySwitchViews"})
    public JsonPageResult querySwitchViews(
            @RequestBody QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) throws Exception {
        return basicSystemService.listSwitchViews(queryData, collectorCode, infoPointCode, infoPointName);
    }

    /**
     * 查询详情
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByIds"})
    public JsonResult queryByIds(@RequestParam @NotBlank(message = "请选择系统") String ids) {
        return basicSystemService.getByIds(ids);
    }

    /**
     * 根据项目id查询
     *
     * @param projectId
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByProjectId"})
    public JsonResult queryByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        final List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>()
                .eq(BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0).orderByAsc(BasicSystem::getLocalId));
        return JsonResult.Success("成功").setData(basicSystems);
    }

}

