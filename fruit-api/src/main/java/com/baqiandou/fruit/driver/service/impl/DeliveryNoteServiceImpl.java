package com.baqiandou.fruit.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.db.dao.*;
import com.baqiandou.fruit.common.db.entity.*;
import com.baqiandou.fruit.common.db.mapper.TallySheetMapper;
import com.baqiandou.fruit.common.enumm.Channel;
import com.baqiandou.fruit.common.enumm.DeliveryStatusEnum;
import com.baqiandou.fruit.common.enumm.PayTypeEnum;
import com.baqiandou.fruit.common.enumm.TallySheetOperationLogActionEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.platform.PayFactory;
import com.baqiandou.fruit.common.platform.constant.PayConstant;
import com.baqiandou.fruit.common.platform.request.UnifiedTradeRequest;
import com.baqiandou.fruit.common.platform.response.PayResponse;
import com.baqiandou.fruit.common.util.LogUtil;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.driver.dto.DeliveryNoteCollectDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteDetailDTO;
import com.baqiandou.fruit.driver.dto.DeliveryNoteListDTO;
import com.baqiandou.fruit.driver.param.*;
import com.baqiandou.fruit.driver.service.DeliveryNoteService;
import com.baqiandou.fruit.goods.enums.GoodsTypeEnum;
import com.baqiandou.fruit.order.dto.TallySheetDTO;
import com.baqiandou.fruit.order.dto.TallySheetGoodsDTO;
import com.baqiandou.fruit.order.enums.OrderInfoStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetDeliveryStatusEnum;
import com.baqiandou.fruit.order.enums.TallySheetStatusEnum;
import com.baqiandou.fruit.order.service.OrderService;
import com.baqiandou.fruit.user.dto.UserDTO;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * @author surjur
 */
@Service
public class DeliveryNoteServiceImpl implements DeliveryNoteService {

    /**
     * 货款支付回调地址
     */
    @Value("${wx.pay.goods-notify-url}")
    private String goodsNotifyUrl;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private TallySheetMapper tallySheetMapper;

    @Resource
    private DriverInfoDao driverInfoDao;

    @Resource
    private TallySheetGoodsDao tallySheetGoodsDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private TallySheetOperationLogDao tallySheetOperationLogDao;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private OrderService orderService;

    @Resource
    private LogUtil logUtil;

    @Resource
    private PayFactory payFactory;

    @Override
    public GnPage<DeliveryNoteListDTO> list(DeliveryNoteListParam deliveryNoteListParam) {
        if (null == deliveryNoteListParam.getCurrentLon() || null == deliveryNoteListParam.getCurrentLat()) {
            throw new BizException("当前司机定位不能为空");
        }

        UserDTO userDTO = ShiroUtil.getUser();
        deliveryNoteListParam.setDeliveryPhone(userDTO.getPhone());

        Page<TallySheetEntity> list = tallySheetMapper.list(new Page<>(deliveryNoteListParam.getPageNo(), deliveryNoteListParam.getPageSize()), deliveryNoteListParam);

        List<DeliveryNoteListDTO> deliveryNoteListDTOList = new ArrayList<>();
        list.getRecords().forEach(tallySheetEntity -> {
            DeliveryNoteListDTO deliveryNoteListDTO = BeanUtil.toBean(tallySheetEntity, DeliveryNoteListDTO.class);
            if (TallySheetStatusEnum.TO_CHECK.getValue().equals(tallySheetEntity.getStatus())) {
                deliveryNoteListDTO.setExpectDeliveryTime(DateUtil.parseDateTime(DateUtil.today() + " 12:00:00"));
            } else {
                deliveryNoteListDTO.setExpectDeliveryTime(tallySheetEntity.getCheckTime());
            }
            deliveryNoteListDTOList.add(deliveryNoteListDTO);
        });

        return new GnPage<>(list.getTotal(), deliveryNoteListDTOList);
    }

