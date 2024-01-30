package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class SpaceDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "空间类型", orderNum = "2", width = 25)
    private Object type;
    @Excel(name = "空间编号", orderNum = "3", width = 25)
    private Object localId;
    @Excel(name = "空间名称", orderNum = "4", width = 25)
    private Object localName;
}
