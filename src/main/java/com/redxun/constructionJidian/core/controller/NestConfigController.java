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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/nestConfig")
@Api(tags = "嵌套页面管理")
@ClassDefine(title = "嵌套页面管理", alias = "NestConfigController", path = "/constructionJidian/core/nestConfig", packages = "core", packageName = "子系统名称")
public class NestConfigController extends BaseController<NestConfig> {

    @Autowired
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
    public JsonPageResult listByProjectId(@RequestParam String projectId) {
        List<NestConfig> data = nestConfigService.list(new LambdaQueryWrapper<NestConfig>().eq(NestConfig::getProjectId, projectId));
        JsonPageResult result = new JsonPageResult();
        result.setData(data);
        result.setShow(false);
        return result;
    }


}

