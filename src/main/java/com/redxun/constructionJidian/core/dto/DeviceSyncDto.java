package com.redxun.constructionJidian.core.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 日期：2022/9/8
 * @author ：孙率众
 * 功能：通过kafka下发的请求同步消息实体
 */

@Data
@Accessors(chain = true)
public class DeviceSyncDto {

    /**
     * 含义：实施平台项目id
     * 示例："Pj3101150010"
     */
    @NotBlank(message = "实施平台项目ID(projectId)不能为空")
    String projectId;

    /**
     * 含义：实施平台设备id
     * 示例："Eq4403070003690b368ad33b4babb9aca139fbd998ee"
     */
    @NotBlank(message = "实施平台设备ID(eqId)不能为空")
    String eqId;

    /**
     * 含义：设备最新点表
     * 示例：[                                             // 设备参数信息列表
     *         {
     *             paramId: 3,
     *             paramName: "B2F_西观光梯2"
     *             outParamId: "00009272"，
     *             ifCalc: 0，
     *             formula: null，
     *         }，
     *         ......
     *     ]
     */
    List<@Valid Param> params;


    /**
     * 消息id
     * */
    @NotBlank(message = "消息ID(msgId)不能为空")
    String msgId;

    @Data
    @Accessors(chain = true)
    public static class Param {

        /**
         * 含义：实施平台设备id
         * 示例："Eq4403070003690b368ad33b4babb9aca139fbd998ee"
         */
        String eqId;

        /**
         * 含义：实施平台参数id
         * 示例：1
         */
        @NotNull(message = "实施平台参数ID(paramId)不能为空")
        Integer paramId;

        /**
         * 含义：参数名称
         * 示例："室内步行街总人数"
         */
        @NotBlank(message = "子系统参数名称(paramName)不能为空")
        String paramName;

        /**
         * 含义：外部参数id
         * 示例："BACnetIP3.Channel_1.800.BV3"
         */
        @NotBlank(message = "子系统参数ID(outParamId)不能为空")
        String outParamId;

        /**
         * 含义：是否需要计算(1计算0不计算)
         * 示例：1
         */
        Integer ifCalc;

        /**
         * 含义：计算公式
         * 示例："*1000"
         */
        String formula;

        /**
         * 含义：值
         * 示例：12.33
         */
        Double value;

        /**
         * 含义：数据更新时间
         * 示例："2021-01-01 00:00:00"
         */
        String updateTime;

        /**
         * 含义：实施平台采集器编码
         * 示例："KL"
         */
        @NotBlank(message = "实施平台采集器编码(collectCode)不能为空")
        String collectCode;

        /*
         * 状态语句
         */
        String opratorStatusString;

        /**
         * 控制语句
         */
        String opratorControlString;

    }


}
