/**
 * <pre>
 *
 * 描述：采集器说明实体类定义
 * 表:w_collector_explain
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-25 16:22:27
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


@Setter
@Getter
@Accessors(chain = true)
@TableName(value = "w_collector_explain")
public class CollectorExplain extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public CollectorExplain() {
    }

    //主键
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;

    //​采集器编码
    @TableField(value = "CODE_")
    private String code;
    //采集器名称
    @TableField(value = "NAME_")
    private String name;
    //备注
    @TableField(value = "REMARK_")
    private String remark;


    @Override
    public String getPkId() {
        return id;
    }

    @Override
    public void setPkId(String pkId) {
        this.id = pkId;
    }


    /**
     生成子表属性的Array List
     */

}



