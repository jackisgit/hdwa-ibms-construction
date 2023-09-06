package com.redxun.constructionJidian.core.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.Infopoint;
import lombok.Data;

/**
 * 信息点
 *
 * @author 孙率众
 */
@Data
public class BasicObjectParamVo extends BasicObjectParam {
    /**
     * 点位名称(空间、系统、设备名称)
     */
    @Excel(name = "对象名称", orderNum = "1", width = 25)
    private String localName;
    /**
     * 点位编号（信息点表）
     */
    @Excel(name = "点位编号", orderNum = "2", width = 25)
    private String infoPointCode;
    /**
     * 参数名称（信息点表）
     */
    @Excel(name = "参数名称", orderNum = "3", width = 25)
    private String infoPointName;
    /**
     * 功能号（信息点表）
     */
    @Excel(name = "功能号", orderNum = "4", width = 25)
    private Integer infopointGnh;
    /**
     * 下拉框选项（信息点表）
     */
    @Excel(name = "下拉框选项", orderNum = "5", width = 25)
    private String dataSource;

    /**
     * 通过infopoint组装BasicObjectParamVo
     *
     * @param infopoint
     * @return
     */
    public static BasicObjectParamVo infopoint2BasicObjectParamVo(Infopoint infopoint) {
        BasicObjectParamVo basicObjectParamVo = new BasicObjectParamVo();
        basicObjectParamVo.setInfoPointCode(infopoint.getCode());
        basicObjectParamVo.setInfoPointName(infopoint.getName());
        basicObjectParamVo.setInfopointGnh(infopoint.getGnh());
        basicObjectParamVo.setDataSource(infopoint.getDataSource());
        return basicObjectParamVo;
    }

}
