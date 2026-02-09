package com.hdwa.constructionJidian.core.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.hdwa.constructionJidian.core.entity.BasicObjectParam;
import lombok.Data;

/**
 * 信息点
 *
 * @author 孙率众
 */
@Data
public class InfoPointBasicObjectParamDto extends BasicObjectParam {
    /**
     * 点位名称(空间、系统、设备名称)
     */
    @Excel(name = "对象编码", orderNum = "2", width = 25)
    private String localId;

    @Excel(name = "对象名称", orderNum = "3", width = 25)
    private String localName;
    /**
     * 点位编号（信息点表）
     */
    @Excel(name = "点位编号", orderNum = "6", width = 25)
    private String infoPointCode;
    /**
     * 参数名称（信息点表）
     */
    @Excel(name = "参数名称", orderNum = "7", width = 25)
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

}
