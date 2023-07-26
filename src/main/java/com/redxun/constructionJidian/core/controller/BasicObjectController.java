package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.service.BasicObjectServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObject")
@Api(tags = "对象实例表")
@ClassDefine(title = "对象实例表", alias = "BasicObjectController", path = "/constructionJidian/core/basicObject", packages = "core", packageName = "子系统名称")
public class BasicObjectController extends BaseController<BasicObject> {

    @Autowired
    BasicObjectServiceImpl basicObjectService;


    @Override
    public BaseService getBaseService() {
        return basicObjectService;
    }

    @Override
    public String getComment() {
        return "对象实例表";
    }

}

