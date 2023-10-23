package com.redxun.constructionJidian.core.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import lombok.Data;

/**
 * 信息点
 *
 * @author 孙率众
 */
@Data
public class BasicObjectParamDto extends BasicObjectParam {
    /**
     * 点位名称(空间、系统、设备名称)
     */
    @Excel(name = "对象名称", orderNum = "2", width = 25)
    private String localName;
    /**
     * 点位编号（信息点表）
     */
    @Excel(name = "点位编号", orderNum = "5", width = 25)
    private String infoPointCode;
    /**
     * 参数名称（信息点表）
     */
    @Excel(name = "参数名称", orderNum = "6", width = 25)
    private String infoPointName;
    /**
     * 功能号（信息点表）
     */
    private String infoPointGnh;
    /**
     * 类型
     */
    private String infoPointType;
    /**
     * 类型
     */
    private String unit;
    /**
     * 下拉框选项（信息点表）
     */
    private String dataSource;

    /**
     * 通过infoPoint组装BasicObjectParamVo
     *
     * @param infoPoint
     * @return
     */
    public static BasicObjectParamDto infoPoint2BasicObjectParamVo(InfoPoint infoPoint) {
        BasicObjectParamDto basicObjectParamDto = new BasicObjectParamDto();
        basicObjectParamDto.setInfoPointId(infoPoint.getId());
        basicObjectParamDto.setInfoPointCode(infoPoint.getCode());
        basicObjectParamDto.setInfoPointName(infoPoint.getName());
        basicObjectParamDto.setInfoPointGnh(infoPoint.getGnh());
        basicObjectParamDto.setInfoPointType(infoPoint.getType());
        basicObjectParamDto.setUnit(infoPoint.getUnit());
        basicObjectParamDto.setDataSource(infoPoint.getDataSource());
        return basicObjectParamDto;
    }

}
