package com.baqiandou.fruit.store.service;

import cn.hutool.core.lang.tree.Tree;
import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.store.dto.ApplyDetailDTO;
import com.baqiandou.fruit.store.dto.ApplyListDTO;
import com.baqiandou.fruit.store.dto.StoreInfoDTO;
import com.baqiandou.fruit.store.dto.SwitchListDTO;
import com.baqiandou.fruit.store.param.ApplyDetailParam;
import com.baqiandou.fruit.store.param.ApplySubmitParam;
import com.baqiandou.fruit.store.param.ModifyAddressParam;
import com.baqiandou.fruit.store.param.StoreDetailParam;

import java.util.List;

/**
 * @author surjur
 */
public interface StoreService {

    /**
     * 申请单列表
     * @return
     */
    GnPage<ApplyListDTO> applyList(BaseParam baseParam);

    /**
     * 申请单详情
     * @param applyDetailParam
     * @return
     */
    ApplyDetailDTO applyDetail(ApplyDetailParam applyDetailParam);

    /**
     * 申请单提交
     * @param applySubmitParam
     * @return
     */
    String applySubmit(ApplySubmitParam applySubmitParam);

    /**
     * 开放城市
     * @param baseParam
     * @return
     */
    List<Tree<String>> openCity(BaseParam baseParam);

    /**
     * 门店选择列表
     * @param baseParam
     * @return
     */
    GnPage<SwitchListDTO> switchList(BaseParam baseParam);

    /**
     * 门店详情
     * @param storeDetailParam
     * @return
     */
    StoreInfoDTO detail(StoreDetailParam storeDetailParam);

    /**
     * 门店地址修改
     * @param modifyAddressParam
     * @return
     */
    void modifyAddress(ModifyAddressParam modifyAddressParam);
}
