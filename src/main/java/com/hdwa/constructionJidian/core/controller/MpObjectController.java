package com.hdwa.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.hdwa.constructionJidian.core.service.PhotoServiceImpl;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.hdwa.constructionJidian.core.feignHandlder.JpaasUserClientFeignHandler;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.hdwa.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.hdwa.constructionJidian.core.service.InfoPointServiceImpl;
import com.hdwa.constructionJidian.core.service.MpObjectServiceImpl;
import com.hdwa.constructionJidian.core.vo.ObjectInfoPointListVo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    @Value("${tenant-id}")
    String tenantId;

    @Value("${energyplan.datasource.url}")
    String test;

    //@Value("${props.questionnaire.qrcode.prefix}")
    //String test2;

    @Resource(name = "iepcKafkaTemplate")
    private KafkaTemplate iepcKafkaTemplate;
    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate xkzxdmpKafkaTemplate;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private PhotoServiceImpl photoService;
    @Resource(name = "redisTemplate2")
    private RedisTemplate redisTemplate;
    @Resource
    private SpaceClientFeignHandler spaceClientFeignHandler;
    @Resource
    private JpaasUserClientFeignHandler jpaasUserClientFeignHandler;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @GetMapping("test")
    public void test() {
        log.info("==================" +  test + "============");
        //log.info("==================" + test2 + "============");
        //List<InfoPoint> infoPoints = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().ne(InfoPoint::getProjectId, "0"));
        //int i = 0;
        //for (InfoPoint infoPoint : infoPoints) {
        //    String projectId = infoPoint.getProjectId();
        //    //if (!"Pj1501050050".equals(projectId)) {
        //    //    continue;
        //    //}
        //    String classCode = infoPoint.getClassCode();
        //    String code = infoPoint.getCode();
        //    List<InfoPoint> infoPoints1 = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().eq(InfoPoint::getProjectId, "0").eq(InfoPoint::getClassCode, classCode)
        //            .eq(InfoPoint::getCode, code));
        //    if (CollectionUtil.isEmpty(infoPoints1)) {
        //        log.info("查询基础信息点出现异常");
        //        continue;
        //    }
        //
        //    List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getProjectId, projectId)
        //            .eq(BasicObjectParam::getInfoPointId, infoPoints1.get(0).getId()));
        //    if (CollectionUtil.isEmpty(basicObjectParams)) {
        //        continue;
        //    }
        //    for (BasicObjectParam basicObjectParam : basicObjectParams) {
        //        basicObjectParam.setInfoPointId(infoPoint.getId());
        //        //try {
        //        //    basicObjectParamService.updateById(basicObjectParam);
        //        //} catch (Exception e) {
        //        //    basicObjectParamService.removeById(basicObjectParam.getId());
        //        //    log.error("更新失败,数据为{}", JSONObject.toJSONString(basicObjectParam));
        //        //}
        //        i++;
        //    }
        //    basicObjectParamService.updateBatchById(basicObjectParams);
        //}
        //log.info("共{}条数据需要更新", i);
    }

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
    public void syncEquipmentLedger() {
        basicObjectService.syncLedger();
    }

}

