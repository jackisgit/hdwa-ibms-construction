package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.SysUserOrg;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户和角色关系表数据库访问层
 */
@Mapper
public interface sysUserOrgMapper extends BaseDao<SysUserOrg> {

}
