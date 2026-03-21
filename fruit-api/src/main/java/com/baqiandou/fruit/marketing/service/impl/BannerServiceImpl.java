package com.baqiandou.fruit.marketing.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.constant.Constant;
import com.baqiandou.fruit.common.db.dao.BannerDao;
import com.baqiandou.fruit.common.db.entity.BannerEntity;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.marketing.enumm.BannerStatusEnum;
import com.baqiandou.fruit.marketing.param.BannerListParam;
import com.baqiandou.fruit.marketing.service.BannerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerDao bannerDao;

    @Override
    public GnPage<BannerEntity> list(BannerListParam bannerListParam) {
        if (StrUtil.isEmpty(bannerListParam.getCityCode())) {
            bannerListParam.setCityCode(Constant.DEFAULT_CITY);
        }

        List<BannerEntity> list = bannerDao.lambdaQuery()
                .eq(BannerEntity::getCityCode, bannerListParam.getCityCode())
                .eq(BannerEntity::getStatus, BannerStatusEnum.NORMAL.getValue())
                .list();

        return new GnPage<>(Convert.toLong(list.size()), list);
    }
}
