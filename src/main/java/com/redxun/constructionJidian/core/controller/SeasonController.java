package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.Season;
import com.redxun.constructionJidian.core.service.SeasonServiceImpl;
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
@RequestMapping("/constructionJidian/core/season")
@Api(tags = "季节设定")
@ClassDefine(title = "季节设定", alias = "SeasonController", path = "/constructionJidian/core/season", packages = "core", packageName = "子系统名称")
public class SeasonController extends BaseController<Season> {

    @Autowired
    SeasonServiceImpl seasonService;


    @Override
    public BaseService getBaseService() {
        return seasonService;
    }

    @Override
    public String getComment() {
        return "季节设定";
    }

}

