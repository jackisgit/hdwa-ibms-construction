package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.po.RelationCount;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.mapper.BasicRelationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * [w_basic_relation]业务服务类
 */
@Service
public class BasicRelationServiceImpl extends SuperServiceImpl<BasicRelationMapper, BasicRelation> implements BaseService<BasicRelation> {

    @Resource
    private BasicRelationMapper basicRelationMapper;

    @Override
    public BaseDao<BasicRelation> getRepository() {
        return basicRelationMapper;
    }


    /**
     * 根据项目id按照关系类型进行分组
     *
     * @param projectId
     * @return
     */
    public List<RelationCount> groupByRelCode(String projectId) {
        List<RelationCount> list = basicRelationMapper.groupByRelCode(projectId);
        return list;
    }

}
