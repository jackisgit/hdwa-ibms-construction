package com.redxun.constructionJidian.constants;

import org.apache.commons.lang.StringUtils;

/**
 * @author ssz
 * @description 关系
 */

public enum RelationModel {

    BD2FL("Bd2Fl", "建筑下的楼层", "ArchSubset", 0), BD2SP("Bd2Sp", "建筑下的空间", "ArchSubset", 0),
    FL2SP("Fl2Sp", "楼层下的空间", "ArchSubset", 0), EQCTRL("EqCtrl", "设备控制设备", "MechCtrl", 1),
    EQ2SP("Eq2Sp", "设备服务空间", "MechInArch", 1), EQ2BD("Eq2Bd", "设备所在建筑", "MechInArch", 0),
    EQ2FL("Eq2Fl", "设备所在楼层", "MechInArch", 0), SY2BD("Sy2Bd", "系统所在建筑", "MechInArch", 1),
    SP2SY("Sp2Sy", "空间所属系统", "MechInArch", 1), EQNORMAL("EqNormal", "照明配电箱供电照明控制模块", "MechPower", 1),
    SY2EQ("Sy2Eq", "系统下的设备", "MechSubset", 1);

    /**
     * 关系编码
     */
    private String relCode;
    /**
     * 关系名称
     */
    private String relName;
    /**
     * 图类型
     */
    private String graphCode;
    /**
     * 是否可编辑，1是，0否
     */
    private int status;

    RelationModel(String relCode, String relName, String graphCode, int status) {
        this.relCode = relCode;
        this.relName = relName;
        this.graphCode = graphCode;
        this.status = status;
    }

    /**
     * @param relCode 关系编码
     * @return
     * @description 根据关系编码获取关系
     */
    public static RelationModel getRelation(String relCode) {
        if (StringUtils.isEmpty(relCode)) {
            return null;
        }
        for (RelationModel relation : RelationModel.values()) {
            if (relation.relCode.equals(relCode)) {
                return relation;
            }
        }
        return null;
    }

    public String getRelCode() {
        return relCode;
    }

    public void setRelCode(String relCode) {
        this.relCode = relCode;
    }

    public String getRelName() {
        return relName;
    }

    public void setRelName(String relName) {
        this.relName = relName;
    }

    public String getGraphCode() {
        return graphCode;
    }

    public void setGraphCode(String graphCode) {
        this.graphCode = graphCode;
    }

}
