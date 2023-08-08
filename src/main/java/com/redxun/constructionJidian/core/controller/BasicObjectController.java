package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.IUser;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.tool.BeanUtil;
import com.redxun.common.tool.StringUtils;
import com.redxun.common.utils.ContextUtil;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.BasicObjectServiceImpl;
import com.redxun.constructionJidian.core.service.InfopointServiceImpl;
import com.redxun.constructionJidian.core.vo.ObjectVo;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObject")
@Api(tags = "对象实例表")
@ClassDefine(title = "对象实例表", alias = "BasicObjectController", path = "/constructionJidian/core/basicObject", packages = "core", packageName = "子系统名称")
public class BasicObjectController extends BaseController<BasicObject> {

    @Autowired
    BasicObjectServiceImpl basicObjectService;

    @Autowired
    BasicObjectParamServiceImpl basicObjectParamService;

    @Autowired
    InfopointServiceImpl infopointService;

    @Override
    public BaseService getBaseService() {
        return basicObjectService;
    }

    @Override
    public String getComment() {
        return "对象实例表";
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
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            Map<String, String> params = queryData.getParams();
            //参数转换
            QueryData mdQueryData = new QueryData();
            BeanUtils.copyProperties(queryData, mdQueryData);
            Map<String, String> mdParams = mdQueryData.getParams();
            mdParams.put("jdProjectId", params.get("projectId"));
            mdParams.put("buildingId", params.get("buildingId"));
            mdParams.put("floorId", params.get("floorId"));
            IUser currentUser = ContextUtil.getCurrentUser();
            mdParams.put("tenantId", currentUser.getTenantId());
            mdParams.put("objType", "snap,guard");
            jsonResult = basicObjectService.listByParam(mdQueryData);
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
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
    @Override
    @PostMapping({"/save"})
    public JsonResult save(@Validated @ApiParam @RequestBody BasicObject entity, BindingResult validResult) throws Exception {
        if (validResult.hasErrors()) {
            return JsonResult.Fail("参数校验失败");
        }
        JsonResult result = null;
        Serializable pkId = entity.getPkId();
        String str = "";
        String operation = "";

        String fieldInfo;
        try {
            if (BeanUtil.isEmpty(pkId)) {
                fieldInfo = "添加" + this.getComment() + ":" + EntityUtil.getInfo(entity, true);
                entity.setStatus(0);
                this.getBaseService().insert(entity);
                LogContext.put("PK", entity.getPkId());
                LogContext.put("action", "ADD");
                LogContext.put("detail", fieldInfo);
                str = "添加" + this.getComment() + "成功";
                operation = "添加" + this.getComment();
                LogContext.put("operation", operation);
            } else {
                BasicObject oldEnt = (BasicObject) this.getBaseService().get(pkId);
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
    @Override
    @PostMapping({"del"})
    public JsonResult del(@RequestParam("ids") String ids) {
        if (StringUtils.isEmpty(ids)) {
            return new JsonResult(false, "参数不能为空");
        }
        List<String> list = Arrays.asList(ids.split(","));
        JsonResult result = JsonResult.getSuccessResult("删除" + this.getComment() + "成功!");
        LogContext.put("operation", "删除" + this.getComment());
        String detail = "";
        LogContext.put("action", "DEL");
        List<BasicObject> basicObjectList = new ArrayList<>();
        for (String id : list) {
            BasicObject ent = (BasicObject) this.getBaseService().get(id);
            ent.setStatus(1);
            basicObjectList.add(ent);
            if (ent != null) {
                String fieldInfo = EntityUtil.getInfo(ent, false);
                detail = detail + fieldInfo + "\r\n";
            }
        }
        LogContext.put("detail", detail);
        basicObjectService.updateBatchById(basicObjectList);
        return result;
    }

    /**
     * 查询详情
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByIds"})
    public JsonResult queryByIds(@RequestParam String ids) {
        JsonResult jsonResult = new JsonResult();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            List<ObjectVo> list = basicObjectService.getByIds(ids);
            jsonResult.setData(list);
            jsonResult.setMessage("查询成功");
            jsonResult.setShow(false);
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

}

