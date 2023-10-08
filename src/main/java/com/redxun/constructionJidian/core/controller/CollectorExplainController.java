package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.CollectorExplain;
import com.redxun.constructionJidian.core.service.CollectorExplainServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/collectorExplain")
@Api(tags = "采集器说明")
@ClassDefine(title = "采集器说明", alias = "CollectorExplainController", path = "/constructionJidian/core/collectorExplain", packages = "core", packageName = "项目构建-机电")
public class CollectorExplainController extends BaseController<CollectorExplain> {

    @Resource
    CollectorExplainServiceImpl collectorExplainService;


    @Override
    public BaseService getBaseService() {
        return collectorExplainService;
    }

    @Override
    public String getComment() {
        return "采集器说明";
    }

}

