
/**
 * <pre>
 *
 * 描述：嵌套页面管理实体类定义
 * 表:w_nest_config
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-24 16:28:17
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
@TableName(value = "w_nest_config")
public class NestConfig  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public NestConfig() {
    }

    //主键
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //子系统编码
    @TableField(value = "SUBSYSTEM_CODE_")
    private String subsystemCode;
    //子系统名称
    @TableField(value = "SUBSYSTEM_NAME_")
    private String subsystemName;
    //子系统地址
    @TableField(value = "SUBSYSTEM_URL_")
    private String subsystemUrl;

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



