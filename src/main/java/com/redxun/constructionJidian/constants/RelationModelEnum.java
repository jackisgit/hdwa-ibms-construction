package com.redxun.constructionJidian.constants;

import org.apache.commons.lang.StringUtils;

/**
 * @author ssz
 * @description 关系
 */

public enum RelationModelEnum {

    BD2FL("Bd2Fl", "建筑下的楼层", 0, "建筑", "楼层"),
    BD2SP("Bd2Sp", "建筑下的空间", 0, "建筑", "space"),
    FL2SP("Fl2Sp", "楼层下的空间", 0, "楼层", "space"),
    EQCTRL("EqCtrl", "设备控制设备", 1, "equipment", "equipment"),
    EQ2SP("Eq2Sp", "设备所在空间", 1, "equipment", "space"),
    EQ2BD("Eq2Bd", "设备所在建筑", 0, "equipment", "建筑"),
    EQ2FL("Eq2Fl", "设备所在楼层", 0, "equipment", "楼层"),
    EQNORMAL("EqNormal", "照明配电箱供电照明控制模块", 1, "equipment", "equipment"),
    SY2EQ("Sy2Eq", "系统下的设备", 1, "system", "equipment"),
    EQ2CA("Eq2Ca", "设备关联摄像头", 1, "equipment", "equipment"),
    SY2CA("Sy2Ca", "系统关联摄像头", 1, "equipment", "equipment"),
    SP2CA("Sp2Ca", "空间关联摄像头", 1, "equipment", "equipment"),
    SWS2SWP("Sws2Swp", "集水井关联污水泵", 1, "equipment", "equipment");
    /**
     * 关系编码
     */
    private String relCode;
    /**
     * 关系名称
     */
    private String relName;
    /**
     * 是否可编辑，1是，0否
     */
    private int status;
    /**
     * 主对象类型
     */
    private String objFromType;
    /**
     * 从对象类型
     */
    private String objToType;

    RelationModelEnum(String relCode, String relName, int status, String objFromType, String objToType) {
        this.relCode = relCode;
        this.relName = relName;
        this.status = status;
        this.objFromType = objFromType;
        this.objToType = objToType;
    }

    /**
     * @param relCode 关系编码
     * @return
     * @description 根据关系编码获取关系
     */
    public static RelationModelEnum getRelationByRelCode(String relCode) {
        if (StringUtils.isEmpty(relCode)) {
            return null;
        }
        for (RelationModelEnum relation : RelationModelEnum.values()) {
            if (relation.relCode.equals(relCode)) {
                return relation;
            }
        }
        return null;
    }

    /**
     * @param relName 关系名称
     * @return
     * @description 根据关系编码获取关系
     */
    public static RelationModelEnum getRelationByRelName(String relName) {
        if (StringUtils.isEmpty(relName)) {
            return null;
        }
        for (RelationModelEnum relation : RelationModelEnum.values()) {
            if (relation.relName.equals(relName)) {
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getObjFromType() {
        return objFromType;
    }

    public void setObjFromType(String objFromType) {
        this.objFromType = objFromType;
    }

    public String getObjToType() {
        return objToType;
    }

    public void setObjToType(String objToType) {
        this.objToType = objToType;
    }
}
