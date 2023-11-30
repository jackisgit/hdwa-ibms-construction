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
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.ListenableFuture;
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
    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate xkzxdmpKafkaTemplate;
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
        ListenableFuture<SendResult<String, String>> future = xkzxdmpKafkaTemplate.send("sszTest1", projectId);
        // 异步回调，确认响应信息生产是否成功
        future.addCallback(okResult -> log.info("同步设备台账数据到集团大数据中心成功，offset:{} ", okResult.getRecordMetadata().offset()),
                failResult -> log.error("同步设备台账数据到集团大数据中心失败:{} ", failResult.getMessage()));
        ListenableFuture<SendResult<String, String>> future2 = iepcKafkaTemplate.send("sszTest2", projectId);
        // 异步回调，确认响应信息生产是否成功
        future2.addCallback(okResult -> log.info("点位同步成功，offset:{} ", okResult.getRecordMetadata().offset()),
                failResult -> log.error("点位同步失败:{} ", failResult.getMessage()));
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

