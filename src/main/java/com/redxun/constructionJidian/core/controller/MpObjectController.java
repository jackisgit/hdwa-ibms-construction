package com.redxun.constructionJidian.core.controller;

import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
import com.redxun.constructionJidian.core.test.User;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.core.feign.DatacenterFeignClient;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.lang.reflect.Array;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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

    static String json = "{ \"store\": {\n" +
            "    \"aaa\":[],\n" +
            "    \"book\": [ \n" +
            "      { \"category\": \"reference\",\n" +
            "        \"author\": \"Nigel Rees\",\n" +
            "        \"title\": \"Sayings of the Century\",\n" +
            "        \"price\": 8.95\n" +
            "      },\n" +
            "      { \"category\": \"fiction\",\n" +
            "        \"author\": \"Evelyn Waugh\",\n" +
            "        \"title\": \"Sword of Honour\",\n" +
            "        \"price\": 12.99\n" +
            "      },\n" +
            "      { \"category\": \"fiction\",\n" +
            "        \"author\": \"Herman Melville\",\n" +
            "        \"title\": \"Moby Dick\",\n" +
            "        \"isbn\": \"0-553-21311-3\",\n" +
            "        \"price\": 8.99\n" +
            "      },\n" +
            "      { \"category\": \"fiction\",\n" +
            "        \"author\": \"J. R. R. Tolkien\",\n" +
            "        \"title\": \"The Lord of the Rings\",\n" +
            "        \"isbn\": \"0-395-19395-8\",\n" +
            "        \"price\": 22.99\n" +
            "      }\n" +
            "    ],\n" +
            "    \"bicycle\": {\n" +
            "      \"color\": \"red\",\n" +
            "      \"price\": 19.95\n" +
            "    }\n" +
            "  }\n" +
            "}";
    private static Map<String, SseEmitter> sseEmitterMap = new ConcurrentHashMap<>();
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
    @Resource(name = "redisTemplate2")
    private RedisTemplate redisTemplate;

    public static void main(String[] args) {
        Object read = JSONPath.read(json, "$.store.book");
        int size = ((Collection) read).size();
        String aaa="123";
        aaa.length();
        boolean b = ObjectUtils.isEmpty(read);
        System.out.println(read);
    }

    @GetMapping("test")
    public Integer test(String projectId, String objType) {
        List<String> projectIds = new ArrayList<>();
        projectIds.add(projectId);
        log.info("调用中台接口:{},参数:{}", "spaceClient.getObjectByJdProjectIdList", projectIds);
        JsonResult jsonResult = spaceClient.getObjectByJdProjectIdList(projectIds);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getObjectByJdProjectIdList", JSONObject.toJSONString(jsonResult));
//        JSONArray jsonArray = (JSONArray) jsonResult.getData();
//        jsonArray.forEach(jsonobject ->{
//
//        });
        if (ObjectUtils.isEmpty(jsonResult.getData())) {
            log.error("调用中台接口结果为空");
        }
        return Array.getLength(jsonResult.getData());
//        Map<String, String> params = new HashMap<>();
//        params.put("jdProjectId", projectId);
//        params.put("objType", objType);
//        params.put("tenantId", tenantId);
//        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceList", JSONObject.toJSONString(params));
//        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
//        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpaceList", JSONObject.toJSONString(jsonPageResult));
//        if (!jsonPageResult.getSuccess()) {
//            log.error("调用中台接口结果失败");
//            return;
//        }
//        if (ObjectUtils.isEmpty(jsonPageResult.getData())) {
//            log.error("调用中台接口结果为空");
//            return;
//        }
//        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
    }


    @GetMapping("exportExcel")
    public void exportExcel(@RequestParam @NotBlank(message = "请选择项目") String projectId, HttpServletResponse response) {
        basicObjectService.exportExcel(projectId, response);

//        List<User> userListOne = new ArrayList<>();
//        User user1 = new User();
//        user1.setId(1001);
//        user1.setUserName("JCccc");
//        user1.setUserAge("18");
//        userListOne.add(user1);
//
//
//        List<User> userListTwo = new ArrayList<>();
//        User user2 = new User();
//        user2.setId(2001);
//        user2.setUserName("Mike");
//        user2.setUserAge("18");
//        userListTwo.add(user2);
//
//
//        // 多个sheet配置参数
//        final List<Map<String, Object>> sheetsList = Lists.newArrayList();
//
//        final String sheetNameOne = "sheet1-1班";
//        Map<String, Object> exportMapOne = Maps.newHashMap();
//        final ExportParams exportParamsOne = new ExportParams(null, sheetNameOne, ExcelType.HSSF);
//        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
//        exportMapOne.put("title", exportParamsOne);
//        exportMapOne.put("entity", User.class);
//        exportMapOne.put("data", userListOne);
//
//        final String sheetNameTwo = "sheet2-2班";
//        Map<String, Object> exportMapTwo = Maps.newHashMap();
//        final ExportParams exportParamsTwo = new ExportParams(null, sheetNameTwo, ExcelType.HSSF);
//        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
//        exportMapTwo.put("title", exportParamsTwo);
//        exportMapTwo.put("entity", User.class);
//        exportMapTwo.put("data", userListTwo);
//
//        // 加入多sheet配置列表
//        sheetsList.add(exportMapOne);
//        sheetsList.add(exportMapTwo);
//
//        //导出操作
//        FileUtil.exportExcel(sheetsList, "userList.xls", response);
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

