/*
*  Copyright 2019-2020 Zheng Jie
*
*  Licensed under the Apache License, Version 2.0 (the "License");
*  you may not use this file except in compliance with the License.
*  You may obtain a copy of the License at
*
*  http://www.apache.org/licenses/LICENSE-2.0
*
*  Unless required by applicable law or agreed to in writing, software
*  distributed under the License is distributed on an "AS IS" BASIS,
*  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*  See the License for the specific language governing permissions and
*  limitations under the License.
*/
package me.zhengjie.modules.goods.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.ActivityGoodsInfoDao;
import me.zhengjie.db.dao.AreaGoodsInfoDao;
import me.zhengjie.db.dao.GoodsInfoDao;
import me.zhengjie.db.entity.ActivityGoodsInfoEntity;
import me.zhengjie.db.entity.AreaGoodsInfoEntity;
import me.zhengjie.db.entity.GoodsInfoEntity;
import me.zhengjie.enums.GoodsInfoStatusEnum;
import me.zhengjie.enums.StatusEnum;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.goods.domain.AreaGoodsInfo;
import me.zhengjie.modules.goods.domain.GoodsInfo;
import me.zhengjie.modules.goods.repository.AreaGoodsInfoRepository;
import me.zhengjie.modules.goods.repository.GoodsInfoRepository;
import me.zhengjie.modules.goods.service.GoodsInfoService;
import me.zhengjie.modules.goods.service.dto.GoodsInfoCreateDto;
import me.zhengjie.modules.goods.service.dto.GoodsInfoDto;
import me.zhengjie.modules.goods.service.dto.GoodsInfoQueryCriteria;
import me.zhengjie.modules.goods.service.mapstruct.GoodsInfoMapper;
import me.zhengjie.modules.system.rest.ImageUploadController;
import me.zhengjie.service.OssService;
import me.zhengjie.utils.*;
import org.jsoup.Jsoup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-09
**/
@Service
@RequiredArgsConstructor
public class GoodsInfoServiceImpl implements GoodsInfoService {

    private final GoodsInfoRepository goodsInfoRepository;
    private final GoodsInfoMapper goodsInfoMapper;
    private final AreaGoodsInfoRepository areaGoodsInfoRepository;


    @Resource
    private OssService ossService;

    @Resource
    private ImageUploadController imageUploadController;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private GoodsInfoDao goodsInfoDao;

