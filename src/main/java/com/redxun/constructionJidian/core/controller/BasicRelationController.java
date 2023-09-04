package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.base.search.QueryFilter;
import com.redxun.common.base.search.QueryFilterBuilder;
import com.redxun.common.tool.BeanUtil;
import com.redxun.common.tool.StringUtils;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.constants.RelationModel;
import com.redxun.constructionJidian.core.dto.RelationDto;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.service.BasicRelationServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationCountVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.*;

/**
 * 关系维护
 *
 * @author 孙率众
 */
@Valid
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicRelation")
@Api(tags = "w_basic_relation")
@ClassDefine(title = "w_basic_relation", alias = "BasicRelationController", path = "/constructionJidian/core/basicRelation", packages = "core", packageName = "子系统名称")
public class BasicRelationController extends BaseController<BasicRelation> {

    /**
     * 主对象
     */
    static List<String> listObject = new ArrayList<>();
    /**
     * 从对象
     */
    static List<String> listTo = new ArrayList<>();

    static {
        listObject.add(RelationModel.EQ2BD.getRelCode());
        listObject.add(RelationModel.EQ2FL.getRelCode());
        listObject.add(RelationModel.EQ2SP.getRelCode());
        listTo.add(RelationModel.BD2FL.getRelCode());
        listTo.add(RelationModel.BD2SP.getRelCode());
        listTo.add(RelationModel.FL2SP.getRelCode());
        listTo.add(RelationModel.SY2EQ.getRelCode());
    }

    @Autowired
    BasicRelationServiceImpl basicRelationService;
    @Autowired
    SpaceClient spaceClient;

    @Override
    public BaseService getBaseService() {
        return basicRelationService;
    }

    @Override
    public String getComment() {
        return "对象关系";
    }

    @RequestMapping({"/test"})
    public void test() throws Exception {
        Map<String, String> mapFrom = new HashMap<>();
        mapFrom.put("objType", "jdProjectId");
        mapFrom.put("jdId", "PJ2023002445");
        final JsonPageResult jsonPageResultFrom = spaceClient.getSpaceByJdId(mapFrom);
        log.info(JSONObject.toJSONString(jsonPageResultFrom));
    }

    /**
     * 查询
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
            queryData.getParams().put("Q_STATUS__S_EQ", "0");
            QueryFilter filter = QueryFilterBuilder.createQueryFilter(queryData);
            this.handleFilter(filter);
            IPage page = this.getBaseService().query(filter);
            // todo 查询中台项目构建的对象数据

            // todo 本项目和中台项目构建数据集取合集
            if (page == null) {
                return null;
            }
            List<RelationDetailVo> data = new ArrayList<>();
            for (Object obj : page.getRecords()) {
                BasicRelation basicRelation = JSON.parseObject(JSON.toJSONString(obj), BasicRelation.class);
                // todo 根据类型查询项目、建筑、空间、楼层、系统、设备等显示名称、类型等显示数据。
                RelationDetailVo relationDetailVo = RelationDetailVo.basicRelation2RelationDetail(basicRelation);
                data.add(relationDetailVo);
            }
            page.setRecords(data);
            this.handlePage(page);
            jsonResult.setPageData(page);
            jsonResult.setShow(false);
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(e));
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
    public JsonResult save(@Validated @ApiParam @RequestBody BasicRelation entity, BindingResult validResult) throws Exception {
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
                if (listObject.contains(entity.getRelCode())) {
                    int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                            .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjFrom, entity.getObjFrom()));
                    if (count > 0) {
                        return JsonResult.Fail("主对象重复");
                    }
                } else if (listTo.contains(entity.getRelCode())) {
                    int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                            .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjTo, entity.getObjTo()));
                    if (count > 0) {
                        return JsonResult.Fail("从对象重复");
                    }
                }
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
                BasicRelation oldEnt = (BasicRelation) this.getBaseService().get(pkId);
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
        List<BasicRelation> basicRelationList = new ArrayList<>();
        for (String id : list) {
            BasicRelation ent = (BasicRelation) this.getBaseService().get(id);
            ent.setStatus(1);
            basicRelationList.add(ent);
            if (ent != null) {
                String fieldInfo = EntityUtil.getInfo(ent, false);
                detail = detail + fieldInfo + "\r\n";
            }
        }
        LogContext.put("detail", detail);
        basicRelationService.updateBatchById(basicRelationList);
        return result;
    }

    /**
     * 根据关系类型分组统计（关系总览）
     *
     * @param projectId 项目id
     * @return
     */
    @RequestMapping("/groupByRelCode")
    public JsonPageResult groupByRelCode(@RequestParam String projectId) {
        List<RelationCountVo> data = basicRelationService.groupByRelCode(projectId);
        JsonResult jsonResult = spaceClient.getRelationNum(projectId);
        if (!jsonResult.getSuccess()) {
            log.error("调用接口失败");
            return null;
        }
        List<Map<String, String>> list = (List<Map<String, String>>) jsonResult.getData();
        if (CollectionUtils.isEmpty(list)) {
            log.error("接口返回列表为空");
            return null;
        }
        for (Map<String, String> map : list) {
            RelationCountVo relationCountVo = new RelationCountVo();
            relationCountVo.setCount(StringUtils.isEmpty(map.get("number")) ? null : Integer.valueOf(map.get("number")));
            relationCountVo.setRelCode(map.get("relCode"));
        }
        JsonPageResult result = new JsonPageResult();
        result.setData(data);
        result.setShow(false);
        return result;
    }

    @RequestMapping({"/exportExcelByProjectIdAndRelCode"})
    public void exportExcelByProjectIdAndRelCode(
            @RequestParam @NotBlank(message = "请选择项目") String projectId, @RequestParam String relCode,
            String objFrom, String objTo, HttpServletResponse res) {
        List<RelationDetailVo> data = basicRelationService.listByProjectIdAndRelCode(projectId, relCode, objFrom, objTo);
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        //导出的excel的名称
        String fileName = "关系";
        FileUtil.exportExcel(data, fileName, fileName, RelationDetailVo.class, fileName + System.currentTimeMillis() + ".xlsx", res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult<RelationDetailVo> importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file, @RequestParam String projectId) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        return basicRelationService.importExcel(file, projectId);
    }

    @RequestMapping({"/listRelationByProjectId"})
    public JsonResult<RelationDto> listRelationByProjectId(@RequestParam String projectId) throws Exception {
        List<RelationDto> data = new ArrayList<>();
        final List<BasicRelation> list = basicRelationService.list(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, projectId));
        for (BasicRelation basicRelation : list) {
            RelationDto relationDto = new RelationDto();
            BeanUtils.copyProperties(basicRelation, relationDto);
            data.add(relationDto);
        }
        Map<String, String> map = new HashMap<>();
        map.put("jdProjectId", projectId);
        final JsonPageResult jsonPageResult = spaceClient.getSpacerRelationListByJdId(map);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return null;
        }
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("接口返回列表为空");
            return null;
        }
        for (Map<String, String> realtion : dataList) {
            RelationDto relationDto = new RelationDto();
            relationDto.setId(realtion.get("id"));
            relationDto.setProjectId(realtion.get("projectId"));
            relationDto.setRelCode(realtion.get("type"));
            relationDto.setObjFrom(realtion.get("objFrom"));
            relationDto.setObjTo(realtion.get("objTo"));
            data.add(relationDto);
        }
        return JsonResult.Success().setData(data);
    }

}

