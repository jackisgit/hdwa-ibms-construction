package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.constructionJidian.core.entity.NestConfig;
import com.redxun.constructionJidian.core.service.NestConfigServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/nestConfig")
@Api(tags = "嵌套页面管理")
@ClassDefine(title = "嵌套页面管理", alias = "NestConfigController", path = "/constructionJidian/core/nestConfig", packages = "core", packageName = "项目构建-机电")
public class NestConfigController extends BaseController<NestConfig> {

    @Resource
    NestConfigServiceImpl nestConfigService;


    @Override
    public BaseService getBaseService() {
        return nestConfigService;
    }

    @Override
    public String getComment() {
        return "嵌套页面管理";
    }

    @RequestMapping("/listByProjectId")
    public JsonPageResult listByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        List<NestConfig> data = nestConfigService.list(new LambdaQueryWrapper<NestConfig>().eq(NestConfig::getProjectId, projectId));
        JsonPageResult result = new JsonPageResult();
        result.setData(data);
        result.setShow(false);
        return result;
    }


}

