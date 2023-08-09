
package com.redxun.constructionJidian.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Photo;
import com.redxun.constructionJidian.core.mapper.PhotoMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [图片管理]业务服务类
*/
@Service
public class PhotoServiceImpl extends SuperServiceImpl<PhotoMapper, Photo> implements BaseService<Photo> {

    @Resource
    private PhotoMapper photoMapper;

    @Override
    public BaseDao<Photo> getRepository() {
        return photoMapper;
    }

}
