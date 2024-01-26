package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class ProjectDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "项目名称", orderNum = "2", width = 25)
    private Object projectName;
    @Excel(name = "项目ID（机电ID）", orderNum = "4", width = 25)
    private Object jdProjectId;
    @Excel(name = "省市区", orderNum = "5", width = 25)
    private Object shengshiqu;
    @Excel(name = "建筑层数", orderNum = "6", width = 25)
    private Object maxFloor;
    @Excel(name = "气候带", orderNum = "7", width = 25)
    private Object climateZone;
    @Excel(name = "经度", orderNum = "8", width = 25)
    private Object longitude;
    @Excel(name = "纬度", orderNum = "9", width = 25)
    private Object latitude;
    @Excel(name = "开业时间", orderNum = "10", width = 25)
    private Object businessOpeningTime;
}
