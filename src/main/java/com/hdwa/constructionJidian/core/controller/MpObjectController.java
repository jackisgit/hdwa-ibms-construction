package com.hdwa.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.core.service.BigDataServiceImpl;
import com.hdwa.constructionJidian.core.service.MpObjectServiceImpl;
import com.hdwa.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObject")
@Api(tags = "中台对象实例表")
@ClassDefine(title = "对象实例表", alias = "BasicObjectController", path = "/constructionJidian/core/basicObject", packages = "core", packageName = "项目构建-机电")
public class MpObjectController {

    @Resource
    MpObjectServiceImpl basicObjectService;
    @Value("${wzt.tenantId}")
    String tenantId;
    @Resource
    BigDataServiceImpl bigDataService;

    @Resource(name = "iepcKafkaTemplate")
    private KafkaTemplate iepcKafkaTemplate;

    @GetMapping("exportExcel")
    public void exportExcel(@RequestParam @NotBlank(message = "请选择项目") String projectId, HttpServletResponse response) {
        basicObjectService.exportExcel(projectId, response);
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @PostMapping({"/query"})
    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        return basicObjectService.list(queryData);
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @PostMapping({"/querySwitchViews"})
    public JsonPageResult querySwitchViews(
            @RequestBody QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) throws Exception {
        return basicObjectService.listSwitchViews(queryData, collectorCode, infoPointCode, infoPointName);
    }

    /**
     * 查询详情
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByIds"})
    public JsonResult queryByIds(@RequestParam @NotBlank(message = "请选择对象") String ids) {
        JsonResult jsonResult = JsonResult.Success("成功");
        List<ObjectInfoPointListVo> list = basicObjectService.getByIds(ids);
        jsonResult.setData(list);
        jsonResult.setShow(false);
        return jsonResult;
    }

    /**
     * 查询列表
     *
     * @param projectId
     * @return
     * @throws Exception
     */
    @RequestMapping({"/listObjectByProjectId"})
    public JsonResult listObjectByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        return basicObjectService.listObjectByProjectId(projectId);
    }

    /**
     * 同步dmp
     *
     * @param projectId
     * @return
     * @throws Exception
     */
    @RequestMapping({"/syncDmp"})
    public JsonResult syncDmp(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        Map<String, String> map = new HashMap<>();
        map.put("projectId", projectId);
        iepcKafkaTemplate.send("buildToDmp", JSONObject.toJSONString(map));
        return JsonResult.Success("成功");
    }

    /**
     * 同步设备台账到大数据中心
     */
    @RequestMapping({"/syncEquipmentLedger"})
    public void syncEquipmentLedger() throws Exception {
        final String uuid = UUID.randomUUID().toString();
        log.info("手动任务执行开始：设备台账数据" + uuid);
        bigDataService.syncLedger();
        log.info("手动任务执行结束：设备台账数据" + uuid);
    }

    @RequestMapping({"/test"})
    public void test() {
        //try {
        //    int i = 1 / 0;
        //} catch (Exception e) {
        //    throw new CustomException("234", e);
        //}
        try {
            throw new CustomException("123");
        } catch (CustomException e) {
            log.error("数据异常", e);
        }


    }
}

