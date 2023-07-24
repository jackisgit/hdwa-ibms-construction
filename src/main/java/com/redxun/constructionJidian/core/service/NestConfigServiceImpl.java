
package com.redxun.constructionJidian.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.NestConfig;
import com.redxun.constructionJidian.core.mapper.NestConfigMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [嵌套页面管理]业务服务类
*/
@Service
public class NestConfigServiceImpl extends SuperServiceImpl<NestConfigMapper, NestConfig> implements BaseService<NestConfig> {

    @Resource
    private NestConfigMapper nestConfigMapper;

    @Override
    public BaseDao<NestConfig> getRepository() {
        return nestConfigMapper;
    }

}
