package com.baqiandou.fruit.common.platform.weixin.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.baqiandou.fruit.common.db.dao.UserThirdAccountInfoDao;
import com.baqiandou.fruit.common.db.entity.UserThirdAccountInfoEntity;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.platform.weixin.constant.WxMpConstant;
import com.baqiandou.fruit.common.platform.weixin.param.*;
import com.baqiandou.fruit.common.util.LogUtil;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author surjur
 */
@Component
public class WxMpTempMsg {

    @Resource
    private WxMpService wxMpService;

    @Resource
    private WxMaService wxMaService;

    @Resource
    private LogUtil logUtil;

    @Resource
    private UserThirdAccountInfoDao thirdAccountDao;

    /**
     * 注册成功提醒(锁粉提醒)
     */
    @Async
    public void registerSuccessMsg(RegisterSuccessMsgParam registerSuccessMsgParam) {
        try {
            Optional<UserThirdAccountInfoEntity> userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, registerSuccessMsgParam.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .eq(UserThirdAccountInfoEntity::getIsAttention, 1)
                    .oneOpt();
            if (userThirdAccountInfoEntity.isPresent()) {
                UserThirdAccountInfoEntity entity = userThirdAccountInfoEntity.get();
                WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder().build();
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(wxMaService.getWxMaConfig().getAppid());
                miniProgram.setPagePath("/public/pages/me/fans");
                templateMessage.setToUser(entity.getThirdAccountUid());
                templateMessage.setTemplateId(WxMpConstant.REGISTER_SUCCESS);
                templateMessage.setMiniProgram(miniProgram);
//                templateMessage.setUrl("www.baidu.com");
                WxMpTemplateData firstData = new WxMpTemplateData("first", "亲，您有新的粉丝", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData one = new WxMpTemplateData("keyword1", registerSuccessMsgParam.getFansNickname(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData two = new WxMpTemplateData("keyword2", registerSuccessMsgParam.getFansId(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData remarkData = new WxMpTemplateData("remark", "如有问题，请联系客服~", WxMpConstant.TEMPLATE_FRONT_COLOR);
                templateMessage.addData(firstData)
                        .addData(one)
                        .addData(two)
                        .addData(remarkData);
                wxMpService.getTemplateMsgService()
                        .sendTemplateMsg(templateMessage);
            }
        } catch (Exception e) {
            logUtil.sendCustomLog("WxMpTempMsg.registerSuccess.exception", registerSuccessMsgParam, "", e);
            logUtil.slf4jLogException(e);
        }
    }

    /**
     * 订单结算成功提醒
     * @param orderSettlementSuccessMsgParam
     */
    @Async
    public void orderSettlementSuccessMsg(OrderSettlementSuccessMsgParam orderSettlementSuccessMsgParam) {
        try {
            Optional<UserThirdAccountInfoEntity> userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, orderSettlementSuccessMsgParam.getUserinfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .eq(UserThirdAccountInfoEntity::getIsAttention, 1)
                    .oneOpt();
            if (userThirdAccountInfoEntity.isPresent()) {
                UserThirdAccountInfoEntity entity = userThirdAccountInfoEntity.get();
                WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder().build();
                //todo: 等小程序路径
//                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
//                miniProgram.setAppid(wxMaService.getWxMaConfig().getAppid());
//                miniProgram.setPagePath("/path/index?a=1");
                templateMessage.setToUser(entity.getThirdAccountUid());
                templateMessage.setTemplateId(WxMpConstant.ORDER_SETTLEMENT_SUCCESS);
//                templateMessage.setMiniProgram(miniProgram);
                templateMessage.setUrl("www.baidu.com");
                WxMpTemplateData firstData = new WxMpTemplateData("first", "尊敬的会员：您的订单已结算！", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData one = new WxMpTemplateData("keyword1", orderSettlementSuccessMsgParam.getGoodsName(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData two = new WxMpTemplateData("keyword2", orderSettlementSuccessMsgParam.getCreateTime(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData three = new WxMpTemplateData("keyword3", orderSettlementSuccessMsgParam.getOrderNo(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData four = new WxMpTemplateData("keyword4", orderSettlementSuccessMsgParam.getRebate(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData five = new WxMpTemplateData("keyword5", orderSettlementSuccessMsgParam.getBalance(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData remarkData = new WxMpTemplateData("remark", "点击查看详情，立即提现~", WxMpConstant.TEMPLATE_FRONT_COLOR);
                templateMessage.addData(firstData)
                        .addData(one)
                        .addData(two)
                        .addData(three)
                        .addData(four)
                        .addData(five)
                        .addData(remarkData);
                wxMpService.getTemplateMsgService()
                        .sendTemplateMsg(templateMessage);
            }
        } catch (Exception e) {
            logUtil.sendCustomLog("WxMpTempMsg.orderSettlementSuccess.exception", orderSettlementSuccessMsgParam, "", e);
            logUtil.slf4jLogException(e);
        }
    }

    /**
     * 收益到账通知
     */
    @Async
    public void incomeReceivedMsg(IncomeReceivedMsgParam incomeReceivedMsgParam) {
        try {
            Optional<UserThirdAccountInfoEntity> userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, incomeReceivedMsgParam.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .eq(UserThirdAccountInfoEntity::getIsAttention, 1)
                    .oneOpt();
            if (userThirdAccountInfoEntity.isPresent()) {
                UserThirdAccountInfoEntity entity = userThirdAccountInfoEntity.get();
                WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder().build();
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(wxMaService.getWxMaConfig().getAppid());
                miniProgram.setPagePath("/public/pages/me/earn");
                templateMessage.setToUser(entity.getThirdAccountUid());
                templateMessage.setTemplateId(WxMpConstant.INCOME_RECEIVED);
                templateMessage.setMiniProgram(miniProgram);
                WxMpTemplateData firstData = new WxMpTemplateData("first", "收益到账通知：", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData one = new WxMpTemplateData("keyword1", incomeReceivedMsgParam.getRebate(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData two = new WxMpTemplateData("keyword2", incomeReceivedMsgParam.getSource(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData three = new WxMpTemplateData("keyword3", incomeReceivedMsgParam.getTime(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData remarkData = new WxMpTemplateData("remark", "您的收益已到账。", WxMpConstant.TEMPLATE_FRONT_COLOR);
                templateMessage.addData(firstData)
                        .addData(one)
                        .addData(two)
                        .addData(three)
                        .addData(remarkData);
                wxMpService.getTemplateMsgService()
                        .sendTemplateMsg(templateMessage);
            }
        } catch (Exception e) {
            logUtil.sendCustomLog("WxMpTempMsg.incomeReceivedMsg.exception", incomeReceivedMsgParam, "", e);
            logUtil.slf4jLogException(e);
        }
    }

    /**
     * 提现到帐通知
     */
    @Async
    public void withdrawalToAccountMsg(WithdrawalToAccountMsgParam withdrawalToAccountMsgParam) {
        try {
            Optional<UserThirdAccountInfoEntity> userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, withdrawalToAccountMsgParam.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .eq(UserThirdAccountInfoEntity::getIsAttention, 1)
                    .oneOpt();
            if (userThirdAccountInfoEntity.isPresent()) {
                UserThirdAccountInfoEntity entity = userThirdAccountInfoEntity.get();
                WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder().build();
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(wxMaService.getWxMaConfig().getAppid());
                miniProgram.setPagePath("/public/pages/me/earn");
                templateMessage.setToUser(entity.getThirdAccountUid());
                templateMessage.setTemplateId(WxMpConstant.INCOME_RECEIVED);
                templateMessage.setMiniProgram(miniProgram);
                WxMpTemplateData firstData = new WxMpTemplateData("first", "您申请的提现金额已到帐。", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData one = new WxMpTemplateData("keyword1", withdrawalToAccountMsgParam.getDate(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData two = new WxMpTemplateData("keyword2", withdrawalToAccountMsgParam.getWay(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData three = new WxMpTemplateData("keyword3", withdrawalToAccountMsgParam.getAmount(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData four = new WxMpTemplateData("keyword3", withdrawalToAccountMsgParam.getPoundage(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData five = new WxMpTemplateData("keyword3", withdrawalToAccountMsgParam.getToAccountAmount(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData remarkData = new WxMpTemplateData("remark", "如有疑问，请联系客服~", WxMpConstant.TEMPLATE_FRONT_COLOR);
                templateMessage.addData(firstData)
                        .addData(one)
                        .addData(two)
                        .addData(three)
                        .addData(four)
                        .addData(five)
                        .addData(remarkData);
                wxMpService.getTemplateMsgService()
                        .sendTemplateMsg(templateMessage);
            }
        } catch (Exception e) {
            logUtil.sendCustomLog("WxMpTempMsg.withdrawalToAccountMsg.exception", withdrawalToAccountMsgParam, "", e);
            logUtil.slf4jLogException(e);
        }
    }

    /**
     * 新预约订单通知
     */
    @Async
    public void newBookingOrderMsg(NewBookingOrderMsgParam newBookingOrderMsgParam) {
        try {
            Optional<UserThirdAccountInfoEntity> userThirdAccountInfoEntity = thirdAccountDao.lambdaQuery()
                    .eq(UserThirdAccountInfoEntity::getUserInfoCode, newBookingOrderMsgParam.getUserInfoCode())
                    .eq(UserThirdAccountInfoEntity::getChannel, Channel.WECHAT_PUBLIC_ACCOUNT.getValue())
                    .eq(UserThirdAccountInfoEntity::getIsAttention, 1)
                    .oneOpt();
            if (userThirdAccountInfoEntity.isPresent()) {
                UserThirdAccountInfoEntity entity = userThirdAccountInfoEntity.get();
                WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder().build();
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(wxMaService.getWxMaConfig().getAppid());
                miniProgram.setPagePath("/pages/tabbar/home");
                templateMessage.setToUser(entity.getThirdAccountUid());
                templateMessage.setTemplateId(WxMpConstant.NEW_BOOKING_ORDER);
                templateMessage.setMiniProgram(miniProgram);
                WxMpTemplateData firstData = new WxMpTemplateData("first", "小主小主！点餐啦~\uD83D\uDE18", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData one = new WxMpTemplateData("keyword1", newBookingOrderMsgParam.getDate(), WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData two = new WxMpTemplateData("keyword2", "领红包，再点餐(饿了么|美团)", WxMpConstant.TEMPLATE_FRONT_COLOR);
                WxMpTemplateData remarkData = new WxMpTemplateData("remark", "不要忘记点餐哦，照顾好自己，么么哒~", WxMpConstant.TEMPLATE_FRONT_COLOR);
                templateMessage.addData(firstData)
                        .addData(one)
                        .addData(two)
                        .addData(remarkData);
                wxMpService.getTemplateMsgService()
                        .sendTemplateMsg(templateMessage);
            }
        } catch (Exception e) {
            logUtil.sendCustomLog("WxMpTempMsg.newBookingOrderMsg.exception", newBookingOrderMsgParam, "", e);
            logUtil.slf4jLogException(e);
        }
    }
}
