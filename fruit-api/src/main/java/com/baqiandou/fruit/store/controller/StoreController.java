package com.baqiandou.fruit.store.controller;

import cn.hutool.core.lang.tree.Tree;
import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.util.JsonResult;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.store.dto.ApplyDetailDTO;
import com.baqiandou.fruit.store.dto.ApplyListDTO;
import com.baqiandou.fruit.store.dto.StoreInfoDTO;
import com.baqiandou.fruit.store.dto.SwitchListDTO;
import com.baqiandou.fruit.store.param.ApplyDetailParam;
import com.baqiandou.fruit.store.param.ApplySubmitParam;
import com.baqiandou.fruit.store.param.B2bAuthParam;
import com.baqiandou.fruit.store.param.ModifyAddressParam;
import com.baqiandou.fruit.store.param.StoreDetailParam;
import com.baqiandou.fruit.store.service.StoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 门店相关
 * @author surjur
 */
@RestController
@RequestMapping(value = "/store")
@Validated
@Slf4j
public class StoreController {

    @Resource
    private StoreService storeService;

    /**
     * 申请单列表
     * @param baseParam
     * @return
     */
    @PostMapping("/applyList")
    public JsonResult applyList(@RequestBody @Valid BaseParam baseParam) {
        GnPage<ApplyListDTO> applyList = storeService.applyList(baseParam);

        return JsonResult.success(applyList);
    }

    /**
     * 申请单详情
     * @param applyDetailParam
     * @return
     */
    @PostMapping("/applyDetail")
    public JsonResult applyDetail(@RequestBody @Valid ApplyDetailParam applyDetailParam) {
        ApplyDetailDTO applyDetailDTO = storeService.applyDetail(applyDetailParam);

        return JsonResult.success(applyDetailDTO);
    }

    /**
     * 增加申请单
     */
    @PostMapping("/applySubmit")
    public JsonResult applySubmit(@RequestBody @Valid ApplySubmitParam applySubmitParam) {
        String applyCode = storeService.applySubmit(applySubmitParam);
        Map<String, String> map = new HashMap<>(1);
        map.put("applyCode", applyCode);

        return JsonResult.success(map);
    }

    /**
     * 开通区域
     */
    @PostMapping("/openCity")
    @GetMapping("/openCity")
    public JsonResult openCity(@RequestBody @Valid BaseParam baseParam) {
        List<Tree<String>> openCity = storeService.openCity(baseParam);

        return JsonResult.success(openCity);
    }

    /**
     * 门店切换列表
     * @param baseParam
     * @return
     */
    @PostMapping("/switchList")
    public JsonResult switchList(@RequestBody @Valid BaseParam baseParam) {
        GnPage<SwitchListDTO> switchList = storeService.switchList(baseParam);

        return JsonResult.success(switchList);
    }

    @PostMapping("/detail")
    public JsonResult detail(@RequestBody @Valid StoreDetailParam storeDetailParam) {
        StoreInfoDTO detail = storeService.detail(storeDetailParam);

        return JsonResult.success(detail);
    }

    @PostMapping("/modifyAddress")
    public JsonResult modifyAddress(@RequestBody @Valid ModifyAddressParam modifyAddressParam) {
        storeService.modifyAddress(modifyAddressParam);

        return JsonResult.success();
    }

    /**
     * B2B门店助手授权提交
     * 接收小程序 bb-plugin 插件返回的门店授权信息，直接将门店设为审核通过状态
     */
    @PostMapping("/b2bAuth")
    public JsonResult b2bAuth(@RequestBody @Valid B2bAuthParam b2bAuthParam) {
        String storeInfoCode = storeService.b2bAuth(b2bAuthParam);
        Map<String, String> map = new HashMap<>(1);
        map.put("storeInfoCode", storeInfoCode);

        return JsonResult.success(map);
    }
}
