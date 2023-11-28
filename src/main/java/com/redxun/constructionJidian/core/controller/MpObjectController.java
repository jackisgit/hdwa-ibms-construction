package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.DeviceClient;
import com.redxun.api.feign.OrgManageClient;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.constructionJidian.core.service.MpObjectServiceImpl;
import com.redxun.constructionJidian.core.service.PhotoServiceImpl;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.core.feign.DatacenterFeignClient;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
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
    @Resource
    private DatacenterFeignClient datacenterFeignClient;
    @Resource
    private SpaceClient spaceClient;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private OrgManageClient orgManageClient;
    @Resource
    private DeviceClient deviceClient;
    @Resource
    private OrgPosClient orgPosClient;
    @Resource
    private PhotoServiceImpl photoService;

    @RequestMapping("/test")
    public Object test(String projectId) {
//        List<String> list = Arrays.asList(ids.split(","));
//        JsonResult jsonResult = orgManageClient.getOrgManageByUser(list);
//        JsonResult jsonResult =deviceClient.getDwsObject(projectId);
//        String jsonString = JSONObject.toJSONString(jsonResult);
//        Object obj = JSONPath.read(jsonString, "$.data.infos.projParkNum");
//        Object obj2 = JSONPath.read(jsonString, "$.data.infos.group.value");
//        String param="{\"maxCount\":1000,\"pageNo\":1,\"pageSize\":20,\"params\":{\"projectId\":\"Pj2102110210\",\"tenantId\":\"1\"}}";
//        JsonPageResult jsonPageResult = orgPosClient.getUserPageByJd(JSONObject.parseObject(param,QueryData.class));
//        if (!jsonPageResult.getSuccess()) {
//            log.info("调用中台接口失败");
//            return jsonPageResult;
//        }
//        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
//            log.error("调用中台接口结果为空");
//            return jsonPageResult;
//        }
//        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonPageResult.getResult().getData();
//        if (CollectionUtils.isEmpty(list)) {
//            return jsonPageResult;
//        }
//        for (Map<String, Object> map : list) {
//            map.put("aaa", "123");
//        }
//        10.199.208.87:3308/construction_jidian_dev?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&useSSL=false&zeroDateTimeBehavior=convertToNull&serverTimezone=GMT%2B8
//        10.199.208.87:3308/construction_jidian_dev?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&useSSL=false&zeroDateTimeBehavior=convertToNull&serverTimezone=Asia/Shanghai&rewriteBatchedStatements=true
//        localhost:3306/seckill?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8&zeroDateTimeBehavior=convertToNull&allowMultiQueries=true&rewriteBatchedStatements=true


//        List<Photo> list = new ArrayList<>();
//        for (int i = 0; i < 2000; i++) {
//            Photo photo = new Photo();
//            String value = String.valueOf(i);
//            photo.setId(value);
//            photo.setProjectId(value);
//            photo.setClassCode(value);
//            list.add(photo);
//        }
//        photoService.saveBatch(list);
        return null;
    }

    @RequestMapping("/test2")
    public JsonResult test2(String projectId, String objectId, String outParamId) {
        ProjectDeviceDto projectDeviceDto = new ProjectDeviceDto();
        projectDeviceDto.setProjectId(projectId);
        List<ProjectPointDto> data = new ArrayList<>();
        ProjectPointDto projectPointDto = new ProjectPointDto();
        projectPointDto.setObjectId(objectId);
        projectPointDto.setInfoCode(outParamId);
        data.add(projectPointDto);
        projectDeviceDto.setData(data);
        final List<ProjectPointDto> projectPointDtos = datacenterFeignClient.findDevicePointListFeign(projectDeviceDto);
        return JsonResult.Success("成功").setData(projectPointDtos);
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
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            jsonResult = basicObjectService.list(queryData);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
        return jsonResult;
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
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            jsonResult = basicObjectService.listSwitchViews(queryData, collectorCode, infoPointCode, infoPointName);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
        return jsonResult;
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
        JsonResult jsonResult = new JsonResult();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            List<ObjectInfoPointListVo> list = basicObjectService.getByIds(ids);
            jsonResult.setData(list);
            jsonResult.setMessage("成功");
            jsonResult.setShow(false);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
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
        basicObjectService.syncEquipmentLedger();
    }

}

