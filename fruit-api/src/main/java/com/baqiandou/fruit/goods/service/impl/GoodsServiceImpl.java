package com.baqiandou.fruit.goods.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.constant.Constant;
import com.baqiandou.fruit.common.db.dao.ActivityDao;
import com.baqiandou.fruit.common.db.dao.StoreInfoDao;
import com.baqiandou.fruit.common.db.entity.ActivityEntity;
import com.baqiandou.fruit.common.db.mapper.GoodsInfoMapper;
import com.baqiandou.fruit.common.enumm.IsDeleteEnum;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.jwt.JwtUtils;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.goods.dto.ActivityGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.AreaGoodsInfoDetailDTO;
import com.baqiandou.fruit.goods.dto.GoodsInfoListDTO;
import com.baqiandou.fruit.goods.dto.IndexActivityDTO;
import com.baqiandou.fruit.goods.param.ActivityGoodsDetailParam;
import com.baqiandou.fruit.goods.param.ActivityGoodsListParam;
import com.baqiandou.fruit.goods.param.GoodsDetailParam;
import com.baqiandou.fruit.goods.param.GoodsListParam;
import com.baqiandou.fruit.goods.service.GoodsService;
import com.baqiandou.fruit.user.dto.UserDTO;
import com.baqiandou.fruit.user.enums.RolePermissionEnum;
import com.baqiandou.fruit.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class GoodsServiceImpl implements GoodsService {

    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private ActivityDao activityDao;

    @Resource
    private UserService userService;

    @Override
    public GnPage<GoodsInfoListDTO> list(GoodsListParam goodsListParam) {
        if (goodsListParam.getSortType() == null || goodsListParam.getSortType() == 0) {
            goodsListParam.setSortType(1);
        }
        if (StrUtil.isEmpty(goodsListParam.getCityCode())) {
            goodsListParam.setCityCode(Constant.DEFAULT_CITY);
        }

        boolean isLogin = StrUtil.isNotEmpty(goodsListParam.getXAuthToken()) && !JwtUtils.isTokenExpired(goodsListParam.getXAuthToken());
        UserDTO userDTO = null;
        if (StrUtil.isNotEmpty(goodsListParam.getXAuthToken())) {
            userDTO = userService.getInfo(JwtUtils.getUserDTOSimple(goodsListParam.getXAuthToken()));
        }

        Page<GoodsInfoListDTO> page;
        if (goodsListParam.getIsIndex() != null && goodsListParam.getIsIndex() != 0) {
            // 首页热门推荐：只要商品勾选了首页即可展示，不强依赖area_goods_info
            page = goodsInfoMapper.indexList(goodsListParam.ofPage(), goodsListParam);
        } else {
            page = goodsInfoMapper.list(goodsListParam.ofPage(), goodsListParam);
        }
        if (!isLogin || ObjectUtil.isNull(userDTO) || !RolePermissionEnum.THREE.getValue().equals(userDTO.getRolePermission())) {
            page.getRecords().forEach(goods -> {
                goods.setSalePrice(BigDecimal.ZERO).setPriceLabel("");
            });
        }

        return new GnPage(page.getTotal(), page.getRecords());
    }

    @Override
    public IndexActivityDTO activityGoodsList(ActivityGoodsListParam activityGoodsListParam) {
        ActivityEntity activityEntity = activityDao.lambdaQuery()
                .eq(ActivityEntity::getStatus, StatusEnum.NORMAL.getValue())
                .eq(ActivityEntity::getIsDelete, IsDeleteEnum.NORMAL.getValue())
                .lt(ActivityEntity::getStartTime, new Date())
                .gt(ActivityEntity::getEndTime, new Date())
                .last("limit 1")
                .one();
        if (ObjectUtil.isNull(activityEntity)) {
            return null;
        }
        activityGoodsListParam.setActivityId(activityEntity.getActivityId());

        if (StrUtil.isEmpty(activityGoodsListParam.getCityCode())) {
            activityGoodsListParam.setCityCode(Constant.DEFAULT_CITY);
        }

        boolean isLogin = StrUtil.isNotEmpty(activityGoodsListParam.getXAuthToken()) && !JwtUtils.isTokenExpired(activityGoodsListParam.getXAuthToken());
        UserDTO userDTO = null;
        if (StrUtil.isNotEmpty(activityGoodsListParam.getXAuthToken())) {
            userDTO = userService.getInfo(JwtUtils.getUserDTOSimple(activityGoodsListParam.getXAuthToken()));
        }

        Page<GoodsInfoListDTO> page = goodsInfoMapper.activityGoodsList(activityGoodsListParam.ofPage(), activityGoodsListParam);;
        if (!isLogin || ObjectUtil.isNull(userDTO) || !RolePermissionEnum.THREE.getValue().equals(userDTO.getRolePermission())) {
            page.getRecords().forEach(goods -> {
                goods.setSalePrice(BigDecimal.ZERO)
                        .setPriceLabel("")
                        .setGoodsName("【" + activityEntity.getPrefix() + "】" + goods.getGoodsName());
            });
        } else {
            page.getRecords().forEach(goods -> {
                goods.setGoodsName("【" + activityEntity.getPrefix() + "】" + goods.getGoodsName());
            });
        }
        IndexActivityDTO indexActivityDTO = new IndexActivityDTO();
        indexActivityDTO.setPage(new GnPage(page.getTotal(), page.getRecords()))
                .setActivityTitle(activityEntity.getTitle())
                .setActivityDescription(activityEntity.getDescription());

        return indexActivityDTO;
    }

    @Override
    public AreaGoodsInfoDetailDTO detail(GoodsDetailParam goodsDetailParam) {
        if (StrUtil.isEmpty(goodsDetailParam.getGoodsInfoCode())) {
            return new AreaGoodsInfoDetailDTO();
        }
        if (StrUtil.isEmpty(goodsDetailParam.getCityCode())) {
            goodsDetailParam.setCityCode(Constant.DEFAULT_CITY);
        }

        boolean isLogin = StrUtil.isNotEmpty(goodsDetailParam.getXAuthToken()) && !JwtUtils.isTokenExpired(goodsDetailParam.getXAuthToken());
        UserDTO userDTO = null;
        if (StrUtil.isNotEmpty(goodsDetailParam.getXAuthToken())) {
            userDTO = userService.getInfo(JwtUtils.getUserDTOSimple(goodsDetailParam.getXAuthToken()));
        }

        AreaGoodsInfoDetailDTO detail = goodsInfoMapper.detail(goodsDetailParam.getGoodsInfoCode(), goodsDetailParam.getCityCode());
        if (!isLogin || ObjectUtil.isNull(userDTO) || !RolePermissionEnum.THREE.getValue().equals(userDTO.getRolePermission())) {
            if (ObjectUtil.isNotNull(detail)) {
                detail.setPriceLabel("").setSalePrice(BigDecimal.ZERO);
            }
        }

        return detail;
    }

    @Override
    public ActivityGoodsInfoDetailDTO activityGoodsDetail(ActivityGoodsDetailParam activityGoodsDetailParam) {
        ActivityEntity activityEntity = activityDao.lambdaQuery()
                .eq(ActivityEntity::getStatus, StatusEnum.NORMAL.getValue())
                .eq(ActivityEntity::getIsDelete, IsDeleteEnum.NORMAL.getValue())
                .lt(ActivityEntity::getStartTime, new Date())
                .gt(ActivityEntity::getEndTime, new Date())
                .last("limit 1")
                .one();
        if (ObjectUtil.isNull(activityEntity)) {
            throw new BizException("活动商品不存在");
        }

        if (StrUtil.isEmpty(activityGoodsDetailParam.getCityCode())) {
            activityGoodsDetailParam.setCityCode(Constant.DEFAULT_CITY);
        }

        boolean isLogin = StrUtil.isNotEmpty(activityGoodsDetailParam.getXAuthToken()) && !JwtUtils.isTokenExpired(activityGoodsDetailParam.getXAuthToken());
        UserDTO userDTO = null;
        if (StrUtil.isNotEmpty(activityGoodsDetailParam.getXAuthToken())) {
            userDTO = userService.getInfo(JwtUtils.getUserDTOSimple(activityGoodsDetailParam.getXAuthToken()));
        }

        ActivityGoodsInfoDetailDTO detail = goodsInfoMapper.activityGoodsDetail(activityGoodsDetailParam.getGoodsInfoCode(), activityGoodsDetailParam.getCityCode());;
        if (!isLogin || ObjectUtil.isNull(userDTO) || !RolePermissionEnum.THREE.getValue().equals(userDTO.getRolePermission())) {
            if (ObjectUtil.isNotNull(detail)) {
                detail.setPriceLabel("").setSalePrice(BigDecimal.ZERO);
            }
        }
        if (ObjectUtil.isNotNull(detail)) {
            detail.setActivityTitle(activityEntity.getTitle())
                    .setActivityPrefix(activityEntity.getPrefix())
                    .setGoodsDescription(activityEntity.getDescription())
                    .setGoodsName("【" + activityEntity.getPrefix() + "】" + detail.getGoodsName());
        }

        return detail;
    }
}
