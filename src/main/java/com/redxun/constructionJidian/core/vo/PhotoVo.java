package com.redxun.constructionJidian.core.vo;

import com.redxun.constructionJidian.core.entity.Photo;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.service.SystemEquipmentTypeServiceImpl;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 图片管理Vo
 *
 * @author 孙率众
 */
@Data
public class PhotoVo extends Photo {

    @Autowired
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    /**
     * 编码名称
     */
    private String className;

    /**
     * @param photo
     */
    public static PhotoVo photoToPhotoVo(Photo photo,String className) {
        PhotoVo photoVo = new PhotoVo();
        BeanUtils.copyProperties(photo, photoVo);
        photoVo.setClassName(className);
        return photoVo;
    }
}
