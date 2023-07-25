package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.NestConfig;
import com.redxun.constructionJidian.core.service.NestConfigServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}

