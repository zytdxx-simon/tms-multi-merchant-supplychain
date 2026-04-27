package com.baqiandou.fruit.store.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baqiandou.fruit.common.cache.UserRedisCache;
import com.baqiandou.fruit.common.db.dao.OpenCityDao;
import com.baqiandou.fruit.common.db.dao.StoreInfoDao;
import com.baqiandou.fruit.common.db.entity.OpenCityEntity;
import com.baqiandou.fruit.common.db.entity.StoreInfoEntity;
import com.baqiandou.fruit.common.enumm.StatusEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.param.BaseParam;
import com.baqiandou.fruit.common.util.ShiroUtil;
import com.baqiandou.fruit.common.util.StringUtil;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.store.dto.*;
import com.baqiandou.fruit.store.param.ApplyDetailParam;
import com.baqiandou.fruit.store.param.ApplySubmitParam;
import com.baqiandou.fruit.store.param.B2bAuthParam;
import com.baqiandou.fruit.store.param.ModifyAddressParam;
import com.baqiandou.fruit.store.param.StoreDetailParam;
import com.baqiandou.fruit.store.service.StoreService;
import com.baqiandou.fruit.user.dto.UserDTO;
import com.baqiandou.fruit.user.enums.AuditStatusEnum;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author surjur
 */
@Service
public class StoreServiceImpl implements StoreService {

    @Resource
    private StoreInfoDao storeInfoDao;

    @Resource
    private OpenCityDao openCityDao;

    @Resource
    private UserRedisCache userRedisCache;

    @Override
    public GnPage<ApplyListDTO> applyList(BaseParam baseParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        LambdaQueryWrapper<StoreInfoEntity> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode());
        Page<StoreInfoEntity> page = storeInfoDao.page(baseParam.ofPage(), lambdaQueryWrapper);
        List<ApplyListDTO> applyListDTOList = new ArrayList<>();
        page.getRecords().forEach(storeInfoEntity -> {
            ApplyListDTO applyListDTO = BeanUtil.toBean(storeInfoEntity, ApplyListDTO.class);
            applyListDTOList.add(applyListDTO);
        });

