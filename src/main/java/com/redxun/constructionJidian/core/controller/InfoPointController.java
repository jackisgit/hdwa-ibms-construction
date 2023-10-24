package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.BasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/infoPoint")
@Api(tags = "信息点定义表")
@ClassDefine(title = "信息点定义表", alias = "InfoPointController", path = "/constructionJidian/core/infoPoint", packages = "core", packageName = "项目构建-机电")
public class InfoPointController extends BaseController<InfoPoint> {

    @Resource
    InfoPointServiceImpl infoPointService;

    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseService getBaseService() {
        return infoPointService;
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
    public JsonResult<InfoPoint> listByParamHuiyun(@RequestParam String projectId, String classCode) throws Exception {
        InfoPointDto infoPointDto = new InfoPointDto();
        infoPointDto.setClassCode(classCode);
        infoPointDto.setProjectId(projectId);
        List<InfoPoint> infoPoints = infoPointService.listByInfoPointDto(infoPointDto);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(infoPoints);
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
    public JsonResult<InfoPoint> listByParams(@RequestParam String projectId, @RequestParam String classCode) throws Exception {
        Map<String, List<BasicObjectParamDto>> map = basicObjectParamService.buildParamOrInfoPoint(
                projectId, null, null, classCode, false);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(map);
        return jsonResult;
    }

    /**
     * 手动为每一种设备类型新增点位
     * 如：批量新增采集器
     * 不需要给前端进行调用
     *
     * @param code
     * @param name
     * @param type
     * @param dataType
     * @param dataSource
     * @throws Exception
     */
    @RequestMapping({"/addInfoPoint"})
    public void addInfoPoint(String code, String name, String type, String dataType, String dataSource) throws Exception {
        List<InfoPoint> list = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().groupBy(InfoPoint::getClassCode));
        // todo 批量
        for (InfoPoint infoPoint : list) {
            InfoPoint infoPoint1 = new InfoPoint();
            infoPoint1.setClassCode(infoPoint.getClassCode());
            infoPoint1.setCode(code);
            infoPoint1.setConstructionShow("1");
            infoPoint1.setDataSource(dataSource);
            infoPoint1.setDataType(dataType);
            infoPoint1.setDmp("0");
            infoPoint1.setGnh("0");
            infoPoint1.setHuiyunBatchControlShow("0");
            infoPoint1.setHuiyunShow("0");
            infoPoint1.setInstId("");
            infoPoint1.setInstStatus("");
            infoPoint1.setName(name);
            infoPoint1.setParentId("");
            infoPoint1.setProjectId("0");
            infoPoint1.setRefId("");
            infoPoint1.setSort("0");
            infoPoint1.setSystem("");
            infoPoint1.setType(type);
            infoPoint1.setUnit("");
            infoPoint1.setUpdateByName("");
            infoPoint1.setUpdateVersion(0L);
            infoPoint1.setTenantId("");
            infoPoint1.setCompanyId("");
            infoPoint1.setCreateTime(new Date());
            infoPoint1.setUpdateTime(new Date());
            infoPoint1.setCreateBy("");
            infoPoint1.setUpdateBy("");
            infoPoint1.setCreateDepId("");
            infoPointService.insert(infoPoint1);
        }
        log.info("数据长度为" + list.size());
        log.info(JSONObject.toJSONString(list));
    }

    @RequestMapping({"/test"})
    public void test() throws Exception {
        InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
        infoPointObjectParamDto.setObjectId("Sy210211021016989375341486448641111111111111");
        infoPointObjectParamDto.setClassCode("ACCC");
        infoPointObjectParamDto.setCollectorCode("BA");
        infoPointObjectParamDto.setLocalName("冷源");
        List<BasicObjectParamDto> list = infoPointService.getBasicObjectParamDto(infoPointObjectParamDto);
        log.info(JSONObject.toJSONString(list));
        log.info("数量为：{}", list.size());
    }
}

