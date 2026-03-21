package me.zhengjie;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import com.kuaimai.core.bean.ResponseEnvelope;
import me.zhengjie.platform.kuaimai.client.KuaimaiCustomClient;
import me.zhengjie.platform.kuaimai.request.TsplTemplatePrintRequest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class KuaimaiPrintTest {

    @Resource
    private KuaimaiCustomClient kuaimaiCustomClient;

    /**
     * 面单机模板打印（页模式）
     * url:/api/cloud/print/tsplTemplatePrint
     * https://open.iot.kuaimai.com/#/apiDocument?id=title4-12
     *
     * @throws InterruptedException
     */
    @Test
    public void tsplTemplatePrint() {
        JSONObject jsonObject = new JSONObject();
        ArrayList<Map<String, Object>> arrayList = new ArrayList<>(1);
        Map<String, Object> map = new HashMap<>();
        map.put("goods_name", "wzz获得余杭区地皮一块");
        map.put("qrcode", "area@20220209323307949436931@20220209323307949436931");
        arrayList.add(map);
        jsonObject.set("by_piece_sticker", arrayList);

        TsplTemplatePrintRequest tsplTemplatePrintRequest = new TsplTemplatePrintRequest();
        tsplTemplatePrintRequest.setSn("KM118MW21430137")
                .setTemplateId(1634955180)
                .setRenderDataJson(jsonObject)
                .setModel(1)
                .setPrintTimes(1);
        ResponseEnvelope responseEnvelope = kuaimaiCustomClient.tsplTemplatePrint(tsplTemplatePrintRequest);

        System.out.println(BeanUtil.beanToMap(responseEnvelope));
    }

}
