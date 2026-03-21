package com.baqiandou.fruit.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baqiandou.fruit.common.db.dao.TallySheetDao;
import com.baqiandou.fruit.common.db.dao.TallySheetGoodsDao;
import com.baqiandou.fruit.common.db.entity.TallySheetEntity;
import com.baqiandou.fruit.common.db.entity.TallySheetGoodsEntity;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.enumm.PayTypeEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.platform.PayFactory;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.UnifiedTradeRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.order.dto.*;
import com.baqiandou.fruit.order.enums.TallySheetStatusEnum;
import com.baqiandou.fruit.order.param.DateSignListParam;
import com.baqiandou.fruit.order.param.GoodsPayParam;
import com.baqiandou.fruit.order.param.TallySheetDetailParam;
import com.baqiandou.fruit.order.service.TallySheetService;
import com.baqiandou.fruit.user.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 分类实现
 * @author surjur
 */
@Slf4j
@Service
public class TallySheetServiceImpl implements TallySheetService {

    /**
     * 货款支付回调地址
     */
    @Value("${wx.pay.goods-notify-url}")
    private String goodsNotifyUrl;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private TallySheetGoodsDao tallySheetGoodsDao;

    @Resource
    private PayFactory payFactory;

    @Override
    public List<DateSignDTO> dateSignList(DateSignListParam dateSignListParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        List<TallySheetEntity> list = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(TallySheetEntity::getStoreInfoCode, dateSignListParam.getStoreInfoCode())
                .likeRight(TallySheetEntity::getCreateTime, dateSignListParam.getYearAndMonth())
                .orderByAsc(TallySheetEntity::getCreateTime)
                .list();

        List<DateSignDTO> dateSignList = new ArrayList<>();
        list.forEach(tallySheetEntity -> {
            DateSignDTO dateSignDTO = new DateSignDTO();
            dateSignDTO.setDate(DateUtil.format(tallySheetEntity.getCreateTime(), "yyyy-MM-dd"))
                    .setStatus(tallySheetEntity.getStatus())
                    .setTallySheetCode(tallySheetEntity.getTallySheetCode());
            dateSignList.add(dateSignDTO);
        });

        return dateSignList;
    }

    @Override
    public TallySheetDetailDTO detail(TallySheetDetailParam tallySheetDetailParam) {
        UserDTO userDTO = ShiroUtil.getUser();
        TallySheetDetailDTO tallySheetDetailDTO = new TallySheetDetailDTO();

        TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tallySheetDetailParam.getTallySheetCode())
                .eq(TallySheetEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .one();
        if (ObjectUtil.isNull(tallySheet)) {
            throw new BizException("收货单不存在");
        }
        TallySheetDTO tallySheetDTO = BeanUtil.toBean(tallySheet, TallySheetDTO.class);
        tallySheetDTO.setGoodsTotalCount(0);

        List<TallySheetGoodsEntity> goodsList = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, tallySheetDetailParam.getTallySheetCode())
                .gt(TallySheetGoodsEntity::getGoodsNum, 0)
                .list();
        List<TallySheetGoodsDTO> tallySheetGoodsList = new ArrayList<>();
        goodsList.forEach(goods -> {
            tallySheetGoodsList.add(BeanUtil.toBean(goods, TallySheetGoodsDTO.class));
            tallySheetDTO.setGoodsTotalCount(tallySheetDTO.getGoodsTotalCount() + goods.getGoodsNum());
        });

        tallySheetDetailDTO.setTallySheet(tallySheetDTO).setTallySheetGoodsList(tallySheetGoodsList);

        return tallySheetDetailDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public GoodsPayDTO goodsPay(GoodsPayParam goodsPayParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, goodsPayParam.getTallySheetCode())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("收货单不存在");
        }
        if (!tallySheetEntity.getStatus().equals(TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue())) {
            throw new BizException("收货单不是待支付货款，无法支付");
        }
        tallySheetEntity.setUserOrderNo(StringUtil.generateDataUniqueCode())
                .setUpdateTime(new Date());
        tallySheetDao.updateById(tallySheetEntity);

        UnifiedTradeRequest unifiedTradeRequest = new UnifiedTradeRequest();
        unifiedTradeRequest.setOrderNo(tallySheetEntity.getUserOrderNo())
                .setAmount(tallySheetEntity.getActualRealPayAmount())
                .setBody("派果果货款[" + tallySheetEntity.getTallySheetCode() + "]")
                .setPlatform(Channel.WECHAT_MINI_PROGRAM.getValue())
                .setClientIp(goodsPayParam.getClientIp())
                .setThirdAccountId(userDTO.getThirdAccountUid())
                .setNotifyUrl(goodsNotifyUrl);
        PayResponse payResponse = payFactory.getPayClient(PayTypeEnum.WECHAT).unifiedTrade(unifiedTradeRequest);
        if (!payResponse.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
            throw new BizException("支付失败，请联系客服~");
        }

        GoodsPayDTO goodsPayDTO = new GoodsPayDTO();
        goodsPayDTO.setWxJsapiCustomSignature(payResponse.getWxJsapiCustomSignature());

        return goodsPayDTO;
    }
}
