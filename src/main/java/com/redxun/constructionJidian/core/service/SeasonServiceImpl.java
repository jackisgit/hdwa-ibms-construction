package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Season;
import com.redxun.constructionJidian.core.mapper.SeasonMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [季节设定]业务服务类
 */
@Service
public class SeasonServiceImpl extends SuperServiceImpl<SeasonMapper, Season> implements BaseService<Season> {

    @Resource
    private SeasonMapper seasonMapper;

    @Override
    public BaseDao<Season> getRepository() {
        return seasonMapper;
    }

}
