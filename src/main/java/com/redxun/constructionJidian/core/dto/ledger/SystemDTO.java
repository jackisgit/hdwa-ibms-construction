package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class SystemDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "系统编码", orderNum = "2", width = 25)
    private Object localId;
    @Excel(name = "系统名称", orderNum = "3", width = 25)
    private Object localName;
}
