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
public class RelationDetailVo extends BasicRelation {


    /**
     * 主对象类型
     */
    @Excel(name = "主对象类型", orderNum = "1", width = 25)
    private String objFromType;

    /**
     * 主对象名称
     */
    @Excel(name = "主对象名称", orderNum = "1", width = 25)
    private String objFromName;

    /**
     * +
     * 从对象类型
     */
    @Excel(name = "从对象类型", orderNum = "1", width = 25)
    private String objToType;

    /**
     * 从对象名称
     */
    @Excel(name = "从对象名称", orderNum = "1", width = 25)
    private String objToName;

    public static RelationDetailVo basicRelation2RelationDetail(BasicRelation basicRelation) {
        RelationDetailVo relationDetailVo = new RelationDetailVo();
        BeanUtils.copyProperties(basicRelation, relationDetailVo);
        // todo 根据类型查询项目、建筑、空间、楼层、系统、设备等显示名称、类型等显示数据。
        relationDetailVo.setObjFromName("主对象名称");
        relationDetailVo.setObjFromType("主对象类型");
        relationDetailVo.setObjToName("从对象名称");
        relationDetailVo.setObjToType("从对象类型");
        return relationDetailVo;
    }
}