    @Override
    public Map<String,Object> queryAll(GoodsInfoQueryCriteria criteria, Pageable pageable){
        if (GoodsInfoStatusEnum.HAS_BEEN_SOLD_OUT.getValue().equals(criteria.getStatus())) {
            criteria.setStatus(null);
            criteria.setStock(0);
        }
        criteria.setIsDelete(0);
        //预估售价
        if (criteria.getForecastPriceStart() == null) {
            criteria.setForecastPriceStart(BigDecimal.ZERO);
        }
        if (criteria.getForecastPriceEnd() == null) {
            criteria.setForecastPriceEnd(Convert.toBigDecimal(100000000));
        }
        criteria.setForecastPrice(new ArrayList<>());
        criteria.getForecastPrice().add(criteria.getForecastPriceStart());
        criteria.getForecastPrice().add(criteria.getForecastPriceEnd());
        //销售单价
        if (criteria.getSalePriceStart() == null) {
            criteria.setSalePriceStart(BigDecimal.ZERO);
        }
        if (criteria.getSalePriceEnd() == null) {
            criteria.setSalePriceEnd(Convert.toBigDecimal(100000000));
        }
        criteria.setSalePrice(new ArrayList<>());
        criteria.getSalePrice().add(criteria.getSalePriceStart());
        criteria.getSalePrice().add(criteria.getSalePriceEnd());
        //实际销量--- 因为有销量为负的情况，这个暂时注释
        if (criteria.getActualSalesStart() == null) {
            criteria.setActualSalesStart(-100000000);
        }
        if (criteria.getActualSalesEnd() == null) {
            criteria.setActualSalesEnd(100000000);
        }
        criteria.setActualSales(new ArrayList<>());
        criteria.getActualSales().add(criteria.getActualSalesStart());
        criteria.getActualSales().add(criteria.getActualSalesEnd());

        Page<GoodsInfo> page = goodsInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(goodsInfoMapper::toDto));
    }

    @Override
    public List<GoodsInfoDto> queryAll(GoodsInfoQueryCriteria criteria){
        if (GoodsInfoStatusEnum.HAS_BEEN_SOLD_OUT.getValue().equals(criteria.getStatus())) {
            criteria.setStatus(null);
            criteria.setStock(0);
        }
        criteria.setIsDelete(0);
        return goodsInfoMapper.toDto(goodsInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public GoodsInfoDto findById(Integer goodsInfoId) {
        GoodsInfo goodsInfo = goodsInfoRepository.findById(goodsInfoId).orElseGet(GoodsInfo::new);
        ValidationUtil.isNull(goodsInfo.getGoodsInfoId(),"GoodsInfo","goodsInfoId",goodsInfoId);
        return goodsInfoMapper.toDto(goodsInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsInfoDto create(GoodsInfoCreateDto resources) {
        if(goodsInfoRepository.findByGoodsInfoCode(resources.getGoodsInfo().getGoodsInfoCode()) != null){
            throw new EntityExistException(GoodsInfo.class,"goods_info_code",resources.getGoodsInfo().getGoodsInfoCode());
        }
        String goodsInfoCode = StringUtils.generateDataUniqueCode();
        resources.getGoodsInfo().setForecastPrice(resources.getGoodsInfo().getForecastWeight().multiply(resources.getGoodsInfo().getSalePrice()));
        resources.getGoodsInfo().setGoodsInfoCode(goodsInfoCode);
        resources.getGoodsInfo().setIsDelete(0);
        resources.getGoodsInfo().setStatus(1);
        resources.getGoodsInfo().setSales(0);
        resources.getGoodsInfo().setActualSales(0);
        resources.getGoodsInfo().setCreateTime(new Date());
        if (StrUtil.isEmpty(resources.getGoodsInfo().getPriceLabel())) {
            resources.getGoodsInfo().setPriceLabel("约" + resources.getGoodsInfo().getForecastPrice() + "/" + resources.getGoodsInfo().getSellUnit());
        }

        //创建区域商品
        resources.getSaleSiteDtoList().forEach(saleSiteDto -> {
            AreaGoodsInfo areaGoodsInfo = new AreaGoodsInfo();
            String priceLabel = StrUtil.isNotEmpty(saleSiteDto.getAreaGoodsInfoPriceLabel())
                    ?saleSiteDto.getAreaGoodsInfoPriceLabel()
                    :"约" + resources.getGoodsInfo().getForecastWeight().multiply(saleSiteDto.getAreaGoodsInfoSalePrice()) + "/" + resources.getGoodsInfo().getSellUnit();
            areaGoodsInfo.setAreaGoodsInfoCode(StringUtils.generateDataUniqueCode())
                    .setGoodsInfoCode(resources.getGoodsInfo().getGoodsInfoCode())
                    .setCityCode(saleSiteDto.getAreaGoodsInfoCityCode())
                    .setCostPrice(saleSiteDto.getAreaGoodsInfoCostPrice())
                    .setSalePrice(saleSiteDto.getAreaGoodsInfoSalePrice())
                    .setPriceLabel(priceLabel)
                    .setStock(saleSiteDto.getAreaGoodsInfoStock())
                    .setIsDelete(0)
                    .setStatus(1)
                    .setSales(0)
                    .setActualSales(0)
                    .setCreateTime(new Date());
            areaGoodsInfoRepository.save(areaGoodsInfo);
        });

        return goodsInfoMapper.toDto(goodsInfoRepository.save(resources.getGoodsInfo()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(GoodsInfoCreateDto goods) {
        GoodsInfo resources = goods.getGoodsInfo();
        GoodsInfo goodsInfo = goodsInfoRepository.findById(resources.getGoodsInfoId()).orElseGet(GoodsInfo::new);
        ValidationUtil.isNull( goodsInfo.getGoodsInfoId(),"GoodsInfo","id",resources.getGoodsInfoId());
        GoodsInfo goodsInfo1 = null;
        goodsInfo1 = goodsInfoRepository.findByGoodsInfoCode(resources.getGoodsInfoCode());
        if(goodsInfo1 != null && !goodsInfo1.getGoodsInfoId().equals(goodsInfo.getGoodsInfoId())){
            throw new EntityExistException(GoodsInfo.class,"goods_info_code",resources.getGoodsInfoCode());
        }
        if (StrUtil.isEmpty(resources.getPriceLabel())) {
            resources.setPriceLabel("约" + resources.getForecastPrice() + "/" + resources.getSellUnit());
        }
        if (ObjectUtil.isNull(resources.getIndexCategoryId())) {
            resources.setIndexCategoryId(0);
        }
        String goodsDetailNew = resources.getGoodsDetail();
        String goodsDetailOld = goodsInfo1.getGoodsDetail();
        //删除就的Detail
        boolean bl1 = removeOldImgFromHtmlStr(goodsDetailNew,goodsDetailOld);

        String PurchaseSpecNew = resources.getPurchaseSpecification();
        String PurchaseSpecOld = goodsInfo1.getPurchaseSpecification();
        //删除就的PurchaseSpecOld
        boolean bl2 = removeOldImgFromHtmlStr(PurchaseSpecNew,PurchaseSpecOld);


        //同步区域商品和活动商品状态 状态下架同步 库存置为0同步 只同步这两种情况
        LambdaUpdateChainWrapper<AreaGoodsInfoEntity> areaGoodsInfoUpdate = areaGoodsInfoDao.lambdaUpdate()
                .eq(AreaGoodsInfoEntity::getGoodsInfoCode, resources.getGoodsInfoCode())
                .set(AreaGoodsInfoEntity::getUpdateTime, new Date());
        LambdaUpdateChainWrapper<ActivityGoodsInfoEntity> activityGoodsInfoUpdate = activityGoodsInfoDao.lambdaUpdate()
                .eq(ActivityGoodsInfoEntity::getGoodsInfoCode, resources.getGoodsInfoCode())
                .set(ActivityGoodsInfoEntity::getUpdateTime, new Date());
        if (StatusEnum.FREEZE.getValue().equals(resources.getStatus())) {
            areaGoodsInfoUpdate.set(AreaGoodsInfoEntity::getStatus, resources.getStatus());
            activityGoodsInfoUpdate.set(ActivityGoodsInfoEntity::getStatus, resources.getStatus());
        }
        if (resources.getStock() == 0) {
            areaGoodsInfoUpdate.set(AreaGoodsInfoEntity::getStock, 0);
            activityGoodsInfoUpdate.set(ActivityGoodsInfoEntity::getStock, 0);
        }
        areaGoodsInfoUpdate.update();
        activityGoodsInfoUpdate.update();

        goodsInfo.copy(resources);
        goodsInfoRepository.save(goodsInfo);
    }

    private boolean removeOldImgFromHtmlStr(String newHtml,String oldHtml){
        //对比 旧的 goodsInfo1 这个里面的goodsDetail属性，和新的resources里面的goodsDetail属性
        //如果旧的里面的img在新的里面没有了，则调用删除oss里面的对应的商品图片
        boolean rebl = false;
        String goodsDetailNew = newHtml;
        String goodsDetailOld = oldHtml;
        if(goodsDetailOld==null || goodsDetailOld.trim().equals("")){
            //旧的没有，说明都是新上传的，不进行处理。
        }else{
            //旧的有，则读取旧的里面的img列表
            org.jsoup.nodes.Document documentold = Jsoup.parse(goodsDetailOld);
            org.jsoup.select.Elements  oldimgs = documentold.getElementsByTag("img");
            if(oldimgs!=null && oldimgs.size()>0){
                org.jsoup.nodes.Document documentnew = null;
                if(goodsDetailNew!=null){
                    documentnew = Jsoup.parse(goodsDetailNew);
                }
                org.jsoup.select.Elements  newimgs = null;
                if(documentnew!=null){
                    newimgs = documentnew.getElementsByTag("img");
                }
                List<String> diffImgs = new ArrayList<>();
                for(org.jsoup.nodes.Element eleO : oldimgs){
                    String oldImgSrc = eleO.getElementsByAttribute("src")==null ?"":eleO.getElementsByAttribute("src").first().attr("src");
                    if(newimgs!=null){
                        boolean found = false;
                        for(org.jsoup.nodes.Element eleN : newimgs){
                            String newImgSrc = eleN.getElementsByAttribute("src")==null ?"":eleN.getElementsByAttribute("src").first().attr("src");
                            //如果新的里面找到了，则不删除，没找到，则删除。
                            if(oldImgSrc.equals(newImgSrc)){
                                found = true;
                                break;
                            }
                        }
                        if(!found){
                            diffImgs.add(oldImgSrc);
                        }
                    }else{
                        diffImgs.add(oldImgSrc);
                    }
                }
                //再调用删除本地图片程序，循环删除diffImgs里面的图片：
                for(String img : diffImgs){
                    rebl = imageUploadController.deleteLocalImage(img);
                }
            }
        }
        return rebl;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer goodsInfoId : ids) {
            GoodsInfoEntity goodsInfoEntity = goodsInfoDao.lambdaQuery()
                    .eq(GoodsInfoEntity::getGoodsInfoId, goodsInfoId)
                    .one();
            goodsInfoEntity.setIsDelete(1).setUpdateTime(new Date());
            goodsInfoDao.updateById(goodsInfoEntity);

            //区域商品 和 活动商品 也需要同步删除
            areaGoodsInfoDao.lambdaUpdate()
                    .eq(AreaGoodsInfoEntity::getGoodsInfoCode, goodsInfoEntity.getGoodsInfoCode())
                    .set(AreaGoodsInfoEntity::getIsDelete, 1)
                    .update();
            activityGoodsInfoDao.lambdaUpdate()
                    .eq(ActivityGoodsInfoEntity::getGoodsInfoCode, goodsInfoEntity.getGoodsInfoCode())
                    .set(ActivityGoodsInfoEntity::getIsDelete, 1)
                    .update();
        }
    }

    @Override
    public void download(List<GoodsInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (GoodsInfoDto goodsInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("商品编码", goodsInfo.getGoodsInfoCode());
            map.put("分类序号", goodsInfo.getCategoryId());
            map.put("首页分类序号", goodsInfo.getIndexCategoryId());
            map.put("商品名称", goodsInfo.getGoodsName());
            map.put("商品描述，可填写商品卖点", goodsInfo.getGoodsDescription());
            map.put("商品图片主图", goodsInfo.getGoodsImg());
            map.put("商品详情图片、视频，json", goodsInfo.getGoodsDetailImgs());
            map.put("商品详情", goodsInfo.getGoodsDetail());
            map.put("成本单价", goodsInfo.getCostPrice());
            map.put("销售单价", goodsInfo.getSalePrice());
            map.put("单价单位", goodsInfo.getPriceUnit());
            map.put("售价单位", goodsInfo.getSellUnit());
            map.put("预估重量/数量", goodsInfo.getForecastWeight());
            map.put("售价标签", goodsInfo.getPriceLabel());
            map.put("属性，json格式", goodsInfo.getAttribute());
            map.put("权重 数字越小越靠前", goodsInfo.getWeight());
            map.put("商品状态", goodsInfo.getStatus());
            map.put("商品角标 最多4个字", goodsInfo.getCornerMark());
            map.put("商品标签", goodsInfo.getTag());
            map.put("是否推荐到购物车", goodsInfo.getIsRecommendShoppingCart());
            map.put("商品库存", goodsInfo.getStock());
            map.put("商品规格", goodsInfo.getSpecification());
            map.put("销量，可进行更改", goodsInfo.getSales());
            map.put("实际销量", goodsInfo.getActualSales());
            map.put("是否已删除", goodsInfo.getIsDelete());
            map.put("创建时间", goodsInfo.getCreateTime());
            map.put("更新时间", goodsInfo.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}