package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObjectParam")
@Api(tags = "对象点位（系统、空间、设备）")
@ClassDefine(title = "对象点位（系统、空间、设备）", alias = "BasicObjectParamController", path = "/constructionJidian/core/basicObjectParam", packages = "core", packageName = "子系统名称")
public class BasicObjectParamController extends BaseController<BasicObjectParam> {

    @Autowired
    BasicObjectParamServiceImpl basicObjectParamService;


    @Override
    public BaseService getBaseService() {
        return basicObjectParamService;
    }

    @Override
    public String getComment() {
        return "对象点位（系统、空间、设备）";
    }

}

