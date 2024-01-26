package com.redxun.constructionJidian.core.dto.ledger;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class User {
    @Excel(name = "编号", orderNum = "2", width = 25)
    private Integer id;
    @Excel(name = "用户名称", orderNum = "2", width = 25)
    private String userName;
    @Excel(name = "用户年龄", orderNum = "2", width = 25)
    private String userAge;
}
