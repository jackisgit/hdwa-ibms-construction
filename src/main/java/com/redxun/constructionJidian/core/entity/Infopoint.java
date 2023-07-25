
/**
 * <pre>
 *
 * 描述：信息点定义表实体类定义
 * 表:w_infopoint
 * 作者：孙率众
 * 邮箱: 
 * 日期:2023-07-25 17:01:27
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
@TableName(value = "w_infopoint")
public class Infopoint  extends BaseExtEntity<java.lang.String> {

    @JsonCreator
    public Infopoint() {
    }

    //主键
    @TableId(value = "ID_",type = IdType.INPUT)
	private String id;

    //类型编码
    @TableField(value = "CLASS_CODE_")
    private String classCode;
    //信息点编码,同类型下唯一,标准驼峰格式
    @TableField(value = "CODE_")
    private String code;
    //公司ID
    @TableField(value = "COMPANY_ID_")
    private String companyId;
    //项目构建是否显示
    @TableField(value = "CONTRUCTION_SHOW_")
    private Integer contructionShow;
    //创建人名称
    @TableField(value = "CREATE_BY_NAME")
    private String createByName;
    //数据源取值范围/枚举值清单等,根据dataType有不同的内容
    @TableField(value = "DATA_SOURCE_")
    private String dataSource;
    //数据类型
    @TableField(value = "DATA_TYPE_")
    private String dataType;
    //是否DMP
    @TableField(value = "DMP_")
    private Integer dmp;
    //功能号
    @TableField(value = "GNH_")
    private Integer gnh;
    //慧云批量控制是否显示
    @TableField(value = "HUIYUN_BATCH_CONTROL_SHOW_")
    private Integer huiyunBatchControlShow;
    //慧云是否显示
    @TableField(value = "HUIYUN_SHOW_")
    private Integer huiyunShow;
    //流程实例ID
    @TableField(value = "INST_ID_")
    private String instId;
    //状态
    @TableField(value = "INST_STATUS_")
    private String instStatus;
    //信息点名称
    @TableField(value = "NAME_")
    private String name;
    //父ID
    @TableField(value = "PARENT_ID_")
    private String parentId;
    //项目id
    @TableField(value = "PROJECT_ID_")
    private String projectId;
    //外键
    @TableField(value = "REF_ID_")
    private String refId;
    //排序
    @TableField(value = "SORT_")
    private Integer sort;
    //系统，多个用，隔开,边端使用
    @TableField(value = "SYSTEM_")
    private String system;
    //信息点类型1基础参数；2（设定）.3（运行）动态参数
    @TableField(value = "TYPE_")
    private String type;
    //单位
    @TableField(value = "UNIT_")
    private String unit;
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
        this.id=pkId;
    }


    /**
    生成子表属性的Array List
    */

}



