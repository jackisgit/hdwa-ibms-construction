package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.service.ConstructionMappingServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/constructionMapping")
@Api(tags = "项目构建映射")
@ClassDefine(title = "项目构建映射", alias = "ConstructionMappingController", path = "/constructionJidian/core/constructionMapping", packages = "core", packageName = "项目构建-机电")
public class ConstructionMappingController extends BaseController<ConstructionMapping> {

    @Autowired
    ConstructionMappingServiceImpl constructionMappingService;


    @Override
    public BaseService getBaseService() {
        return constructionMappingService;
    }

    @Override
    public String getComment() {
        return "项目构建映射";
    }

}

