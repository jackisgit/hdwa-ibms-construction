package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.tool.BeanUtil;
import com.redxun.common.tool.StringUtils;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.log.annotation.AuditLog;
import com.redxun.log.model.LogContext;
import com.redxun.log.util.EntityUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObjectParam")
@Api(tags = "对象点位（系统、空间、设备）")
@ClassDefine(title = "对象点位（系统、空间、设备）", alias = "BasicObjectParamController", path = "/constructionJidian/core/basicObjectParam", packages = "core", packageName = "项目构建-机电")
public class BasicObjectParamController extends BaseController<BasicObjectParam> {

    @Resource
    BasicObjectParamServiceImpl basicObjectParamService;
    @Resource
    InfoPointServiceImpl infoPointService;

    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpKafkaTemplate;

    @Resource(name = "iepcKafkaTemplate")
    private KafkaTemplate<String, String> iepcKafkaTemplate;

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
        FileUtil.exportExcel(new ArrayList<>(), fileName, fileName, InfoPointBasicObjectParamDto.class, fileName + ".xlsx", res);
    }

    @RequestMapping({"/syncMultiple"})
    public JsonResult syncMultiple(String objectIds) throws Exception {
        basicObjectParamService.syncMultiple(objectIds);
        return JsonResult.Success("成功");
    }

    @RequestMapping({"/syncObjectParam"})
    public JsonResult syncObjectParam(@RequestParam String projectId, String classCode) throws Exception {
        basicObjectParamService.syncObjectParam(projectId, classCode);
        return JsonResult.Success("成功");
    }

    @RequestMapping({"/syncSystemParam"})
    public JsonResult syncSystemParam(@RequestParam String projectId, String classCode) throws Exception {
        basicObjectParamService.syncSystemParam(projectId, classCode);
        return JsonResult.Success("成功");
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
    @MethodDefine(title = "保存数据", path = "/save", method = HttpMethodConstants.POST, params = {@ParamDefine(
            title = "实体数据JSON",
            varName = "entity"
    )}
    )
    @ApiOperation(value = "保存数据", notes = "根据提交的业务JSON数据保存业务数据记录")
    @AuditLog(operation = "保存数据")
    @PostMapping({"/save"})
    public JsonResult save(@Validated @ApiParam @RequestBody BasicObjectParam entity, BindingResult validResult) throws Exception {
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
            final String collectorCode = basicObjectParamService.getCollectorCodeLayer(entity);
            if (StringUtils.isEmpty(collectorCode)) {
                JsonResult.Fail("请排查对象、所属设备、所属系统是否选择采集器");
            }
            entity.setCollectorCode(collectorCode);
            if (BeanUtil.isEmpty(pkId)) {
                fieldInfo = "添加" + this.getComment() + ":" + EntityUtil.getInfo(entity, true);
                final InfoPoint infoPoint = infoPointService.getById(entity.getInfoPointId());
                if (ObjectUtils.isEmpty(infoPoint)) {
                    JsonResult.Fail("信息点不存在");
                }
                entity.setId(entity.getObjectId() + "-" + infoPoint.getGnh());
                basicObjectParamService.insert(entity);
                LogContext.put("PK", entity.getPkId());
                LogContext.put("action", "ADD");
                LogContext.put("detail", fieldInfo);
                str = "添加" + this.getComment() + "成功";
                operation = "添加" + this.getComment();
                LogContext.put("operation", operation);
            } else {
                BasicObjectParam oldEnt = (BasicObjectParam) this.getBaseService().get(pkId);
                fieldInfo = EntityUtil.getUpdInfo(oldEnt, entity);
                LogContext.put("action", "UPD");
                LogContext.put("PK", pkId);
                LogContext.put("detail", "更新" + this.getComment() + ":" + fieldInfo);
                basicObjectParamService.update(entity);
                str = "更新" + this.getComment() + "成功";
                operation = "更新" + this.getComment();
                LogContext.put("operation", operation);
            }
            try {
                basicObjectParamService.buildParamDtoAndSend(entity, false);
            } catch (Exception e) {
                log.error("同步点位异常", e);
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
        List<String> list = Arrays.asList(ids.split(","));
        JsonResult result = JsonResult.getSuccessResult("删除" + this.getComment() + "成功!");
        LogContext.put("operation", "删除" + this.getComment());
        String detail = "";
        LogContext.put("action", "DEL");
        for (String id : list) {
            BasicObjectParam ent = basicObjectParamService.get(id);
            if (ent != null) {
                String fieldInfo = EntityUtil.getInfo(ent, false);
                detail = detail + fieldInfo + "\r\n";
            }
            try {
                basicObjectParamService.buildParamDtoAndSend(ent, true);
            } catch (Exception e) {
                log.error("同步点位异常", e);
            }
        }
        basicObjectParamService.delete(ids);
        LogContext.put("detail", detail);
        return result;
    }

//    @RequestMapping({"/singleObjectParam"})
//    public void singleObjectParam() throws Exception {
//        iepcKafkaTemplate.send("iepc", "iepc");
//        xkzxdmpKafkaTemplate.send("dmp", "dmp");
//    }
//
//    @RequestMapping({"/test2"})
//    public void test2(String msg) throws Exception {
//        iepcKafkaTemplate.send("Pj1101050001_iepc_sync", msg);
//    }
//
//    /**
//     * 测试消费者
//     * 这里要消费哪一个kafka消息，containerFactory就需要配成上面相对应的消费者监听容器工厂
//     *
//     * @param record 消息
//     */
//    @KafkaListener(
//            containerFactory = "iepcKafkaListenerContainerFactory",
//            topics = {"iepc"},
//            groupId = "iepc-consumer")
//    public void testConsumer(ConsumerRecord<?, ?> record) {
//        String value = record.value() + "";
//        log.info("第一收到:{}", value);
//    }
//
//    @KafkaListener(topics = "iepc")
//    public void testConsumer1(ConsumerRecord<?, ?> record) {
//        String value = record.value() + "";
//        log.info("111第一收到:{}", value);
//    }
//
//    /**
//     * 测试消费者
//     * 这里要消费哪一个kafka消息，containerFactory就需要配成上面相对应的消费者监听容器工厂
//     *
//     * @param record 消息
//     */
//    @KafkaListener(
//            containerFactory = "xkzxdmpKafkaListenerContainerFactory",
//            topics = "dmp",
//            groupId = "xkzxdmp-consumer")
//    public void testConsumer2(ConsumerRecord<?, ?> record) {
//        String value = record.value() + "";
//        log.info("第二收到:{}", value);
//    }

}

