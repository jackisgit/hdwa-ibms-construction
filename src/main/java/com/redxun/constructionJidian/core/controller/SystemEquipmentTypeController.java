package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.service.SystemEquipmentTypeServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/systemEquipmentType")
@Api(tags = "系统与设备类型")
@ClassDefine(title = "系统与设备类型", alias = "SystemEquipmentTypeController", path = "/constructionJidian/core/systemEquipmentType", packages = "core", packageName = "项目构建-机电")
public class SystemEquipmentTypeController extends BaseController<SystemEquipmentType> {

    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;


    @Override
    public BaseService getBaseService() {
        return systemEquipmentTypeService;
    }

    @Override
    public String getComment() {
        return "系统与设备类型";
    }


    @RequestMapping({"/getOverview"})
    public JsonResult getOverview(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        return systemEquipmentTypeService.getOverview(projectId);
    }

    @RequestMapping({"/getIotParam"})
    public Map<String, Object> getIotParam(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        return systemEquipmentTypeService.multipleObjectParam(projectId);
    }
}

