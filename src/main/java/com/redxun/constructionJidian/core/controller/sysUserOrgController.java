package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.entity.sysUserOrg;
import com.redxun.constructionJidian.core.service.sysUserOrgServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserOrg")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "sysUserOrgController", path = "/constructionJidian/core/sysUserOrg", packages = "core", packageName = "子系统名称")
public class sysUserOrgController extends BaseController<sysUserOrg> {

    @Autowired
    sysUserOrgServiceImpl sysUserOrgService;


    @Override
    public BaseService getBaseService() {
        return sysUserOrgService;
    }

    @Override
    public String getComment() {
        return "用户和角色关系表";
    }

    @RequestMapping("/getOrgIdsByUserId")
    public JsonResult getOrgIdsByUserId(@RequestParam String userId) {
        List<sysUserOrg> list = sysUserOrgService.list(new LambdaQueryWrapper<sysUserOrg>()
                .eq(sysUserOrg::getUserId, userId).select(sysUserOrg::getOrgId));
        List<String> orgIds = list.stream().map(sysUserOrg::getOrgId).collect(Collectors.toList());
        return JsonResult.Success("查询成功").setData(orgIds);
    }
}

