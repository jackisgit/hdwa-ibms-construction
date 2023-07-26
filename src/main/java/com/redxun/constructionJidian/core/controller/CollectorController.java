package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.Collector;
import com.redxun.constructionJidian.core.service.CollectorServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/collector")
@Api(tags = "采集器管理")
@ClassDefine(title = "采集器管理", alias = "CollectorController", path = "/constructionJidian/core/collector", packages = "core", packageName = "子系统名称")
public class CollectorController extends BaseController<Collector> {

    @Autowired
    CollectorServiceImpl collectorService;

    @Autowired
    private ConsructionJidianClient consructionJidianClient;


    @Override
    public BaseService getBaseService() {
        return collectorService;
    }

    @Override
    public String getComment() {
        return "采集器管理";
    }

    @RequestMapping("/test")
    public String test() {
        try {
            JsonResult all = consructionJidianClient.getAll();
        } catch (Exception e) {
            log.error("访问异常", e);
        }
        return "test";
    }

}

