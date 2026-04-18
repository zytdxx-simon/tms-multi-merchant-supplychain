package com.baqiandou.fruit.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baqiandou.fruit.common.constant.Constant;
import com.baqiandou.fruit.common.db.dao.ActivityGoodsInfoDao;
import com.baqiandou.fruit.common.db.dao.AreaGoodsInfoDao;
import com.baqiandou.fruit.common.db.dao.FreightTemplateDao;
import com.baqiandou.fruit.common.db.dao.StoreInfoDao;
import com.baqiandou.fruit.common.db.entity.ActivityGoodsInfoEntity;
import com.baqiandou.fruit.common.db.entity.AreaGoodsInfoEntity;
import com.baqiandou.fruit.common.db.entity.FreightTemplateEntity;
import com.baqiandou.fruit.common.db.entity.StoreInfoEntity;
import com.baqiandou.fruit.common.db.mapper.GoodsInfoMapper;
import com.baqiandou.fruit.common.db.mapper.OrderInfoMapper;
import com.baqiandou.fruit.common.enumm.IsDeleteEnum;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.common.enumm.redis.ShoppingCartKeyEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.util.RedisUtil;
import com.baqiandou.fruit.goods.dto.*;
import com.baqiandou.fruit.goods.enums.GoodsTypeEnum;
import com.baqiandou.fruit.goods.param.*;
import com.baqiandou.fruit.goods.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 购物车实现
 * @author surjur
 */
