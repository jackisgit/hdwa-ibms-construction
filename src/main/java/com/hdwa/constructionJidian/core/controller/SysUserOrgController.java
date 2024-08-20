package com.hdwa.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.core.dto.UserOrgAddDto;
import com.hdwa.constructionJidian.core.dto.UserOrgDelDto;
import com.hdwa.constructionJidian.core.entity.SysUserOrg;
import com.hdwa.constructionJidian.core.service.SysUserOrgServiceImpl;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserOrg")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "sysUserOrgController", path = "/constructionJidian/core/SysUserOrg", packages = "core", packageName = "项目构建-机电")
public class SysUserOrgController extends BaseController<SysUserOrg> {

    @Resource
    SysUserOrgServiceImpl sysUserOrgService;

    @Override
    public BaseService getBaseService() {
        return sysUserOrgService;
    }

    @Override
    public String getComment() {
        return "用户和角色关系表";
    }

    /**
     * 根据用户id查询组织id
     *
     * @param userId
     * @return
     */
    @RequestMapping("/getOrgIdsByUserId")
    public JsonResult getOrgIdsByUserId(@RequestParam @NotBlank(message = "请选择用户") String userId) {
        List<SysUserOrg> list = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId).select(SysUserOrg::getOrgId));
        List<String> orgIds = list.stream().map(SysUserOrg::getOrgId).collect(Collectors.toList());
        return JsonResult.Success("成功").setData(orgIds);
    }

    /**
     * 查询列表
     *
     * @param param
     * @return
     */
    //@Override
    @PostMapping("/queryListNew")
    public JsonPageResult queryListNew(@RequestBody Map<String, Object> param) {
        QueryData queryData = new QueryData();
        BeanUtils.copyProperties(param, queryData);
        return sysUserOrgService.query(queryData, (String) param.get("userId"),(String) param.get(Constant.TENANT_ID));
    }

    /**
     * 保存
     *
     * @param userOrgAddDto
     * @return
     */
    @PostMapping("/saveAll")
    public JsonResult saveAll(@RequestBody @Validated UserOrgAddDto userOrgAddDto) {
        return sysUserOrgService.saveAll(userOrgAddDto);
    }

    /**
     * 保存
     *
     * @param sysUserOrgs
     * @return
     */
    @PostMapping("/updateAll")
    public JsonResult updateAll(@RequestBody @Validated List<SysUserOrg> sysUserOrgs,@RequestParam String roleIds, @RequestParam String tenantId) {
        return sysUserOrgService.updateAll(sysUserOrgs, roleIds, tenantId);
    }

    /**
     * 删除
     *
     * @param userOrgDelDto
     * @return
     */
    @PostMapping("/delAll")
    public JsonResult delAll(@RequestBody @Validated UserOrgDelDto userOrgDelDto) {
        return sysUserOrgService.delAll(userOrgDelDto);
    }

    /**
     * 获取当前登录人组织id
     *
     * @return
     */
    @PostMapping("/getCurrentUserOrg")
    public JsonResult getCurrentUserOrg(@RequestBody Map<String, String> param) {
        Object data = sysUserOrgService.getCurrentUserOrg(param);
        return JsonResult.Success().setData(data);
    }
}