        return new GnPage<>(page.getTotal(), applyListDTOList);
    }

    @Override
    public ApplyDetailDTO applyDetail(ApplyDetailParam applyDetailParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery().eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(StoreInfoEntity::getApplyCode, applyDetailParam.getApplyCode())
                .one();

        return BeanUtil.toBean(storeInfoEntity, ApplyDetailDTO.class);
    }

    @Override
    public String applySubmit(ApplySubmitParam applySubmitParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        StoreInfoEntity storeInfoEntity = new StoreInfoEntity();
        boolean isNew = true;
        if (StrUtil.isNotEmpty(applySubmitParam.getApplyCode())) {
            storeInfoEntity = storeInfoDao.lambdaQuery()
                    .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                    .eq(StoreInfoEntity::getApplyCode, applySubmitParam.getApplyCode())
                    .one();
            if (ObjectUtil.isNull(storeInfoEntity)) {
                throw new BizException("申请单号无效");
            }
            //如果是审核中、审核通过的单子，不能进行修改
            if (AuditStatusEnum.AUDIT.getValue().equals(storeInfoEntity.getAuditStatus())
                    || AuditStatusEnum.APPROVED.getValue().equals(storeInfoEntity.getAuditStatus())) {
                throw new BizException("审核中或者审核通过的申请单无法修改");
            }
            isNew = false;
        }
        if (isNew) {
            storeInfoEntity.setApplyCode(StringUtil.generateDataUniqueCode())
                    .setStoreInfoCode(StringUtil.generateDataUniqueCode());
        }
        storeInfoEntity.setContactName(applySubmitParam.getContactName())
                .setContactPhone(applySubmitParam.getContactPhone())
                .setStoreName(applySubmitParam.getStoreName())
                .setMerchantInfoCode(userDTO.getUserInfoCode())
                .setProvince(applySubmitParam.getProvince())
                .setProvinceCode(applySubmitParam.getProvinceCode())
                .setCity(applySubmitParam.getCity())
                .setCityCode(applySubmitParam.getCityCode())
                .setRegion(applySubmitParam.getRegion())
                .setRegionCode(applySubmitParam.getRegionCode())
                .setAddress(applySubmitParam.getAddress())
                .setLon(applySubmitParam.getLon())
                .setLat(applySubmitParam.getLat())
                .setShopImage(applySubmitParam.getShopImage())
                .setRemark(applySubmitParam.getRemark())
                .setApplyTime(new Date())
                .setAuditStatus(AuditStatusEnum.AUDIT.getValue());
        storeInfoEntity.insertOrUpdate();

        //清除缓存，让商户权限更新
        userRedisCache.deleteUserId(userDTO);

        return storeInfoEntity.getApplyCode();
    }

    @Override
    public List<Tree<String>> openCity(BaseParam baseParam) {
        List<OpenCityEntity> list = openCityDao.lambdaQuery().list();
        List<OpenCityDTO> openCityList = new ArrayList<>();
        list.forEach(openCityEntity -> {
            openCityList.add(BeanUtil.toBean(openCityEntity, OpenCityDTO.class));
        });

        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("code")
                .setParentIdKey("parent_code")
                .setDeep(2);

        List<Tree<String>> tree = TreeUtil.build(openCityList, "0", treeNodeConfig, (object, treeNode) -> {
            treeNode.setId(object.getCode());
            treeNode.setParentId(object.getParentCode());
            treeNode.setName(object.getName());
        });

        return tree;
    }

    @Override
    public GnPage<SwitchListDTO> switchList(BaseParam baseParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        LambdaQueryWrapper<StoreInfoEntity> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(StoreInfoEntity::getAuditStatus, AuditStatusEnum.APPROVED.getValue())
                .eq(StoreInfoEntity::getStatus, StatusEnum.NORMAL.getValue())
                .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode());
        Page<StoreInfoEntity> page = storeInfoDao.page(baseParam.ofPage(), lambdaQueryWrapper);
        List<SwitchListDTO> list = new ArrayList<>();
        page.getRecords().forEach(storeInfoEntity -> {
            list.add(BeanUtil.toBean(storeInfoEntity, SwitchListDTO.class));
        });

        return new GnPage<>(page.getTotal(), list);
    }

    @Override
    public StoreInfoDTO detail(StoreDetailParam storeDetailParam) {
        StoreInfoEntity storeInfo = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getStoreInfoCode, storeDetailParam.getStoreInfoCode())
                .one();

        return BeanUtil.toBean(storeInfo, StoreInfoDTO.class);
    }

    @Override
    public void modifyAddress(ModifyAddressParam modifyAddressParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getStoreInfoCode, modifyAddressParam.getStoreInfoCode())
                .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .one();

        if (ObjectUtil.isNull(storeInfoEntity)) {
            throw new BizException("门店不存在");
        }

        storeInfoEntity.setAddress(modifyAddressParam.getAddress())
                .setLon(modifyAddressParam.getLon())
                .setLat(modifyAddressParam.getLat())
                .setUpdateTime(new Date());
        storeInfoDao.updateById(storeInfoEntity);
    }

    @Override
    public String b2bAuth(B2bAuthParam b2bAuthParam) {
        UserDTO userDTO = ShiroUtil.getUser();

        // 查找该商户是否已有B2B授权记录（取最新的已审核通过门店）
        StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery()
                .eq(StoreInfoEntity::getMerchantInfoCode, userDTO.getUserInfoCode())
                .eq(StoreInfoEntity::getAuditStatus, AuditStatusEnum.APPROVED.getValue())
                .orderByDesc(StoreInfoEntity::getApplyTime)
                .last("LIMIT 1")
                .one();

        boolean isNew = (storeInfoEntity == null);
        if (isNew) {
            storeInfoEntity = new StoreInfoEntity();
            storeInfoEntity.setApplyCode(StringUtil.generateDataUniqueCode())
                    .setStoreInfoCode(StringUtil.generateDataUniqueCode())
                    .setMerchantInfoCode(userDTO.getUserInfoCode())
                    .setApplyTime(new Date());
        }

        // 将B2B插件返回的授权信息写入门店记录
        storeInfoEntity
                .setStoreName(b2bAuthParam.getStoreName())
                .setContactPhone(b2bAuthParam.getContactPhone())
                .setContactName(b2bAuthParam.getContactName())
                .setAddress(b2bAuthParam.getAddress())
                .setStoreType(b2bAuthParam.getStoreType())
                .setBusinessName(b2bAuthParam.getBusinessName())
                .setBusinessId(b2bAuthParam.getBusinessId())
                .setB2bOpenid(b2bAuthParam.getB2bOpenid())
                // B2B插件已经通过微信官方认证，直接设为审核通过
                .setAuditStatus(AuditStatusEnum.APPROVED.getValue())
                .setStatus(StatusEnum.NORMAL.getValue())
                .setApprovedTime(new Date())
                .setUpdateTime(new Date());

        storeInfoEntity.insertOrUpdate();

        // 清除缓存，让商户权限立即更新
        userRedisCache.deleteUserId(userDTO);

        return storeInfoEntity.getStoreInfoCode();
    }
}
