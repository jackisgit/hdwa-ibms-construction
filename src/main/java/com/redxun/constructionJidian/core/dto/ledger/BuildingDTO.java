package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class BuildingDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "建筑编码", orderNum = "2", width = 25)
    private Object localId;
    @Excel(name = "建筑名称", orderNum = "2", width = 25)
    private Object localName;
}
