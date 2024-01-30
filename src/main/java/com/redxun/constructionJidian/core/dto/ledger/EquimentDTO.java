package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class EquimentDTO {
    @Excel(name = "序号", orderNum = "1", width = 25)
    private Integer index;
    @Excel(name = "设备类型", orderNum = "2", width = 25)
    private Object type;
    @Excel(name = "设备编码", orderNum = "3", width = 25)
    private Object localId;
    @Excel(name = "设备名称", orderNum = "3", width = 25)
    private Object localName;
    @Excel(name = "所属系统", orderNum = "4", width = 25)
    private Object system;
}
