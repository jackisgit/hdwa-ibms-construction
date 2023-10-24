package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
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
        Map<String, List<InfoPointBasicObjectParamDto>> map = basicObjectParamService.buildParamOrInfoPoint(
                projectId, null, null, classCode, false);
        JsonResult jsonResult = JsonResult.Success();
        jsonResult.setData(map);
        return jsonResult;
    }

    @RequestMapping({"/test"})
    public void test() throws Exception {
        InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
        infoPointObjectParamDto.setObjectId("Sy210211021016989375341486448641111111111111");
        infoPointObjectParamDto.setClassCode("ACCC");
        infoPointObjectParamDto.setCollectorCode("BA");
        infoPointObjectParamDto.setLocalName("冷源");
        List<InfoPointBasicObjectParamDto> list = infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
        log.info(JSONObject.toJSONString(list));
        log.info("数量为：{}", list.size());
    }
}

