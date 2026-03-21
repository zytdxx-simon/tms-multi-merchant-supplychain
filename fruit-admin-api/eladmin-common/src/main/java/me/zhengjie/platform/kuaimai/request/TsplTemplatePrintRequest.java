package me.zhengjie.platform.kuaimai.request;

import cn.hutool.json.JSONObject;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class TsplTemplatePrintRequest {

    /**
     * 序列号
     */
    private String sn;

    /**
     * 模板id
     */
    private Integer templateId;

    /**
     * 模板动态渲染数据 { "bindTable1":[ { "bindkey1":"value1" } ], "bindTable2":[ { "bindkey1":"value1", "bindkey2":"value2" } ] }
     */
    private JSONObject renderDataJson;

    /**
     * 打印方式 0是同步打印，1是异步打印；默认是同步
     */
    private Integer model;

    /**
     * 打印份数
     */
    private Integer printTimes;
}
