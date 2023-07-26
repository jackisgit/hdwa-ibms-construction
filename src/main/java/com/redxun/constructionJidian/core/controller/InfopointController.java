package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.service.InfopointServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/infopoint")
@Api(tags = "信息点定义表")
@ClassDefine(title = "信息点定义表", alias = "InfopointController", path = "/constructionJidian/core/infopoint", packages = "core", packageName = "子系统名称")
public class InfopointController extends BaseController<Infopoint> {

    @Autowired
    InfopointServiceImpl infopointService;


    @Override
    public BaseService getBaseService() {
        return infopointService;
    }

    @Override
    public String getComment() {
        return "信息点定义表";
    }

}

