package com.baqiandou.fruit.marketing.service;

import com.baqiandou.fruit.common.db.entity.BannerEntity;
import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.marketing.param.BannerListParam;

/**
 * @author surjur
 */
public interface BannerService {

    /**
     * banner列表
     * @return
     */
    GnPage<BannerEntity> list(BannerListParam bannerListParam);
}
