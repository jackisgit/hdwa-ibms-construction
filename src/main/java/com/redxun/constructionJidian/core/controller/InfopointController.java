package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.AllInfopointDto;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfopointServiceImpl;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/infopoint")
@Api(tags = "信息点定义表")
@ClassDefine(title = "信息点定义表", alias = "InfopointController", path = "/constructionJidian/core/infopoint", packages = "core", packageName = "子系统名称")
public class InfopointController extends BaseController<Infopoint> {

    @Autowired
    InfopointServiceImpl infopointService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseService getBaseService() {
        return infopointService;
    }

    @Override
    public String getComment() {
        return "信息点定义表";
    }

    /**
     * 获取慧云显示信息点
     *
     * @param projectId
     * @param classCode
     * @return
     * @throws Exception
     */
    @RequestMapping({"/listByParamHuiyun"})
    public JsonResult<Infopoint> listByParamHuiyun(@RequestParam String projectId, String classCode) throws Exception {
        Infopoint infopointEntity = new Infopoint();
        infopointEntity.setClassCode(classCode);
        infopointEntity.setProjectId(projectId);
        infopointEntity.setHuiyunShow(1);
        List<Infopoint> infopoints = infopointService.listByEntity(infopointEntity);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(infopoints);
        return jsonResult;
    }

    /**
     * 根据项目id和类型编码获取已绑定和待绑定点位
     *
     * @param projectId
     * @param classCode
     * @return
     * @throws Exception
     */
    @RequestMapping({"/listByParams"})
    public JsonResult<Infopoint> listByParams(@RequestParam String projectId, @RequestParam String classCode) throws Exception {
        Map<String, List<BasicObjectParamVo>> map = basicObjectParamService.buildParamOrInfoPoint(projectId, null, null, classCode);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(map);
        return jsonResult;
    }

    @RequestMapping({"/test"})
    public void test(String code, String name, Integer type, String dataType, String dataSource) throws Exception {
        List<Infopoint> list = infopointService.list(new LambdaQueryWrapper<Infopoint>().groupBy(Infopoint::getClassCode));
        for (Infopoint infopoint : list) {
            Infopoint infopoint1 = new Infopoint();
            infopoint1.setClassCode(infopoint.getClassCode());
            infopoint1.setCode(code);
            infopoint1.setContructionShow(1);
            infopoint1.setDataSource(dataSource);
            infopoint1.setDataType(dataType);
            infopoint1.setDmp(0);
            infopoint1.setGnh(0);
            infopoint1.setHuiyunBatchControlShow(0);
            infopoint1.setHuiyunShow(0);
            infopoint1.setInstId("");
            infopoint1.setInstStatus("");
            infopoint1.setName(name);
            infopoint1.setParentId("");
            infopoint1.setProjectId("0");
            infopoint1.setRefId("");
            infopoint1.setSort(0);
            infopoint1.setSystem("");
            infopoint1.setType(type);
            infopoint1.setUnit("");
            infopoint1.setUpdateByName("");
            infopoint1.setUpdateVersion(0L);
            infopoint1.setTenantId("");
            infopoint1.setCompanyId("");
            infopoint1.setCreateTime(new Date());
            infopoint1.setUpdateTime(new Date());
            infopoint1.setCreateBy("");
            infopoint1.setUpdateBy("");
            infopoint1.setCreateDepId("");
            infopointService.insert(infopoint1);
        }
        System.out.println("数据长度为" + list.size());
        System.out.println(JSONObject.toJSONString(list));
    }

    @RequestMapping({"/test2"})
    public void test2() throws Exception {
        Infopoint infopoint = new Infopoint();
        infopoint.setClassCode("AHU");
        infopoint.setProjectId("AHU");
        infopoint.setProjectId(null);
        List<Infopoint> list = infopointService.list(new LambdaQueryWrapper<Infopoint>().setEntity(infopoint).eq(Infopoint::getProjectId, "123"));
        log.info(String.valueOf(list.size()));
    }

    @RequestMapping({"/test3"})
    public void test3(String projectId, String collectorCode, String classCode) throws Exception {
        List<String> idList = new ArrayList<>();
        idList.add("Eq20230024450c377a888e7f423180ba97e2fc0563a9");
        idList.add("1689569275370573825");
        AllInfopointDto allInfopointDto = new AllInfopointDto();
        allInfopointDto.setPageNo(1);
        allInfopointDto.setPageSize(1000);
        allInfopointDto.setProjectId(projectId);
        allInfopointDto.setCollectorCode(collectorCode);
        allInfopointDto.setClassCode(classCode);
        allInfopointDto.setIdList(idList);
        final List<BasicObjectParamVo> queryAllPoints = infopointService.queryAllPoint(allInfopointDto);
        final Integer integer = infopointService.countAllPoint(allInfopointDto);
        log.info("列表为" + JSONObject.toJSONString(queryAllPoints));
        log.info("数量为：" + integer);
//        photoService.saveBatch(list, 3);
    }


}

