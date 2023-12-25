package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.api.feign.SpaceClient;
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
import com.redxun.constructionJidian.constants.RelationModelEnum;
import com.redxun.constructionJidian.core.dto.RelationDto;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.service.BasicRelationServiceImpl;
import com.redxun.constructionJidian.core.service.ConstructionMappingServiceImpl;
import com.redxun.constructionJidian.core.service.MpObjectServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationCountVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.log.annotation.AuditLog;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.*;

/**
 * 关系维护
 *
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicRelation")
@Api(tags = "w_basic_relation")
@ClassDefine(title = "关系", alias = "BasicRelationController", path = "/constructionJidian/core/basicRelation", packages = "core", packageName = "项目构建-机电")
public class BasicRelationController extends BaseController<BasicRelation> {

    /**
     * 主对象需要判断是否重复
     */
    static List<String> listObject = new ArrayList<>();
    /**
     * 从对象需要判断是否重复
     */
    static List<String> listTo = new ArrayList<>();

    static {
        listObject.add(RelationModelEnum.EQ2BD.getRelCode());
        listObject.add(RelationModelEnum.EQ2FL.getRelCode());
        listObject.add(RelationModelEnum.EQ2SP.getRelCode());
        listTo.add(RelationModelEnum.BD2FL.getRelCode());
        listTo.add(RelationModelEnum.BD2SP.getRelCode());
        listTo.add(RelationModelEnum.FL2SP.getRelCode());
        listTo.add(RelationModelEnum.SY2EQ.getRelCode());
    }

    @Resource
    BasicRelationServiceImpl basicRelationService;
    @Resource
    SpaceClient spaceClient;
    @Resource
    private MpObjectServiceImpl mpObjectService;
    @Resource
    private ConstructionMappingServiceImpl constructionMappingService;

    @Override
    public BaseService getBaseService() {
        return basicRelationService;
    }

    @Override
    public String getComment() {
        return "对象关系";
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
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("返回数据成功!");
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = servletRequestAttributes.getRequest();
        String url = request.getRequestURI();

        long start = System.currentTimeMillis();
        final Map<String, String> params = queryData.getParams();
        final String projectId = params.get("projectId");
        if (StringUtils.isEmpty(projectId)) {
            return JsonPageResult.getFail("请选择项目");
        }
        String relCode = params.get("relCode");
        if (StringUtils.isEmpty(relCode)) {
            return JsonPageResult.getFail("请选择空间类型");
        }
        final String objFrom = params.get("objFrom");
        final String objTo = params.get("objTo");
        //根据relCode判断查询中台还是机电
        final RelationModelEnum relation = RelationModelEnum.getRelationByRelCode(relCode);
        if (ObjectUtils.isEmpty(relation)) {
            return JsonPageResult.getFail("关系类型有误");
        }
        final List<RelationDetailVo> relationDetailVos;
        if (relation.getStatus() == 1) {
            BasicRelation basicRelationParam = new BasicRelation();
            basicRelationParam.setStatus(0);
            basicRelationParam.setProjectId(projectId);
            basicRelationParam.setRelCode(relCode);
            basicRelationParam.setObjFrom(objFrom);
            basicRelationParam.setObjTo(objTo);
            Page<BasicRelation> page = new Page(queryData.getPageNo(), queryData.getPageSize());
            page = basicRelationService.page(page, new LambdaQueryWrapper<BasicRelation>().setEntity(basicRelationParam));
            relationDetailVos = basicRelationService.basicRelation2RelationDetailVo(page.getRecords());
            jsonPageResult.setPageData(page);
            jsonPageResult.getResult().setData(relationDetailVos);
        } else {
            QueryData queryDataMp = new QueryData();
            queryDataMp.setPageNo(queryData.getPageNo());
            queryDataMp.setPageSize(queryData.getPageSize());
            final Map<String, String> spaceParams = new HashMap<>();
            String classCode = "";
            String[] splitRelCode = relCode.split("2");
            Set<String> oneSet = new HashSet<>();
            Set<String> twoSet = new HashSet<>();
            if (splitRelCode.length == 2) {
                classCode = basicRelationService.buildClassCodeAndConstructionTypeSet(splitRelCode[0], classCode, oneSet);
                classCode = basicRelationService.buildClassCodeAndConstructionTypeSet(splitRelCode[1], classCode, twoSet);
                if (!StringUtils.isEmpty(classCode)) {
                    if (classCode.endsWith(",")) {
                        classCode = classCode.substring(0, classCode.length() - 1);
                    }
                    spaceParams.put("classCode", classCode);
                }

                Iterator<String> oneIterator = oneSet.iterator();
                Iterator<String> twoIterator = twoSet.iterator();
                String newRelCode = "";
                while (oneIterator.hasNext()) {
                    String one = oneIterator.next();
                    while (twoIterator.hasNext()) {
                        String two = twoIterator.next();
                        newRelCode += one + "2" + two + ",";
                    }
                }
                relCode = newRelCode.substring(0, newRelCode.length() - 1);
            }
            spaceParams.put("type", relCode);
            spaceParams.put("jdProjectId", projectId);
            spaceParams.put("objFrom", objFrom);
            spaceParams.put("objTo", objTo);
            queryDataMp.setParams(spaceParams);
            log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceRelationListByJdIdPage", JSONObject.toJSONString(queryDataMp));
            jsonPageResult = spaceClient.getSpaceRelationListByJdIdPage(queryDataMp);
            log.info("调用中台接口:{}返回:{}", "spaceClient.getSpaceRelationListByJdIdPage", JSONObject.toJSONString(jsonPageResult));
            if (!jsonPageResult.getSuccess()) {
                log.error("调用中台接口失败");
                return jsonPageResult;
            }
            if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
                log.error("调用中台接口结果为空");
                return jsonPageResult;
            }
            List<Map<String, Object>> list = (List<Map<String, Object>>) jsonPageResult.getResult().getData();
            relationDetailVos = basicRelationService.object2RelationDetailVo(list);
        }
        jsonPageResult.getResult().setData(relationDetailVos);
        jsonPageResult.setShow(false);
        this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        return jsonPageResult;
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
    @Override
    @PostMapping({"/save"})
    public JsonResult save(@Validated @ApiParam @RequestBody BasicRelation entity, BindingResult validResult) throws Exception {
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

        RelationModelEnum relationModelEnum = RelationModelEnum.getRelationByRelName(entity.getRelCode());
        entity.setRelCode(ObjectUtils.isEmpty(relationModelEnum) ? entity.getRelCode() : relationModelEnum.getRelCode());
        try {
            //判断主对象是否有效
            if (ObjectUtils.isEmpty(mpObjectService.buildObjectDto(entity.getObjFrom(), false))) {
                return JsonResult.Fail("主对象不存在");
            }
            //判断从对象是否有效
            if (ObjectUtils.isEmpty(mpObjectService.buildObjectDto(entity.getObjTo(), false))) {
                return JsonResult.Fail("从对象不存在");
            }
//            if (listObject.contains(entity.getRelCode())) {
//                //判断主对象是否重复
//                int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
//                        .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjFrom, entity.getObjFrom()).eq(BasicRelation::getRelCode, entity.getRelCode()));
//                if (count > 0) {
//                    return JsonResult.Fail("主对象重复");
//                }
//            } else if (listTo.contains(entity.getRelCode())) {
//                //判断从对象是否重复
//                int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
//                        .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjTo, entity.getObjTo()).eq(BasicRelation::getRelCode, entity.getRelCode()));
//                if (count > 0) {
//                    return JsonResult.Fail("从对象重复");
//                }
//            }
            JsonResult jsonResult = checkObjFromAndObjTo(entity);
            if (!ObjectUtils.isEmpty(jsonResult)) {
                return jsonResult;
            }
            if (BeanUtil.isEmpty(pkId)) {
                fieldInfo = "添加" + this.getComment() + ":" + EntityUtil.getInfo(entity, true);
                final List<BasicRelation> basicRelations = basicRelationService.list(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                        .eq(BasicRelation::getRelCode, entity.getRelCode()).eq(BasicRelation::getObjFrom, entity.getObjFrom())
                        .eq(BasicRelation::getObjTo, entity.getObjTo()).eq(BasicRelation::getStatus, 1));
                if (!CollectionUtils.isEmpty(basicRelations)) {
                    entity = basicRelations.get(0);
                }
                entity.setStatus(0);
                this.getBaseService().saveOrUpdate(entity);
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
     * 判断是否重复
     * 1.新增：仅根据主对象或者从对对象是否重复
     * 2.编辑：先根据id查数据库看新、老数据是否相同，排除未修改点报错的情况。
     * 如果新老数据相同则不做任何判断，反之根据relCode判断主对象或从对象。
     *
     * @param entity
     */
    private JsonResult checkObjFromAndObjTo(BasicRelation entity) {
        if (StringUtils.isEmpty(entity.getId())) {
            if (listObject.contains(entity.getRelCode())) {
                return checkObjFrom(entity);
            } else if (listTo.contains(entity.getRelCode())) {
                return checkObjTo(entity);
            }
            return null;
        } else {
            BasicRelation basicRelation = basicRelationService.get(entity.getId());
            boolean objRelCodeFlag = basicRelation.getRelCode().equals(entity.getRelCode());
            if (!objRelCodeFlag) {
                return JsonResult.Fail("关系类型不能变化");
            }
            boolean objFromFlag = basicRelation.getObjFrom().equals(entity.getObjFrom());
            boolean objToFlag = basicRelation.getObjTo().equals(entity.getObjTo());
            if (objFromFlag && objFromFlag) {
                return null;
            } else if (listObject.contains(entity.getRelCode()) && !objFromFlag) {
                return checkObjFrom(entity);
            } else if (listTo.contains(entity.getRelCode()) && !objToFlag) {
                return checkObjTo(entity);
            }
            return null;
        }
    }

    private JsonResult checkObjFrom(BasicRelation entity) {
        //判断主对象是否重复
        int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjFrom, entity.getObjFrom()).eq(BasicRelation::getRelCode, entity.getRelCode()));
        if (count > 0) {
            return JsonResult.Fail("主对象重复");
        }
        return null;
    }

    private JsonResult checkObjTo(BasicRelation entity) {
        //判断从对象是否重复
        int count = basicRelationService.count(new LambdaQueryWrapper<BasicRelation>().eq(BasicRelation::getProjectId, entity.getProjectId())
                .eq(BasicRelation::getStatus, 0).eq(BasicRelation::getObjTo, entity.getObjTo()).eq(BasicRelation::getRelCode, entity.getRelCode()));
        if (count > 0) {
            return JsonResult.Fail("从对象重复");
        }
        return null;
    }

    /**
     * 删除
     *
     * @param ids 1,2
     * @return
     */
    @MethodDefine(title = "删除记录", path = "/del", method = HttpMethodConstants.POST, params = {@ParamDefine(title = "实体主键ID", varName = "ids")})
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
    public JsonResult groupByRelCode(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        final JsonResult result = JsonResult.Success("成功").setShow(false);
        List<RelationCountVo> relationCountVos = basicRelationService.groupByRelCode(projectId);
        log.info("调用中台接口:{},参数:{}", "spaceClient.getRelationNum", projectId);
        JsonResult jsonResult = spaceClient.getRelationNum(projectId);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getRelationNum", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            return result.setData(relationCountVos).setMessage("调用中台接口失败");
        }
        if (ObjectUtils.isEmpty(jsonResult.getData())) {
            return result.setData(relationCountVos).setMessage("调用中台接口结果为空");
        }
        final List<ConstructionMapping> constructionMappings = constructionMappingService.list();
        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonResult.getData();
        for (Map<String, Object> map : list) {
            RelationCountVo relationCountVo = new RelationCountVo();
            String relCode = String.valueOf(map.get("relCode"));
            for (ConstructionMapping constructionMapping : constructionMappings) {
                if (relCode.contains(constructionMapping.getConstructionType())) {
                    relCode = relCode.replace(constructionMapping.getConstructionType(), constructionMapping.getType());
                }
            }
            relationCountVo.setRelCode(relCode);
            Integer number = (Integer) map.get("number");
            relationCountVo.setCount(number);
            boolean flag = true;
            for (RelationCountVo data : relationCountVos) {
                if (data.getRelCode().equals(relCode)) {
                    data.setCount(data.getCount() + number);
                    flag = false;
                }
            }
            if (flag) {
                relationCountVos.add(relationCountVo);
            }
        }
        return result.setData(relationCountVos);
    }

    @RequestMapping({"/exportExcelByProjectIdAndRelCode"})
    public void exportExcelByProjectIdAndRelCode(
            @RequestParam @NotBlank(message = "请选择项目") String projectId, @RequestParam String relCode,
            String objFrom, String objTo, HttpServletResponse res) {
        List<RelationDetailVo> data = basicRelationService.listByProjectIdAndRelCode(projectId, relCode, objFrom, objTo);
        //导出的excel的名称
        String fileName = "关系";
        FileUtil.exportExcel(data, fileName, fileName, RelationDetailVo.class, fileName + relCode + ".xlsx", res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult<RelationDetailVo> importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file,
                                                    @RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        return basicRelationService.importExcel(file, projectId);
    }

    @RequestMapping({"/listRelationByProjectId"})
    public JsonResult<RelationDto> listRelationByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        JsonResult result = JsonResult.Success("成功").setShow(false);
        List<RelationDto> data = new ArrayList<>();
        final List<BasicRelation> list = basicRelationService.list(new LambdaQueryWrapper<BasicRelation>()
                .eq(BasicRelation::getProjectId, projectId).eq(BasicRelation::getStatus, 0));
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("数据不能为空");
        }
        for (BasicRelation basicRelation : list) {
            RelationDto relationDto = new RelationDto();
            BeanUtils.copyProperties(basicRelation, relationDto);
            data.add(relationDto);
        }
        Map<String, String> map = new HashMap<>();
        map.put("jdProjectId", projectId);
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpacerRelationListByJdId", JSONObject.toJSONString(map));
        final JsonPageResult jsonPageResult = spaceClient.getSpacerRelationListByJdId(map);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpacerRelationListByJdId", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return result.setMessage("调用中台接口失败").setData(data);
        }
        if (ObjectUtils.isEmpty(jsonPageResult.getData())) {
            log.error("调用中台接口结果为空");
            return result.setMessage("调用中台接口结果为空").setData(data);
        }
        final List<ConstructionMapping> constructionMappings = constructionMappingService.list();
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonPageResult.getData();
        for (Map<String, String> relation : dataList) {
            RelationDto relationDto = new RelationDto();
            relationDto.setId(relation.get("id"));
            String type = relation.get("type");
            if (!CollectionUtils.isEmpty(constructionMappings)) {
                for (ConstructionMapping constructionMapping : constructionMappings) {
                    if (type.contains(constructionMapping.getConstructionType())) {
                        type = type.replace(constructionMapping.getConstructionType(), constructionMapping.getType());
                    }
                }
            }
            relationDto.setRelCode(type);
            relationDto.setObjFrom(relation.get("objFrom"));
            relationDto.setObjTo(relation.get("objTo"));
            relationDto.setProjectId(relation.get("projectId"));
            data.add(relationDto);
        }
        return JsonResult.Success().setData(data);
    }

}

