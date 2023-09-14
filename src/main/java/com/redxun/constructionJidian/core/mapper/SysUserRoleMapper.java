package com.redxun.constructionJidian.core.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户和角色关系表数据库访问层
 */
@Mapper
public interface SysUserRoleMapper extends BaseDao<SysUserRole> {

    IPage<SysUserRole> getAllIbmsUser(IPage<?> page, String projectId);
}
