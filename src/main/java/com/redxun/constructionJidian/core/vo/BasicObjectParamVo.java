/**
 * <pre>
 *
 * 描述：对象点位（系统、空间、设备）实体类定义
 * 表:w_basic_object_param
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-31 18:59:20
 * 版权：万达
 * </pre>
 */
package com.redxun.constructionJidian.core.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


@Data
public class BasicObjectParamVo extends BasicObjectParam {

    //点位名称
    @Excel(name = "对象名称", orderNum = "1", width = 25)
    private String objectName;

}



