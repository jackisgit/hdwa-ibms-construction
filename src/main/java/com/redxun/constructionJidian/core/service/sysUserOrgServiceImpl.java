package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.sysUserOrg;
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
public class sysUserOrgServiceImpl extends SuperServiceImpl<sysUserOrgMapper, sysUserOrg> implements BaseService<sysUserOrg> {

    @Resource
    private sysUserOrgMapper sysUserOrgMapper;

    @Override
    public BaseDao<sysUserOrg> getRepository() {
        return sysUserOrgMapper;
    }

    @Async
    public void test() {
        log.info("111111111");
    }
}
