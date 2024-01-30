package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class FloorDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "楼层编码", orderNum = "2", width = 25)
    private Object localId;
    @Excel(name = "楼层名称", orderNum = "2", width = 25)
    private Object localName;
//    @Excel(name = "所属建筑", orderNum = "3", width = 25)
//    private Object building;
}
