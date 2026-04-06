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
package me.zhengjie.modules.marketing.service.impl;

import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.marketing.domain.Banner;
import me.zhengjie.modules.marketing.repository.BannerRepository;
import me.zhengjie.modules.marketing.service.BannerService;
import me.zhengjie.modules.marketing.service.dto.BannerDto;
import me.zhengjie.modules.marketing.service.dto.BannerQueryCriteria;
import me.zhengjie.modules.marketing.service.mapstruct.BannerMapper;
import me.zhengjie.modules.system.rest.ImageUploadController;
import me.zhengjie.service.OssService;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2022-03-23
**/
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerRepository bannerRepository;
    private final BannerMapper bannerMapper;

    @Resource
    private OssService ossService;

    @Resource
    private ImageUploadController imageUploadController;

    @Override
    public Map<String,Object> queryAll(BannerQueryCriteria criteria, Pageable pageable){
        Page<Banner> page = bannerRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(bannerMapper::toDto));
    }

    @Override
    public List<BannerDto> queryAll(BannerQueryCriteria criteria){
        return bannerMapper.toDto(bannerRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public BannerDto findById(Integer bannerId) {
        Banner banner = bannerRepository.findById(bannerId).orElseGet(Banner::new);
        ValidationUtil.isNull(banner.getBannerId(),"Banner","bannerId",bannerId);
        return bannerMapper.toDto(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BannerDto create(Banner resources) {
        if (resources.getStatus() == null) {
            resources.setStatus(1);
        }
        resources.setCreateTime(new Date());

        return bannerMapper.toDto(bannerRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Banner resources) {
        Banner banner = bannerRepository.findById(resources.getBannerId()).orElseGet(Banner::new);
        ValidationUtil.isNull( banner.getBannerId(),"Banner","id",resources.getBannerId());
        
        // 如果图片发生变化，删除旧图片
        String oldImg = banner.getImg();
        String newImg = resources.getImg();
        if (!StringUtils.isEmpty(oldImg) && !oldImg.equals(newImg)) {
            imageUploadController.deleteLocalImage(oldImg);
        }
        
        resources.setUpdateTime(new Date());
        banner.copy(resources);
        bannerRepository.save(banner);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer bannerId : ids) {
            // 删除banner的时候，也要删除banner对应的本地图片
            String img = bannerRepository.getOne(bannerId).getImg();
            imageUploadController.deleteLocalImage(img);

            bannerRepository.deleteById(bannerId);
        }
    }

    @Override
    public void download(List<BannerDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (BannerDto banner : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("名字", banner.getTitle());
            map.put("跳转类型 ", banner.getType());
            map.put("链接", banner.getUrl());
            map.put("区域/活动商品编码", banner.getGoodsInfoCode());
            map.put("图片", banner.getImg());
            map.put("投放城市", banner.getCityCode());
            map.put("状态", banner.getStatus());
            map.put("创建时间", banner.getCreateTime());
            map.put("更新时间", banner.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}