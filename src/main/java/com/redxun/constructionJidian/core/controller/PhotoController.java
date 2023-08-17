package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.Photo;
import com.redxun.constructionJidian.core.service.PhotoServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/photo")
@Api(tags = "图片管理")
@ClassDefine(title = "图片管理", alias = "PhotoController", path = "/constructionJidian/core/photo", packages = "core", packageName = "子系统名称")
public class PhotoController extends BaseController<Photo> {

    @Autowired
    PhotoServiceImpl photoService;


    @Override
    public BaseService getBaseService() {
        return photoService;
    }

    @Override
    public String getComment() {
        return "图片管理";
    }

}

