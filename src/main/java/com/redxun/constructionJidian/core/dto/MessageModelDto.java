package com.redxun.constructionJidian.core.dto;

import lombok.Data;

import java.util.Date;
import java.util.UUID;

/**
 * 设备列表发送集团大数据中心标准格式
 *
 * @author ssz
 */
@Data
public class MessageModelDto {

    /**
     * 消息编号
     */
    private String msgID = UUID.randomUUID().toString().replace("-", "");
    /**
     * 发送时间戳
     */
    private Date sendTime = new Date();
    /**
     * 广场代码
     */
    private String buildingCode = "";
    /**
     * 消息类型
     */
    private String msgType = "DEVLIST";
    /**
     * 文档版本
     */
    private String version = "v1.0";
    /**
     * 数据批次号
     */
    private int batchNo;
    /**
     * 操作类型
     */
    private String operationType = "I";
    /**
     * 数据变化时间
     */
    private Date operationTime;
    /**
     * 设备ID
     */
    private String deviceUID = "";
    /**
     * 慧云设备名称
     */
    private String deviceCnName = "";
    /**
     * 设备类型
     */
    private String deviceType = "";
    /**
     * 所属子系统
     */
    private String systemCode = "";
    /**
     * 安装位置
     */
    private String mountSite = "";
    /**
     * 设备描述
     */
    private String deviceDesc = "";
    /**
     * 工程设备ID
     */
    private String GCDeviceID = "";

}
