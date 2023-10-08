package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.constructionJidian.core.entity.Photo;
import com.redxun.constructionJidian.core.service.PhotoServiceImpl;
import com.redxun.constructionJidian.core.service.SystemEquipmentTypeServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/photo")
@Api(tags = "图片管理")
@ClassDefine(title = "图片管理", alias = "PhotoController", path = "/constructionJidian/core/photo", packages = "core", packageName = "项目构建-机电")
public class PhotoController extends BaseController<Photo> {

    @Resource
    PhotoServiceImpl photoService;

    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;


    @Override
    public BaseService getBaseService() {
        return photoService;
    }

    @Override
    public String getComment() {
        return "图片管理";
    }

    @Override
    @MethodDefine(
            title = "查询数据",
            path = "/query",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "查询条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "查询数据",
            notes = "根据条件查询业务数据记录"
    )
    @PostMapping({"/query"})
    public JsonPageResult query(@RequestBody QueryData queryData) throws Exception {
        return photoService.query(queryData);
    }

}

