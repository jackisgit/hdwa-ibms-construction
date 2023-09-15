package com.redxun.constructionJidian.core.dto;

import com.redxun.constructionJidian.core.entity.SysMenu;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SysMenuDTO extends SysMenu {

    /**
     * 1读写， 0只读
     */
    @ApiModelProperty("1可控 0只读")
    private Integer flag;

}
