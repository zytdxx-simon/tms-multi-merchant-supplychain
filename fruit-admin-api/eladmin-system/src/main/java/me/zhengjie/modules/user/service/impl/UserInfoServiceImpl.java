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
package me.zhengjie.modules.user.service.impl;

import cn.hutool.core.date.DateUtil;
import lombok.RequiredArgsConstructor;
import me.zhengjie.enums.StatusEnum;
import me.zhengjie.enums.UserInfoTypeEnum;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.user.domain.UserInfo;
import me.zhengjie.modules.user.repository.UserInfoRepository;
import me.zhengjie.modules.user.service.UserInfoService;
import me.zhengjie.modules.user.service.dto.UserInfoDto;
import me.zhengjie.modules.user.service.dto.UserInfoQueryCriteria;
import me.zhengjie.modules.user.service.mapstruct.UserInfoMapper;
import me.zhengjie.utils.FileUtil;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.ValidationUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-08
**/
@Service
@RequiredArgsConstructor
public class UserInfoServiceImpl implements UserInfoService {

    private final UserInfoRepository userInfoRepository;
    private final UserInfoMapper userInfoMapper;

    @Override
    public Map<String,Object> queryAll(UserInfoQueryCriteria criteria, Pageable pageable){
        Page<UserInfo> page = userInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(userInfoMapper::toDto));
    }

    @Override
    public List<UserInfoDto> queryAll(UserInfoQueryCriteria criteria){
        return userInfoMapper.toDto(userInfoRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public UserInfoDto findById(Integer userInfoId) {
        UserInfo userInfo = userInfoRepository.findById(userInfoId).orElseGet(UserInfo::new);
        ValidationUtil.isNull(userInfo.getUserInfoId(),"UserInfo","userInfoId",userInfoId);
        return userInfoMapper.toDto(userInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoDto create(UserInfo resources) {
        if(userInfoRepository.findByUserInfoCode(resources.getUserInfoCode()) != null){
            throw new EntityExistException(UserInfo.class,"user_info_code",resources.getUserInfoCode());
        }
        return userInfoMapper.toDto(userInfoRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserInfo resources) {
        UserInfo userInfo = userInfoRepository.findById(resources.getUserInfoId()).orElseGet(UserInfo::new);
        ValidationUtil.isNull( userInfo.getUserInfoId(),"UserInfo","id",resources.getUserInfoId());
        UserInfo userInfo1 = null;
        userInfo1 = userInfoRepository.findByUserInfoCode(resources.getUserInfoCode());
        if(userInfo1 != null && !userInfo1.getUserInfoId().equals(userInfo.getUserInfoId())){
            throw new EntityExistException(UserInfo.class,"user_info_code",resources.getUserInfoCode());
        }

        userInfo.copy(resources);
        //如果是冻结状态，需要将salt置为空，这样用户就登录不了了
        if (StatusEnum.FREEZE.getValue().equals(resources.getStatus())) {
            userInfo.setLoginSalt("");
        }
        userInfoRepository.save(userInfo);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer userInfoId : ids) {
            userInfoRepository.deleteById(userInfoId);
        }
    }

    @Override
    public void download(List<UserInfoDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (UserInfoDto userInfo : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("用户编码", userInfo.getUserInfoCode());
            map.put("登录账号", userInfo.getPhone());
            map.put("账号状态", userInfo.getStatus() == 1 ? "启动" : "停用");
            UserInfoTypeEnum userInfoTypeEnum = UserInfoTypeEnum.getByValue(userInfo.getType());
            String userInfoTypeStr = "";
            switch (userInfoTypeEnum) {
                case MERCHANT:
                    userInfoTypeStr = "商户";
                    break;
                case MEMBER:
                    userInfoTypeStr ="用户";
                    break;
                case DRIVER:
                    userInfoTypeStr = "司机";
                    break;
                case BUSINESS:
                    userInfoTypeStr = "业务员";
                    break;
                default:
                    break;
            }
            map.put("账号类型", userInfoTypeStr);
            map.put("注册时间", userInfo.getCreateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response, "注册用户 " + DateUtil.now());
    }
}