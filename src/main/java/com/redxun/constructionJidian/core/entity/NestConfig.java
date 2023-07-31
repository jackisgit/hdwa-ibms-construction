/**
 * <pre>
 *
 * 描述：嵌套页面管理实体类定义
 * 表:w_nest_config
 * 作者：孙率众
 * 邮箱:
 * 日期:2023-07-31 19:04:50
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
@TableName(value = "w_nest_config")
public class NestConfig extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public NestConfig() {
    }

    //主键
    @TableId(value = "ID_", type = IdType.INPUT)
    private String id;


    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //子系统编码
    @TableField(value = "SUBSYSTEM_CODE_")
    private String subsystemCode;
    //子系统地址
    @TableField(value = "SUBSYSTEM_URL_")
    private String subsystemUrl;
    //更新人名称
    @TableField(value = "UPDATE_BY_NAME")
    private String updateByName;
    //版本号
    @TableField(value = "UPDATE_VERSION_")
    private Long updateVersion;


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



