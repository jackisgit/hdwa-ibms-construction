package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.SysLog;
import com.redxun.constructionJidian.core.service.SysLogServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysLog")
@Api(tags = "系统日志")
@ClassDefine(title = "系统日志", alias = "SysLogController", path = "/constructionJidian/core/sysLog", packages = "core", packageName = "子系统名称")
public class SysLogController extends BaseController<SysLog> {

    @Resource
    SysLogServiceImpl sysLogService;


    @Override
    public BaseService getBaseService() {
        return sysLogService;
    }

    @Override
    public String getComment() {
        return "系统日志";
    }

}

