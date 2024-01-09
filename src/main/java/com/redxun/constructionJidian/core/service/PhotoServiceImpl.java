package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.Photo;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.PhotoMapper;
import com.redxun.constructionJidian.core.vo.PhotoVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * [图片管理]业务服务类
 */
@Slf4j
@Service
public class PhotoServiceImpl extends SuperServiceImpl<PhotoMapper, Photo> implements BaseService<Photo> {

    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Resource
    private PhotoMapper photoMapper;

    @Override
    public BaseDao<Photo> getRepository() {
        return photoMapper;
    }

    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            //参数转换
            Map<String, String> params = queryData.getParams();
            Page<Photo> page = new Page(queryData.getPageNo(), queryData.getPageSize());
            Photo photoParam = new Photo();
            photoParam.setProjectId(params.get("projectId"));
            final String className = params.get("className");
            final String classCodeParam = params.get("classCode");
            photoParam.setClassCode(classCodeParam);
            final LambdaQueryWrapper<Photo> lambdaQueryWrapper = new LambdaQueryWrapper<Photo>().setEntity(photoParam);
            if (!StringUtils.isEmpty(className)) {
                final List<SystemEquipmentType> list = systemEquipmentTypeService.list(
                        new LambdaQueryWrapper<SystemEquipmentType>().like(SystemEquipmentType::getName, className));
                String classCode = CollectionUtils.isEmpty(list) ? null : list.get(0).getClassCode();
                lambdaQueryWrapper.eq(Photo::getClassCode, classCode);
            }
            page = this.page(page, lambdaQueryWrapper);
            final List<Photo> listPhoto = page.getRecords();
            List<Photo> listPhotoVo = new ArrayList<>();
            if (!CollectionUtils.isEmpty(listPhoto)) {
                for (Photo photo : listPhoto) {
                    final List<SystemEquipmentType> systemEquipmentTypeList = systemEquipmentTypeService.getByClassCode(photo.getClassCode());
                    final PhotoVo photoVo = PhotoVo.photoToPhotoVo(
                            photo, CollectionUtils.isEmpty(systemEquipmentTypeList) ? null : systemEquipmentTypeList.get(0).getName());
                    listPhotoVo.add(photoVo);
                }
            }
            page.setRecords(listPhotoVo);
            jsonResult.setPageData(page);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception var10) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(var10));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(var10));
        }

        return jsonResult;
    }
}
