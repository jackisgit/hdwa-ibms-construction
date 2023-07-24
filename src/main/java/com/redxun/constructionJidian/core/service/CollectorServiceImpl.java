
package com.redxun.constructionJidian.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Collector;
import com.redxun.constructionJidian.core.mapper.CollectorMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [采集器管理]业务服务类
*/
@Service
public class CollectorServiceImpl extends SuperServiceImpl<CollectorMapper, Collector> implements BaseService<Collector> {

    @Resource
    private CollectorMapper collectorMapper;

    @Override
    public BaseDao<Collector> getRepository() {
        return collectorMapper;
    }

}
