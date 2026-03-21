package me.zhengjie.platform.kuaimai.client;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.kuaimai.core.bean.ResponseEnvelope;
import com.kuaimai.core.util.RequestTool;
import com.kuaimai.core.util.SignTool;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.platform.kuaimai.constant.ApiPath;
import me.zhengjie.platform.kuaimai.request.TsplTemplatePrintRequest;

import java.util.HashMap;

/**
 * @author surjur
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class KuaimaiCustomClient {

    private String appId;

    private String appSecret;

    private String host;


    //注意如下的appid等都是写死的，在对应的快麦打印机云打印上，购买了打印机后，申请了，通过审核后，可以看到

   /* private String appId="1668848204139";

    private String appSecret="c52ca89f90904366bcc79874b9dbaa09";

    private String host="cloud.kuaimai.com";
    ;*/

    public ResponseEnvelope tsplTemplatePrint(TsplTemplatePrintRequest tsplTemplatePrintRequest) {
        String timestamp = DateUtil.now();
        HashMap<String, Object> map = (HashMap<String, Object>) BeanUtil.beanToMap(tsplTemplatePrintRequest, false, false);
        map.put("appId", appId);
        map.put("timestamp", timestamp);
        map.put("sn", tsplTemplatePrintRequest.getSn());
        map.put("version", "1.0.0");
        String sign = SignTool.createSign(map, appSecret);
        map.put("sign", sign);
        log.info("print........."+map);
        ResponseEnvelope responseEnvelope = RequestTool.postRequest(host + ApiPath.API_CLOUD_PRINT_TSPLTEMPLATEPRINT, map);
        return responseEnvelope;
    }
}
