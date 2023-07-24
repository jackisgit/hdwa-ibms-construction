
/**
 * <pre>
 *
 * 描述：采集器管理实体类定义
 * 表:w_collector
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-24 14:29:08
 * 版权：万达
 * </pre>
 */
package com.redxun.constructionJidian.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.redxun.common.base.entity.BaseExtEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_collector")
public class Collector  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public Collector() {
    }

    //主键
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;

    //采集器编号​
    @TableField(value = "CODE_")
    private String code;
    //采集器名称
    @TableField(value = "NAME_")
    private String name;

    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id=pkId;
    }


    /**
    生成子表属性的Array List
    */

}



