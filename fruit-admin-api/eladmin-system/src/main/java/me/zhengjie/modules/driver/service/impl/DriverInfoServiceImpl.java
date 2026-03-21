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
package me.zhengjie.modules.driver.service.impl;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.db.dao.DriverInfoDao;
import me.zhengjie.db.dao.UserInfoDao;
import me.zhengjie.db.entity.DriverInfoEntity;
import me.zhengjie.db.entity.UserInfoEntity;
import me.zhengjie.enums.UserInfoTypeEnum;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.modules.driver.domain.DriverInfo;
import me.zhengjie.modules.driver.repository.DriverInfoRepository;
import me.zhengjie.modules.driver.service.DriverInfoService;
import me.zhengjie.modules.driver.service.dto.DriverInfoDto;
import me.zhengjie.modules.driver.service.dto.DriverInfoQueryCriteria;
import me.zhengjie.modules.driver.service.mapstruct.DriverInfoMapper;
import me.zhengjie.utils.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2022-03-01
**/
@Service
@RequiredArgsConstructor
public class DriverInfoServiceImpl implements DriverInfoService {

    private final DriverInfoRepository driverInfoRepository;
    private final DriverInfoMapper driverInfoMapper;

    @Resource
    private UserInfoDao userInfoDao;

    @Resource
    private DriverInfoDao driverInfoDao;

    @Override
    public Map<String,Object> queryAll(DriverInfoQueryCriteria criteria, Pageable pageable){
        Page<DriverInfo> page = driverInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(driverInfoMapper::toDto));
    }

    @Override
    public List<DriverInfoDto> queryAll(DriverInfoQueryCriteria criteria){
        return driverInfoMapper.toDto(driverInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public DriverInfoDto findById(Integer driverInfoId) {
        DriverInfo driverInfo = driverInfoRepository.findById(driverInfoId).orElseGet(DriverInfo::new);
        ValidationUtil.isNull(driverInfo.getDriverInfoId(),"DriverInfo","driverInfoId",driverInfoId);
        return driverInfoMapper.toDto(driverInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DriverInfoDto create(DriverInfo resources) {
        List<DriverInfoEntity> list = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverPhone, resources.getDriverPhone())
                .list();
        if (list.size() > 0) {
            throw new BadRequestException("该手机号已存在");
        }

        String code = StringUtils.generateDataUniqueCode();
        resources.setDriverInfoCode(code);
        resources.setUserInfoCode(code);//用同一个code关联
        resources.setLoginAccount(resources.getDriverPhone());
        resources.setCreateTime(new Date());

        //基表用户创建
        UserInfoEntity userInfoEntity = new UserInfoEntity();
        userInfoEntity.setUserInfoCode(code) //用同一个code关联
                .setUsername(resources.getDriverPhone())
                .setNickname("集采采司机" + StringUtils.generateUniqueCode(6))
                .setRealname(resources.getDriverName())
                .setPhone(resources.getDriverPhone())
                .setStatus(1)
                .setType(UserInfoTypeEnum.DRIVER.getValue())
                .setCreateTime(new Date());
        userInfoDao.save(userInfoEntity);

        return driverInfoMapper.toDto(driverInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DriverInfo resources) {
        DriverInfo driverInfo = driverInfoRepository.findById(resources.getDriverInfoId()).orElseGet(DriverInfo::new);

        //查看该手机号是否已被占用
        List<DriverInfoEntity> list = driverInfoDao.lambdaQuery()
                .eq(DriverInfoEntity::getDriverPhone, resources.getDriverPhone())
                .ne(DriverInfoEntity::getDriverInfoId, driverInfo.getDriverInfoId()).list();
        if (list.size() > 0) {
            throw new BadRequestException("该手机号已被占用");
        }

        driverInfo.copy(resources);
        if (StrUtil.isNotEmpty(driverInfo.getDriverPhone())) {
            driverInfo.setLoginAccount(driverInfo.getDriverPhone());
        }


        //查询出基表用户，替换信息
        UserInfoEntity userInfoEntity = userInfoDao.lambdaQuery()
                .eq(UserInfoEntity::getUserInfoCode, driverInfo.getUserInfoCode())
                .one();
        userInfoEntity.setUsername(driverInfo.getDriverPhone())
                .setPhone(driverInfo.getDriverPhone())
                .setRealname(driverInfo.getDriverName())
                .setUpdateTime(new Date());
        userInfoDao.updateById(userInfoEntity);

        driverInfoRepository.save(driverInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer driverInfoId : ids) {
            driverInfoRepository.deleteById(driverInfoId);
        }
    }

    @Override
    public void download(List<DriverInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (DriverInfoDto driverInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("司机编号", driverInfo.getDriverInfoCode());
            map.put("司机姓名", driverInfo.getDriverName());
            map.put("联系方式", driverInfo.getDriverPhone());
            map.put("备注", driverInfo.getRemark());
            map.put("创建时间", driverInfo.getCreateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}