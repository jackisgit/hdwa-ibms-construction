package com.redxun.constructionJidian.core.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * 关系明细
 *
 * @author 孙率众
 */
@Data
public class RelationDetail extends BasicRelation {


    /**
     * 主对象类型
     */
    @Excel(name = "主对象类型", orderNum = "1", width = 25)
    private String objectFromType;

    /**
     * 主对象名称
     */
    @Excel(name = "主对象名称", orderNum = "1", width = 25)
    private String objectFromName;

    /**
     * +
     * 从对象类型
     */
    @Excel(name = "从对象类型", orderNum = "1", width = 25)
    private String objectToType;

    /**
     * 从对象名称
     */
    @Excel(name = "从对象名称", orderNum = "1", width = 25)
    private String objectToName;

    public static RelationDetail basicRelation2RelationDetail(BasicRelation basicRelation) {
        RelationDetail relationDetail = new RelationDetail();
        BeanUtils.copyProperties(basicRelation, relationDetail);
        // todo 根据类型查询项目、建筑、空间、楼层、系统、设备等显示名称、类型等显示数据。
        relationDetail.setObjectFromName("主对象名称");
        relationDetail.setObjectFromType("主对象类型");
        relationDetail.setObjectToName("从对象名称");
        relationDetail.setObjectToType("从对象类型");
        return relationDetail;
    }
}
