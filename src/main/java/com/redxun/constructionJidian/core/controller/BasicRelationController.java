package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.constructionJidian.core.po.RelationCount;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.service.BasicRelationServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicRelation")
@Api(tags = "w_basic_relation")
@ClassDefine(title = "w_basic_relation", alias = "BasicRelationController", path = "/constructionJidian/core/basicRelation", packages = "core", packageName = "子系统名称")
public class BasicRelationController extends BaseController<BasicRelation> {

    @Autowired
    BasicRelationServiceImpl basicRelationService;


    @Override
    public BaseService getBaseService() {
        return basicRelationService;
    }

    @Override
    public String getComment() {
        return "w_basic_relation";
    }

    @RequestMapping("/groupByRelCode")
    public JsonPageResult groupByRelCode(@RequestParam String projectId) {
        List<RelationCount> data = basicRelationService.groupByRelCode(projectId);
        JsonPageResult result = new JsonPageResult();
        result.setData(data);
        result.setShow(false);
        return result;
    }


}

