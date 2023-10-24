package com.redxun.constructionJidian.core.vo;

import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * 对象、信息
 *
 * @author 孙率众
 */
@Data
public class ObjectInfoPointVo {

    /**
     * 信息点
     */
    InfoPointBasicObjectParamDto infoPoint;
    /**
     * 机电id
     */
    private String id;
    /**
     * 项目id
     */
    private String projectId;
    /**
     * 类型名称
     */
    private String className;
    /**
     * 类型编码
     */
    private String classCode;
    /**
     * 名称
     */
    private String localName;
    /**
     * 编码
     */
    private String localId;
    /**
     * 所在楼层
     */
    private String floorName;
    /**
     * 所在建筑
     */
    private String buildingName;

    /**
     * 读数
     */
    private String type;

    /**
     * 读数
     */
    private String reading;

    /**
     * basicSystem转ObjectInfoPointVo
     *
     * @param basicSystem
     * @return
     */
    public static ObjectInfoPointVo basicSystem2ObjectInfoPointVo(BasicSystem basicSystem) {
        ObjectInfoPointVo objectInfoPointVo = new ObjectInfoPointVo();
        BeanUtils.copyProperties(basicSystem, objectInfoPointVo);
        return objectInfoPointVo;
    }
}