@Slf4j
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private FreightTemplateDao freightTemplateDao;

    @Resource
    private OrderInfoMapper orderInfoMapper;

    @Override
    public void addGoods(AddGoodsParam addGoodsParam) {
        Object cart = redisUtil.get(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + addGoodsParam.getStoreInfoCode());
        ShoppingCartDetailDTO shoppingCartDTO = null;
        if (ObjectUtil.isNotNull(cart)) {
            JSONObject cartJson = JSONUtil.parseObj(cart);
            shoppingCartDTO = BeanUtil.toBean(cartJson, ShoppingCartDetailDTO.class);
        }
        Integer stock = 0;
        ShoppingCartRefreshGoodsDetailDTO goodsDTO = new ShoppingCartRefreshGoodsDetailDTO();
        goodsDTO.setGoodsInfoCode(addGoodsParam.getGoodsInfoCode());
        if (GoodsTypeEnum.ACTIVITY.getValue().equals(addGoodsParam.getGoodsType())) {
            ActivityGoodsInfoEntity activityGoodsInfo = activityGoodsInfoDao.lambdaQuery()
                    .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoCode, addGoodsParam.getGoodsInfoCode())
                    .one();
            stock = activityGoodsInfo.getStock();
            if (DateUtil.compare(activityGoodsInfo.getEndTime(), new Date()) < 0)  {
                throw new BizException("该活动商品已过期，请刷新页面");
            }
            goodsDTO.setEndTime(activityGoodsInfo.getEndTime());
        } else {
            AreaGoodsInfoEntity areaGoodsInfoEntity = areaGoodsInfoDao.lambdaQuery()
                    .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, addGoodsParam.getGoodsInfoCode())
                    .one();
            stock = areaGoodsInfoEntity.getStock();
        }
        if (ObjectUtil.isNotNull(shoppingCartDTO) && ObjectUtil.isNotNull(shoppingCartDTO.getEffective())) {
            AtomicBoolean isExist = new AtomicBoolean(false);

            Integer finalStock = stock;
            shoppingCartDTO.getEffective().forEach(goodsInfo -> {
                if (goodsInfo.getGoodsInfoCode().equals(goodsDTO.getGoodsInfoCode())) {
                    if (goodsInfo.getGoodsNum() >= finalStock) {
                        throw new BizException("该商品库存不足，无法继续添加");
                    }
                    goodsInfo.setGoodsNum(goodsInfo.getGoodsNum() + 1);
                    isExist.set(true);
                }
            });
            //如果该商品不存在购物车
            if (!isExist.get()) {
                goodsDTO.setGoodsType(addGoodsParam.getGoodsType()).setGoodsNum(1).setAddTime(new Date());
                shoppingCartDTO.getEffective().add(goodsDTO);
            }
        } else {
            shoppingCartDTO = new ShoppingCartDetailDTO(new ArrayList<>(), new ArrayList<>());
            goodsDTO.setGoodsType(addGoodsParam.getGoodsType()).setGoodsNum(1).setAddTime(new Date());
            shoppingCartDTO.getEffective().add(goodsDTO);
        }

        //存入redis
        redisUtil.set(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + addGoodsParam.getStoreInfoCode(),
                JSONUtil.toJsonStr(BeanUtil.beanToMap(shoppingCartDTO)));

    }

    @Override
    public void delGoods(DelGoodsParam delGoodsParam) {
        Object cart = redisUtil.get(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + delGoodsParam.getStoreInfoCode());
        JSONObject cartJson = JSONUtil.parseObj(cart);
        ShoppingCartDTO shoppingCartDTO = BeanUtil.toBean(cartJson, ShoppingCartDTO.class);
        List<ShoppingCartGoodsDTO> collect;
        //如果删除类型是过期类型
        if (!delGoodsParam.isEffective()) {
            shoppingCartDTO.setInvalid(new ArrayList<>());
        } else {
            //优化一下前端会传空商品编码的问题
            if (StrUtil.isEmpty(delGoodsParam.getGoodsInfoCode())) {
                shoppingCartDTO.setEffective(new ArrayList<>());
                return;
            }

            collect = shoppingCartDTO.getEffective()
                    .stream()
                    .filter(goods -> !delGoodsParam.getGoodsInfoCode().contains(goods.getGoodsInfoCode()))
                    .collect(Collectors.toList());
            shoppingCartDTO.setEffective(collect);
        }

        //存入redis
        redisUtil.set(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + delGoodsParam.getStoreInfoCode(),
                JSONUtil.toJsonStr(BeanUtil.beanToMap(shoppingCartDTO)));
    }

    @Override
    public void goodsCountChange(GoodsCountChangeParam goodsCountChangeParam) {
        Integer stock = 0;
        ActivityGoodsInfoEntity activityGoodsInfo = activityGoodsInfoDao.lambdaQuery()
                .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoCode, goodsCountChangeParam.getGoodsInfoCode())
                .one();
        if (ObjectUtil.isNotNull(activityGoodsInfo)) {
            stock = activityGoodsInfo.getStock();
        } else {
            AreaGoodsInfoEntity areaGoodsInfoEntity = areaGoodsInfoDao.lambdaQuery()
                    .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, goodsCountChangeParam.getGoodsInfoCode())
                    .one();
            stock = areaGoodsInfoEntity.getStock();
        }

        Object cart = redisUtil.get(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + goodsCountChangeParam.getStoreInfoCode());
        JSONObject cartJson = JSONUtil.parseObj(cart);
        ShoppingCartDTO shoppingCartDTO = BeanUtil.toBean(cartJson, ShoppingCartDTO.class);
        Integer finalStock = stock;
        shoppingCartDTO.getEffective().forEach(goods -> {
            if (goods.getGoodsInfoCode().equals(goodsCountChangeParam.getGoodsInfoCode())) {
                if (goodsCountChangeParam.getCount() > finalStock) {
                    throw new BizException("该商品库存不足，无法继续添加");
                }
                goods.setGoodsNum(goodsCountChangeParam.getCount());
            }
        });

        //存入redis
        redisUtil.set(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + goodsCountChangeParam.getStoreInfoCode(),
                JSONUtil.toJsonStr(BeanUtil.beanToMap(shoppingCartDTO)));
    }

    @Override
    public ShoppingCartDetailDTO refresh(RefreshParam refreshParam) {
        //门店信息
        StoreInfoEntity storeInfo = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getStoreInfoCode, refreshParam.getStoreInfoCode())
                .one();

        // 获取cityCode，与商品列表逻辑保持一致：为空时使用默认城市（西安）
        String cityCode = (storeInfo != null && StrUtil.isNotEmpty(storeInfo.getCityCode()))
                ? storeInfo.getCityCode()
                : Constant.DEFAULT_CITY;
        log.info("购物车refresh，storeInfoCode={}，cityCode={}（门店cityCode={}）",
                refreshParam.getStoreInfoCode(),
                cityCode,
                storeInfo != null ? storeInfo.getCityCode() : "门店不存在");

        Object cart = redisUtil.get(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + refreshParam.getStoreInfoCode());
        ShoppingCartDetailDTO shoppingCartDetailDTO = null;
        if (ObjectUtil.isNotNull(cart)) {
            JSONObject cartJson = JSONUtil.parseObj(cart);
            shoppingCartDetailDTO = BeanUtil.mapToBean(cartJson, ShoppingCartDetailDTO.class, false, CopyOptions.create().setIgnoreCase(false));
            if (ObjectUtil.isNotNull(shoppingCartDetailDTO.getEffective()) && shoppingCartDetailDTO.getEffective().size() > 0) {
                List<String> areaGoodsCodeList = new ArrayList<>();
                List<String> activityGoodsCodeList = new ArrayList<>();
                shoppingCartDetailDTO.getEffective().forEach(goods -> {
                    if (GoodsTypeEnum.AREA.getValue().equals(goods.getGoodsType())) {
                        areaGoodsCodeList.add(goods.getGoodsInfoCode());
                    } else {
                        activityGoodsCodeList.add(goods.getGoodsInfoCode());
                    }
                });
                ShoppingCartDetailDTO finalShoppingCartDTO = shoppingCartDetailDTO;
                List<ShoppingCartRefreshGoodsDetailDTO> effective = finalShoppingCartDTO.getEffective();
                finalShoppingCartDTO.setEffective(new ArrayList<>());
                //区域商品
                if (areaGoodsCodeList.size() > 0) {
                    List<ShoppingCartRefreshAreaGoodsDTO> shoppingCartRefreshAreaGoodsDTOS = goodsInfoMapper
                            .shoppingCartAreaGoodsList(areaGoodsCodeList, cityCode);
                    shoppingCartRefreshAreaGoodsDTOS.forEach(goods -> {
                        ShoppingCartRefreshGoodsDetailDTO goodsDTO = findGoods(goods.getGoodsInfoCode(), effective);
                        //将goods的属性值拷贝到goodsDTO
                        BeanUtil.copyProperties(goods, goodsDTO);
                        //如果是商品已下架或者已删除
                        if (StatusEnum.FREEZE.getValue().equals(goods.getStatus())
                                || IsDeleteEnum.DELETE.getValue().equals(goods.getIsDelete())) {
                            goodsDTO.setReason("商品已下架").setFailureTime(new Date());
                            finalShoppingCartDTO.getInvalid().add(goodsDTO);
                        } else if (goods.getStock() == 0) {//如果商品没有库存
                            goodsDTO.setReason("商品已卖完").setFailureTime(new Date());
                            finalShoppingCartDTO.getInvalid().add(goodsDTO);
                        } else {
                            finalShoppingCartDTO.getEffective().add(goodsDTO);
                        }
                    });
                }
                //活动商品
                if (activityGoodsCodeList.size() > 0) {
                    List<ShoppingCartRefreshActivityGoodsDTO> shoppingCartRefreshActivityGoodsDTOS = goodsInfoMapper
                            .shoppingCartActivityGoodsList(activityGoodsCodeList, cityCode);
                    shoppingCartRefreshActivityGoodsDTOS.forEach(goods -> {
                        ShoppingCartRefreshGoodsDetailDTO goodsDTO = findGoods(goods.getGoodsInfoCode(), effective);
                        //将goods的属性值拷贝到goodsDTO
                        BeanUtil.copyProperties(goods, goodsDTO);
                        //如果是商品已下架或者已删除
                        if (StatusEnum.FREEZE.getValue().equals(goods.getStatus())
                                || IsDeleteEnum.DELETE.getValue().equals(goods.getIsDelete())) {
                            goodsDTO.setReason("商品已下架").setFailureTime(new Date());
                            finalShoppingCartDTO.getInvalid().add(goodsDTO);
                        } else if (goods.getStock() == 0) {//如果商品没有库存
                            goodsDTO.setReason("商品已卖完").setFailureTime(new Date());
                            finalShoppingCartDTO.getInvalid().add(goodsDTO);
                        } else if (DateUtil.compare(goods.getEndTime(), new Date()) < 0) {//活动是否已过期
                            goodsDTO.setReason("该活动已过期").setFailureTime(new Date());
                            finalShoppingCartDTO.getInvalid().add(goodsDTO);
                        } else {
                            finalShoppingCartDTO.getEffective().add(goodsDTO);
                        }
                    });
                }

                //variable is already assigned to this value
                //shoppingCartDetailDTO = finalShoppingCartDTO;

                //存入redis
                redisUtil.set(ShoppingCartKeyEnum.SHOPPING_CART.getValue() + refreshParam.getStoreInfoCode(),
                        JSONUtil.toJsonStr(BeanUtil.beanToMap(BeanUtil.toBean(finalShoppingCartDTO, ShoppingCartDTO.class))));
            }
        }

        return shoppingCartDetailDTO;
    }

    @Override
    public List<FreightTemplateEntity> freightTemplate() {
        return freightTemplateDao.lambdaQuery().orderByAsc(FreightTemplateEntity::getRulePriority).list();
    }

    @Override
    public FreightAndRealPayAmountDTO freightAndRealPayAmount(FreightAndRealPayAmountParam freightAndRealPayAmountParam) {
        BigDecimal freight = orderInfoMapper.sumTodayOrderTotalFreight(freightAndRealPayAmountParam.getStoreInfoCode());
        BigDecimal realPayAmount = orderInfoMapper.sumTodayOrderTotalRealPayAmount(freightAndRealPayAmountParam.getStoreInfoCode());
        FreightAndRealPayAmountDTO freightAndRealPayAmountDTO = new FreightAndRealPayAmountDTO();
        freightAndRealPayAmountDTO.setFreight(freight).setRealPayAmount(realPayAmount);

        return freightAndRealPayAmountDTO;
    }

    private ShoppingCartRefreshGoodsDetailDTO findGoods(String goodsCode, List<ShoppingCartRefreshGoodsDetailDTO> goodsList) {
        Optional<ShoppingCartRefreshGoodsDetailDTO> first = goodsList.stream()
                .filter(goodsDTO -> goodsDTO.getGoodsInfoCode().equals(goodsCode))
                .findFirst();

        return first.orElse(null);
    }
}