    @Override
    public void batchDelivery(BatchDeliveryParam batchDeliveryParam) {
        if (batchDeliveryParam.getTallySheetCodeList().size() == 0) {
            throw new BizException("收货单号不能为空");
        }

        UserDTO userDTO = ShiroUtil.getUser();

        batchDeliveryParam.getTallySheetCodeList().forEach(tallySheetCode -> {
            try {
                tallySheetDao.lambdaUpdate().eq(TallySheetEntity::getTallySheetCode, tallySheetCode)
                        .eq(TallySheetEntity::getDeliveryStatus, TallySheetDeliveryStatusEnum.FOR_SHIPPING.getValue())
                        .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                        .set(TallySheetEntity::getDeliveryStatus, TallySheetDeliveryStatusEnum.TO_BE_SERVED.getValue())
                        .set(TallySheetEntity::getDeliveryTime, new Date())
                        .update();
            } catch (Exception e) {
                logUtil.sendCustomLog("DeliveryNoteServiceImpl.batchDelivery", tallySheetCode, null, e);
            }
        });
    }

    @Override
    public DeliveryNoteCollectDTO collect(CollectTallySheetParam collectTallySheetParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, collectTallySheetParam.getTallySheetCode())
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.HAD_REVIEW.getValue())
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("采集失败，送货单不存在");
        }
        if (StrUtil.isNotEmpty(tallySheetEntity.getDeliveryPhone())) {
             if (!tallySheetEntity.getDeliveryPhone().equals(userDTO.getPhone())) {
                 throw new BizException("当前送货单已被他人采集");
             }
             if (tallySheetEntity.getDeliveryPhone().equals(userDTO.getPhone())) {
                 throw new BizException("您已采集该送货单，无需重复采集");
             }
        }

        DriverInfoEntity driverInfoEntity = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverInfoCode, userDTO.getUserInfoCode())
                .one();

        tallySheetEntity.setDeliveryPhone(driverInfoEntity.getDriverPhone())
                .setDeliveryName(driverInfoEntity.getDriverName())
                .setStatus(TallySheetStatusEnum.TO_CHECK.getValue())
                .setAllocateDriverTime(new Date())
                .setUpdateTime(new Date());
        tallySheetDao.updateById(tallySheetEntity);

        DeliveryNoteCollectDTO deliveryNoteCollectDTO = new DeliveryNoteCollectDTO();
        deliveryNoteCollectDTO.setStoreContactName(tallySheetEntity.getStoreContactName())
                .setStoreContactPhone(tallySheetEntity.getStoreContactPhone())
                .setDeliveryAddress(tallySheetEntity.getDeliveryAddress())
                .setTallySheetCode(tallySheetEntity.getTallySheetCode());

        return deliveryNoteCollectDTO;
    }

    @Override
    public DeliveryNoteDetailDTO detail(DeliverNoteDetailParam deliverNoteDetailParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, deliverNoteDetailParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .one();
        if (ObjectUtil.isNull(tallySheet)) {
            throw new BizException("送货单不存在");
        }
        TallySheetDTO tallySheetDTO = BeanUtil.toBean(tallySheet, TallySheetDTO.class);
        tallySheetDTO.setGoodsTotalCount(0);
        tallySheetDTO.setGoodsTotalWeight(BigDecimal.ZERO);

        List<TallySheetGoodsEntity> goodsList = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, deliverNoteDetailParam.getTallySheetCode())
                .list();
        List<TallySheetGoodsDTO> tallySheetGoodsList = new ArrayList<>();
        goodsList.forEach(goods -> {
            tallySheetGoodsList.add(BeanUtil.toBean(goods, TallySheetGoodsDTO.class));
            tallySheetDTO.setGoodsTotalCount(tallySheetDTO.getGoodsTotalCount() + goods.getGoodsNum());
            if (goods.getPriceUnit().equals("斤")) {
                tallySheetDTO.setGoodsTotalWeight(tallySheetDTO.getGoodsTotalWeight().add(goods.getActualTotalWeight()));
            }
        });

        DeliveryNoteDetailDTO deliveryNoteDetailDTO = new DeliveryNoteDetailDTO();
        deliveryNoteDetailDTO.setTallySheet(tallySheetDTO).setTallySheetGoodsList(tallySheetGoodsList);

        return deliveryNoteDetailDTO;
    }

    @Override
    public TallySheetGoodsDTO singleGoodsDetail(SingleGoodsDetailParam singleGoodsDetailParam) {
        LambdaQueryChainWrapper<TallySheetGoodsEntity> query = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, singleGoodsDetailParam.getTallySheetCode());
        if (StrUtil.isNotEmpty(singleGoodsDetailParam.getGoodsType())) {
            query.eq(TallySheetGoodsEntity::getGoodsType, singleGoodsDetailParam.getGoodsType())
                    .eq(TallySheetGoodsEntity::getGoodsInfoCode, singleGoodsDetailParam.getGoodsCode());
        } else {
            String goodsType = StrUtil.sub(Convert.toStr(Integer.parseInt(singleGoodsDetailParam.getGoodsCode())), 0, 1);
            String goodsId = StrUtil.sub(Convert.toStr(Integer.parseInt(singleGoodsDetailParam.getGoodsCode())), 1, 100);
            if (goodsType.equals("1")) {
                query.eq(TallySheetGoodsEntity::getGoodsType, GoodsTypeEnum.AREA.getValue());
                //查询商品信息获取商品编码
                AreaGoodsInfoEntity goodsInfo = areaGoodsInfoDao.lambdaQuery()
                        .eq(AreaGoodsInfoEntity::getAreaGoodsInfoId, Integer.parseInt(goodsId))
                        .one();
                query.eq(TallySheetGoodsEntity::getGoodsInfoCode, goodsInfo.getAreaGoodsInfoCode());
            } else {
                query.eq(TallySheetGoodsEntity::getGoodsType, GoodsTypeEnum.ACTIVITY.getValue());
                //查询商品信息获取商品编码
                ActivityGoodsInfoEntity goodsInfo = activityGoodsInfoDao.lambdaQuery()
                        .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoId, Integer.parseInt(goodsId))
                        .one();
                query.eq(TallySheetGoodsEntity::getGoodsInfoCode, goodsInfo.getActivityGoodsInfoCode());
            }
        }

        TallySheetGoodsEntity tallySheetGoodsEntity = query.one();
        if (ObjectUtil.isNull(tallySheetGoodsEntity)) {
            throw new BizException("识别的商品条形码/二维码有误或当前送货单无此商品，请核对后再试");
        }

        return BeanUtil.toBean(tallySheetGoodsEntity, TallySheetGoodsDTO.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void goodsScanCheck(GoodsCheckParam goodsCheckParam) {
        if (null == goodsCheckParam.getActualTotalWeight()) {
            throw new BizException("实际总重量/总数量不能为空");
        }
        if (null == goodsCheckParam.getGoodsNum()) {
            throw new BizException("商品数量不能为空");
        }

        UserDTO userDTO = ShiroUtil.getUser();
        DriverInfoEntity driverInfoEntity = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverInfoCode, userDTO.getUserInfoCode())
                .one();
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, goodsCheckParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("送货单不存在");
        }
        TallySheetGoodsEntity tallySheetGoodsEntity = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, goodsCheckParam.getTallySheetCode())
                .eq(TallySheetGoodsEntity::getGoodsInfoCode, goodsCheckParam.getGoodsCode())
                .eq(TallySheetGoodsEntity::getGoodsType, goodsCheckParam.getGoodsType())
                .last("for update")
                .one();

        //生成操作日志
        TallySheetOperationLogActionEnum tallySheetOperationLogActionEnum = TallySheetOperationLogActionEnum.getByValue("scan_check");
        TallySheetOperationLogEntity tallySheetOperationLogEntity = new TallySheetOperationLogEntity();
        String operationContent = "";
        if (tallySheetGoodsEntity.getPriceUnit().equals("斤")) {
            operationContent += "\n 把校核件数 " + tallySheetGoodsEntity.getCheckNumber() + " 改成 " + (tallySheetGoodsEntity.getCheckNumber() + goodsCheckParam.getGoodsNum())
                    + "\n 把校核总重 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + tallySheetGoodsEntity.getActualTotalWeight().add(goodsCheckParam.getActualTotalWeight());
        } else {
            operationContent += "\n 把校核总量 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + tallySheetGoodsEntity.getActualTotalWeight().add(goodsCheckParam.getActualTotalWeight());
        }
        if (StrUtil.isNotEmpty(operationContent)) {
            operationContent = "司机端商品扫码校核：" + tallySheetGoodsEntity.getGoodsName() + operationContent;
            tallySheetOperationLogEntity.setTallySheetCode(tallySheetGoodsEntity.getTallSheetCode())
                    .setGoodsInfoType(tallySheetGoodsEntity.getGoodsType())
                    .setGoodsInfoCode(tallySheetGoodsEntity.getGoodsInfoCode())
                    .setOperationPersonName(driverInfoEntity.getDriverName())
                    .setOperationPersonPhone(driverInfoEntity.getDriverPhone())
                    .setAction(tallySheetOperationLogActionEnum.getMsg())
                    .setOperationContent(operationContent)
                    .setCreateTime(new Date());
            tallySheetOperationLogDao.save(tallySheetOperationLogEntity);
        }

        BigDecimal actualTotalAmount;
        BigDecimal actualDiscountAmount;
        BigDecimal actualRealPayAmount;
        if (tallySheetGoodsEntity.getOriginalSalePrice().compareTo(BigDecimal.ZERO) > 0) {
            actualTotalAmount = tallySheetGoodsEntity.getOriginalSalePrice()
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualDiscountAmount = (tallySheetGoodsEntity.getOriginalSalePrice()
                    .subtract(tallySheetGoodsEntity.getSalePrice()))
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualRealPayAmount = actualTotalAmount.subtract(actualDiscountAmount);
        } else {
            actualTotalAmount = tallySheetGoodsEntity.getSalePrice()
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualDiscountAmount = BigDecimal.ZERO;
            actualRealPayAmount = actualTotalAmount;
        }
        BigDecimal checkSalePrice;
        if (goodsCheckParam.getGoodsNum() == 0) {
            checkSalePrice = BigDecimal.ZERO;
        } else {
            checkSalePrice = goodsCheckParam.getActualTotalWeight()
                    .multiply(tallySheetGoodsEntity.getSalePrice())
                    .divide(Convert.toBigDecimal(goodsCheckParam.getGoodsNum()), 2, RoundingMode.HALF_UP);
        }

        tallySheetEntity.setActualTotalAmount(tallySheetEntity.getActualTotalAmount().add(actualTotalAmount))
                .setActualDiscountAmount(tallySheetEntity.getActualDiscountAmount().add(actualDiscountAmount))
                .setActualRealPayAmount(tallySheetEntity.getActualRealPayAmount().add(actualRealPayAmount))
                .setUpdateTime(new Date());
        tallySheetGoodsEntity.setActualTotalAmount(tallySheetGoodsEntity.getActualDiscountAmount().add(actualTotalAmount))
                .setActualDiscountAmount(tallySheetGoodsEntity.getActualDiscountAmount().add(actualDiscountAmount))
                .setActualRealPayAmount(tallySheetGoodsEntity.getActualRealPayAmount().add(actualRealPayAmount))
                .setCheckSalePrice(checkSalePrice)
                .setActualTotalWeight(tallySheetGoodsEntity.getActualTotalWeight().add(goodsCheckParam.getActualTotalWeight()))
                .setCheckNumber(tallySheetGoodsEntity.getCheckNumber() + goodsCheckParam.getGoodsNum())
                .setIsScan(1)
                .setUpdateTime(new Date());

        //根据实际金额计算需收运费
        BigDecimal freight = orderService.calculateFreight(tallySheetEntity.getActualRealPayAmount());
        tallySheetEntity.setNeedFreightAmount(freight);

        tallySheetDao.updateById(tallySheetEntity);
        tallySheetGoodsDao.updateById(tallySheetGoodsEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void goodsCheck(GoodsCheckParam goodsCheckParam) {
        if (null == goodsCheckParam.getActualTotalWeight()) {
            throw new BizException("实际总重量/总数量不能为空");
        }
        if (null == goodsCheckParam.getGoodsNum()) {
            throw new BizException("商品数量不能为空");
        }

        UserDTO userDTO = ShiroUtil.getUser();
        DriverInfoEntity driverInfoEntity = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverInfoCode, userDTO.getUserInfoCode())
                .one();
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, goodsCheckParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("送货单不存在");
        }
        TallySheetGoodsEntity tallySheetGoodsEntity = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, goodsCheckParam.getTallySheetCode())
                .eq(TallySheetGoodsEntity::getGoodsInfoCode, goodsCheckParam.getGoodsCode())
                .eq(TallySheetGoodsEntity::getGoodsType, goodsCheckParam.getGoodsType())
                .last("for update")
                .one();

        //生成操作日志
        TallySheetOperationLogActionEnum tallySheetOperationLogActionEnum = TallySheetOperationLogActionEnum.getByValue("check");
        TallySheetOperationLogEntity tallySheetOperationLogEntity = new TallySheetOperationLogEntity();
        String operationContent = "";
        if (tallySheetGoodsEntity.getPriceUnit().equals("斤")) {
            if (tallySheetGoodsEntity.getCheckNumber() != goodsCheckParam.getGoodsNum()) {
                operationContent += "\n 把校核件数 " + tallySheetGoodsEntity.getCheckNumber() + " 改成 " + goodsCheckParam.getGoodsNum();
            }
            if (tallySheetGoodsEntity.getActualTotalWeight().compareTo(goodsCheckParam.getActualTotalWeight()) != 0) {
                operationContent += "\n 把校核总重 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + goodsCheckParam.getActualTotalWeight();
            }
        } else {
            if (tallySheetGoodsEntity.getActualTotalWeight().compareTo(goodsCheckParam.getActualTotalWeight()) != 0) {
                operationContent += "\n 把校核总量 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + goodsCheckParam.getActualTotalWeight();
            }
        }
        if (StrUtil.isNotEmpty(operationContent)) {
            operationContent = "司机端商品校核：" + tallySheetGoodsEntity.getGoodsName() + operationContent;
            tallySheetOperationLogEntity.setTallySheetCode(tallySheetGoodsEntity.getTallSheetCode())
                    .setGoodsInfoType(tallySheetGoodsEntity.getGoodsType())
                    .setGoodsInfoCode(tallySheetGoodsEntity.getGoodsInfoCode())
                    .setOperationPersonName(driverInfoEntity.getDriverName())
                    .setOperationPersonPhone(driverInfoEntity.getDriverPhone())
                    .setAction(tallySheetOperationLogActionEnum.getMsg())
                    .setOperationContent(operationContent)
                    .setCreateTime(new Date());
            tallySheetOperationLogDao.save(tallySheetOperationLogEntity);
        }

        BigDecimal actualTotalAmount;
        BigDecimal actualDiscountAmount;
        BigDecimal actualRealPayAmount;
        if (tallySheetGoodsEntity.getOriginalSalePrice().compareTo(BigDecimal.ZERO) > 0) {
            actualTotalAmount = tallySheetGoodsEntity.getOriginalSalePrice()
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualDiscountAmount = (tallySheetGoodsEntity.getOriginalSalePrice()
                    .subtract(tallySheetGoodsEntity.getSalePrice()))
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualRealPayAmount = actualTotalAmount.subtract(actualDiscountAmount);
        } else {
            actualTotalAmount = tallySheetGoodsEntity.getSalePrice()
                    .multiply(goodsCheckParam.getActualTotalWeight());
            actualDiscountAmount = BigDecimal.ZERO;
            actualRealPayAmount = actualTotalAmount;
        }
        BigDecimal checkSalePrice;
        if (goodsCheckParam.getGoodsNum() == 0) {
            checkSalePrice = BigDecimal.ZERO;
        } else {
            checkSalePrice = goodsCheckParam.getActualTotalWeight()
                    .multiply(tallySheetGoodsEntity.getSalePrice())
                    .divide(Convert.toBigDecimal(goodsCheckParam.getGoodsNum()), 2, RoundingMode.HALF_UP);
        }

        tallySheetEntity.setActualTotalAmount(tallySheetEntity.getActualTotalAmount().subtract(tallySheetGoodsEntity.getActualTotalAmount()).add(actualTotalAmount))
                .setActualDiscountAmount(tallySheetEntity.getActualDiscountAmount().subtract(tallySheetGoodsEntity.getActualDiscountAmount()).add(actualDiscountAmount))
                .setActualRealPayAmount(tallySheetEntity.getActualRealPayAmount().subtract(tallySheetGoodsEntity.getActualRealPayAmount()).add(actualRealPayAmount))
                .setUpdateTime(new Date());
        tallySheetGoodsEntity.setActualTotalAmount(actualTotalAmount)
                .setActualDiscountAmount(actualDiscountAmount)
                .setActualRealPayAmount(actualRealPayAmount)
                .setCheckSalePrice(checkSalePrice)
                .setActualTotalWeight(goodsCheckParam.getActualTotalWeight())
                .setCheckNumber(goodsCheckParam.getGoodsNum())
                .setUpdateTime(new Date());

        //根据实际金额计算需收运费
        BigDecimal freight = orderService.calculateFreight(tallySheetEntity.getActualRealPayAmount());
        tallySheetEntity.setNeedFreightAmount(freight);

        tallySheetDao.updateById(tallySheetEntity);
        tallySheetGoodsDao.updateById(tallySheetGoodsEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submit(SubmitParam submitParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, submitParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("送货单不存在");
        }
        if (!TallySheetStatusEnum.TO_CHECK.getValue().equals(tallySheetEntity.getStatus())) {
            throw new BizException("送货单不是待校核状态，无法改成待支付货款状态");
        }

        tallySheetEntity.setStatus(TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue())
                .setDeliveryStatus(DeliveryStatusEnum.HAD_DELIVERED.getValue())
                .setUpdateTime(new Date());
        if (tallySheetEntity.getCheckTime() == null) {
            tallySheetEntity.setCheckTime(new Date());
        }

        //订单状态改为待送达
        orderInfoDao.lambdaUpdate()
                .eq(OrderInfoEntity::getTallySheetCode, tallySheetEntity.getTallySheetCode())
                .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.TO_BE_SERVED.getValue())
                .set(OrderInfoEntity::getDeliveryTime, new Date())
                .update();

        tallySheetDao.updateById(tallySheetEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String showPaymentCode(ShowPaymentCodeParam showPaymentCodeParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, showPaymentCodeParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .last("for update")
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("送货单不存在");
        }
        if (!TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue().equals(tallySheetEntity.getStatus())) {
            throw new BizException("送货单不是待支付货款状态");
        }
        tallySheetEntity.setDriverOrderNo(StringUtil.generateDataUniqueCode())
                .setUpdateTime(new Date());
        tallySheetDao.updateById(tallySheetEntity);

        UnifiedTradeRequest unifiedTradeRequest = new UnifiedTradeRequest();
        unifiedTradeRequest.setOrderNo(tallySheetEntity.getDriverOrderNo())
                .setAmount(tallySheetEntity.getActualRealPayAmount())
                .setBody("集采采货款[" + tallySheetEntity.getTallySheetCode() + "]")
                .setPlatform(Channel.WECHAT_MINI_PROGRAM.getValue())
                .setClientIp(showPaymentCodeParam.getClientIp())
                .setThirdAccountId(userDTO.getThirdAccountUid())
                .setNotifyUrl(goodsNotifyUrl)
                .setTradeType(WxPayConstants.TradeType.NATIVE);
        PayResponse payResponse = payFactory.getPayClient(PayTypeEnum.WECHAT).unifiedTrade(unifiedTradeRequest);
        if (!payResponse.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
            throw new BizException("支付失败，请联系客服~");
        }

        return payResponse.getCodeUrl();
    }

    @Override
    public void remark(RemarkParam remarkParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, remarkParam.getTallySheetCode())
                .eq(TallySheetEntity::getDeliveryPhone, userDTO.getPhone())
                .one();
        if (ObjectUtil.isNull(tallySheetEntity)) {
            throw new BizException("送货单不存在");
        }

        tallySheetEntity.setRemark(remarkParam.getFinishRemark())
                .setRemarkImg(remarkParam.getRemarkImg())
                .setUpdateTime(new Date());

        tallySheetDao.updateById(tallySheetEntity);
    }

}
