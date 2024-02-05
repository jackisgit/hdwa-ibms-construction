package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.constants.Constant;
import com.redxun.constructionJidian.core.entity.SystemPhoto;
import com.redxun.constructionJidian.core.mapper.SystemPhotoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * [图片管理]业务服务类
 */
@Slf4j
@Service
public class SystemPhotoServiceImpl extends SuperServiceImpl<SystemPhotoMapper, SystemPhoto> implements BaseService<SystemPhoto> {

    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Resource
    private SystemPhotoMapper systemphotoMapper;

    @Override
    public BaseDao<SystemPhoto> getRepository() {
        return systemphotoMapper;
    }

    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        JsonPageResult jsonResult = JsonPageResult.getSuccess("成功!");
        //参数转换
        Map<String, String> params = queryData.getParams();
        Page<SystemPhoto> page = new Page(queryData.getPageNo(), queryData.getPageSize());
        SystemPhoto photoParam = new SystemPhoto();
        photoParam.setProjectId(params.get(Constant.PROJECT_ID));
        photoParam.setObjectId(params.get(Constant.OBJECT_ID));
        final LambdaQueryWrapper<SystemPhoto> lambdaQueryWrapper = new LambdaQueryWrapper<SystemPhoto>().setEntity(photoParam);
        page = this.page(page, lambdaQueryWrapper);
        final List<SystemPhoto> listPhoto = page.getRecords();
        page.setRecords(listPhoto);
        jsonResult.setPageData(page);
        return jsonResult;
    }
}
