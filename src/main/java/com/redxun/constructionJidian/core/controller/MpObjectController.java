package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.feignHandlder.JpaasUserClientFeignHandler;
import com.redxun.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.constructionJidian.core.service.MpObjectServiceImpl;
import com.redxun.constructionJidian.core.service.PhotoServiceImpl;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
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

    public static void main(String[] args) {
        BasicObjectParam basicObjectParam = new BasicObjectParam();
        basicObjectParam.setOutParamId("\\NETxKNX\\BROADCAST\\01/3/095");
        String value = JSON.toJSONString(basicObjectParam, SerializerFeature.WriteSlashAsSpecial);
        String value2 = JSONObject.toJSONString(basicObjectParam);
        System.out.println(value);
        System.out.println(value2);
    }

    @GetMapping("test")
    public Object test() {
        String id = "Eq1101050001fc8754e2bbb54884a2ded495822b18b4-4142";
        BasicObjectParam basicObjectParam = basicObjectParamService.get(id);
        String value2 = JSONObject.toJSONString(basicObjectParam);
        String value = value2.replace("\\\\", "\\");
        return value;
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
        return JsonResult.Success("同步成功");
    }

    /**
     * 同步设备台账到大数据中心
     */
    @RequestMapping({"/syncEquipmentLedger"})
    public void syncEquipmentLedger() {
        basicObjectService.syncLedger();
    }

}

