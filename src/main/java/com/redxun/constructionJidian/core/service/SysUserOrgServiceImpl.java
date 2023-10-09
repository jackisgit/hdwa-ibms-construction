package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.mapper.sysUserOrgMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
@Slf4j
public class SysUserOrgServiceImpl extends SuperServiceImpl<sysUserOrgMapper, SysUserOrg> implements BaseService<SysUserOrg> {

    @Resource
    private sysUserOrgMapper sysUserOrgMapper;

    @Override
    public BaseDao<SysUserOrg> getRepository() {
        return sysUserOrgMapper;
    }

    @Async
    public void test() {
        log.info("111111111");
    }
}
