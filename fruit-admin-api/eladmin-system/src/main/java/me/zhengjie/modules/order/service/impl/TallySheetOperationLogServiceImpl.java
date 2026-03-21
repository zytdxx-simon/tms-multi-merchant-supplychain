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
package me.zhengjie.modules.order.service.impl;

import lombok.RequiredArgsConstructor;
import me.zhengjie.modules.order.domain.TallySheetOperationLog;
import me.zhengjie.modules.order.repository.TallySheetOperationLogRepository;
import me.zhengjie.modules.order.service.TallySheetOperationLogService;
import me.zhengjie.modules.order.service.dto.TallySheetOperationLogDto;
import me.zhengjie.modules.order.service.dto.TallySheetOperationLogQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.TallySheetOperationLogMapper;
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
* @author Surjur
* @date 2022-03-08
**/
@Service
@RequiredArgsConstructor
public class TallySheetOperationLogServiceImpl implements TallySheetOperationLogService {

    private final TallySheetOperationLogRepository tallySheetOperationLogRepository;
    private final TallySheetOperationLogMapper tallySheetOperationLogMapper;

    @Override
    public Map<String,Object> queryAll(TallySheetOperationLogQueryCriteria criteria, Pageable pageable){
        Page<TallySheetOperationLog> page = tallySheetOperationLogRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder),pageable);
        return PageUtil.toPage(page.map(tallySheetOperationLogMapper::toDto));
    }

    @Override
    public List<TallySheetOperationLogDto> queryAll(TallySheetOperationLogQueryCriteria criteria){
        return tallySheetOperationLogMapper.toDto(tallySheetOperationLogRepository.findAll((root, criteriaQuery, criteriaBuilder) -> QueryHelp.getPredicate(root,criteria,criteriaBuilder)));
    }

    @Override
    @Transactional
    public TallySheetOperationLogDto findById(Integer tallySheetOperationLogId) {
        TallySheetOperationLog tallySheetOperationLog = tallySheetOperationLogRepository.findById(tallySheetOperationLogId).orElseGet(TallySheetOperationLog::new);
        ValidationUtil.isNull(tallySheetOperationLog.getTallySheetOperationLogId(),"TallySheetOperationLog","tallySheetOperationLogId",tallySheetOperationLogId);
        return tallySheetOperationLogMapper.toDto(tallySheetOperationLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TallySheetOperationLogDto create(TallySheetOperationLog resources) {
        return tallySheetOperationLogMapper.toDto(tallySheetOperationLogRepository.save(resources));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TallySheetOperationLog resources) {
        TallySheetOperationLog tallySheetOperationLog = tallySheetOperationLogRepository.findById(resources.getTallySheetOperationLogId()).orElseGet(TallySheetOperationLog::new);
        ValidationUtil.isNull( tallySheetOperationLog.getTallySheetOperationLogId(),"TallySheetOperationLog","id",resources.getTallySheetOperationLogId());
        tallySheetOperationLog.copy(resources);
        tallySheetOperationLogRepository.save(tallySheetOperationLog);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer tallySheetOperationLogId : ids) {
            tallySheetOperationLogRepository.deleteById(tallySheetOperationLogId);
        }
    }

    @Override
    public void download(List<TallySheetOperationLogDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TallySheetOperationLogDto tallySheetOperationLog : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("商品类型", tallySheetOperationLog.getGoodsInfoType());
            map.put("区域(活动)商品编号", tallySheetOperationLog.getGoodsInfoCode());
            map.put("操作人名字", tallySheetOperationLog.getOperationPersonName());
            map.put("操作人联系号码", tallySheetOperationLog.getOperationPersonPhone());
            map.put("动作", tallySheetOperationLog.getAction());
            map.put("操作内容", tallySheetOperationLog.getOperationContent());
            map.put("操作时间", tallySheetOperationLog.getCreateTime());
            map.put("更新时间", tallySheetOperationLog.getUpdateTime());
            map.put("理货单编号", tallySheetOperationLog.getTallySheetCode());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}