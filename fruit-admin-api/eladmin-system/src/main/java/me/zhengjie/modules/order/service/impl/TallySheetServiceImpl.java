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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuaimai.core.bean.ResponseEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.db.dao.*;
import me.zhengjie.db.dto.GoodsSearchDto;
import me.zhengjie.db.dto.TallySheetGoodsDto;
import me.zhengjie.db.dto.TallySheetQueryDto;
import me.zhengjie.db.dto.TallySheetWithGoodsInfoDto;
import me.zhengjie.db.entity.*;
import me.zhengjie.db.mapper.ActivityGoodsInfoMapper;
import me.zhengjie.db.mapper.AreaGoodsInfoMapper;
import me.zhengjie.enums.CityCodeEnum;
import me.zhengjie.enums.DeliveryStatusEnum;
import me.zhengjie.enums.OrderInfoStatusEnum;
import me.zhengjie.enums.TallySheetStatusEnum;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.order.domain.TallySheet;
import me.zhengjie.modules.order.repository.TallySheetRepository;
import me.zhengjie.modules.order.request.*;
import me.zhengjie.modules.order.service.TallySheetService;
import me.zhengjie.modules.order.service.dto.TallySheetDto;
import me.zhengjie.modules.order.service.dto.TallySheetQueryCriteria;
import me.zhengjie.modules.order.service.mapstruct.TallySheetMapper;
import me.zhengjie.platform.PayFactory;
import me.zhengjie.platform.constant.PayConstant;
import me.zhengjie.platform.kuaimai.client.KuaimaiCustomClient;
import me.zhengjie.platform.kuaimai.request.TsplTemplatePrintRequest;
import me.zhengjie.platform.request.RefundRequest;
import me.zhengjie.platform.response.PayResponse;
import me.zhengjie.utils.*;
import me.zhengjie.utils.enums.PayTypeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
* @website https://el-admin.vip
* @description 服务实现
* @author surjur
* @date 2021-12-10
**/
@Service
@RequiredArgsConstructor
@Slf4j
public class TallySheetServiceImpl implements TallySheetService {

    public static final String SYS_TEM_DIR = System.getProperty("java.io.tmpdir") + File.separator;

    private final TallySheetRepository tallySheetRepository;
    private final TallySheetMapper tallySheetMapper;

    @Value("${spring.profiles.active}")
    private String env;

    @Value("${spring.profiles.serviceFeeRate}")
    private String serviceFeeRate;

    @Resource
    private TallySheetDao tallySheetDao;

    @Resource
    private TallySheetGoodsDao tallySheetGoodsDao;

    @Resource
    private AreaGoodsInfoDao areaGoodsInfoDao;

    @Resource
    private ActivityGoodsInfoDao activityGoodsInfoDao;

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private GoodsInfoDao goodsInfoDao;

    @Resource
    private TallySheetOperationLogDao tallySheetOperationLogDao;

    @Resource
    private me.zhengjie.db.mapper.TallySheetMapper tallySheetMapperCommon;

    @Resource
    private me.zhengjie.db.mapper.TallySheetGoodsMapper tallySheetGoodsMapperCommon;

    @Resource
    private AreaGoodsInfoMapper areaGoodsInfoMapperCommon;

    @Resource
    private ActivityGoodsInfoMapper activityGoodsInfoMapperCommon;

    @Resource
    private FreightUtil freightUtil;

    @Resource
    private PayFactory payFactory;

    @Resource
    private KuaimaiCustomClient kuaimaiCustomClient;

    @Resource
    private LogUtil logUtil;

    @Resource
    private StoreInfoDao storeInfoDao;

    @Override
    public Map<String,Object> queryAll(TallySheetQueryCriteria criteria, Pageable pageable){
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) &&  criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }

        Page<TallySheetEntity> list = tallySheetMapperCommon.list(
                new Page<>(Convert.toLong(pageable.getPageNumber() + 1), Convert.toLong(pageable.getPageSize())),
                BeanUtil.toBean(criteria, TallySheetQueryDto.class)
        );
        List<TallySheetDto> tallySheetDtos = new ArrayList<>();
        list.getRecords().forEach(tallySheetEntity -> {
            TallySheetDto tallySheetDto = BeanUtil.toBean(tallySheetEntity, TallySheetDto.class);
            //查询理货单商品
            Integer integer = tallySheetGoodsMapperCommon.countTallySheetGoodsAllCount(tallySheetEntity.getTallySheetCode());
            tallySheetDto.setGoodsAllCount(integer);
            tallySheetDtos.add(tallySheetDto);
        });

        return PageUtil.toPage(tallySheetDtos, tallySheetMapperCommon.count(BeanUtil.toBean(criteria, TallySheetQueryDto.class)));
    }

    @Override
    public List<TallySheetEntity> queryAll(TallySheetQueryCriteria criteria) {
        if (ObjectUtil.isNotNull(criteria.getCreateTime()) && criteria.getCreateTime().size() > 0) {
            criteria.setCreateTimeStart(criteria.getCreateTime().get(0)).setCreateTimeEnd(criteria.getCreateTime().get(1));
        }
        Page<TallySheetEntity> list = tallySheetMapperCommon.list(
                new Page<>(Convert.toLong(1L), Convert.toLong(1000000L)),
                BeanUtil.toBean(criteria, TallySheetQueryDto.class)
        );

        return list.getRecords();
    }

    @Override
    @Transactional
    public TallySheetWithGoodsInfoDto findById(Integer tallySheetId) {
        //查询订单信息
        TallySheetWithGoodsInfoDto detail = tallySheetMapperCommon.detail(tallySheetId);
        //查询商品详情
        List<TallySheetGoodsDto> tallySheetGoodsDtoList = new ArrayList<>();
        List<TallySheetGoodsEntity> tallySheetGoodsEntityList = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, detail.getTallySheetCode())
                .list();
        tallySheetGoodsEntityList.forEach(tallySheetGoodsEntity -> {
            tallySheetGoodsDtoList.add(BeanUtil.toBean(tallySheetGoodsEntity, TallySheetGoodsDto.class));
        });
        detail.setTallySheetGoodsList(tallySheetGoodsDtoList);

        return detail;
    }

    @Override
    public TallySheetWithGoodsInfoDto findByCode(String tallySheetCode) {
        //查询订单信息
        TallySheetWithGoodsInfoDto detail = tallySheetMapperCommon.detailByCode(tallySheetCode);
        //查询商品详情
        List<TallySheetGoodsDto> tallySheetGoodsDtoList = new ArrayList<>();
        List<TallySheetGoodsEntity> tallySheetGoodsEntityList = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, detail.getTallySheetCode())
                .list();
        tallySheetGoodsEntityList.forEach(tallySheetGoodsEntity -> {
            tallySheetGoodsDtoList.add(BeanUtil.toBean(tallySheetGoodsEntity, TallySheetGoodsDto.class));
        });
        detail.setTallySheetGoodsList(tallySheetGoodsDtoList);

        return detail;
    }

    @Override
    public void singleDownload(HttpServletResponse response, Integer tallySheetId) {
        TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetId, tallySheetId)
                .one();
        Map<String, Object> content = tallySheetExportContent(tallySheet);
        try {
            FileUtil.downloadExcel((Map<Object, Integer>) content.get("headContent")
                    , (List<Map<String, Object>>) content.get("list")
                    , response
                    , tallySheet.getStoreName() + "理货单 " + DateUtil.now());
        } catch (IOException e) {
            throw new BadRequestException("理货单导出失败 " + e.getMessage());
        }
    }

    @Override
    public void tallySheetPackageDownload(HttpServletRequest request, HttpServletResponse response, String exportTime) {
        List<TallySheetEntity> list = tallySheetDao.lambdaQuery().likeRight(TallySheetEntity::getCreateTime, exportTime).list();
        if (list.size() == 0) {
            throw new BadRequestException("当天无理货单");
        }
        list.forEach(tallySheetEntity -> {
            Map<String, Object> content = tallySheetExportContent(tallySheetEntity);
            try {
                //查询门店属于哪个区，然后作为文件夹名
                StoreInfoEntity storeInfoEntity = storeInfoDao.lambdaQuery()
                        .eq(StoreInfoEntity::getStoreInfoCode, tallySheetEntity.getStoreInfoCode())
                        .one();
                FileUtil.saveExcel((Map<Object, Integer>) content.get("headContent")
                        , (List<Map<String, Object>>) content.get("list")
                        , exportTime
                        , storeInfoEntity.getRegion() + "/" + tallySheetEntity.getStoreName() + "(" + tallySheetEntity.getStoreInfoCode() + ")" + exportTime + "理货单");
            } catch (IOException e) {
                throw new BadRequestException("理货单导出失败 " + e.getMessage());
            }
        });

        ZipUtil.zip(SYS_TEM_DIR + exportTime);

        //删除当前日期下的excel文件
        FileUtil.del(SYS_TEM_DIR + exportTime);

        FileUtil.downloadFile(request, response, new File(SYS_TEM_DIR + exportTime + ".zip"), true);
    }

    @Override
    public void purchaseOrderDownload(HttpServletResponse response, String exportTime) {
        Integer count = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_CHECK.getValue())
                .likeRight(TallySheetEntity::getCreateTime, exportTime)
                .count();
        if (count > 0) {
            throw new BadRequestException("当前选择的日期仍有未校核的理货单的，请校验后再导出采购单");
        }

       /* String startTime="";
        String endTime=exportTime+" 14:00:01";
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
           Date d = sdfDate.parse(exportTime);
           Date yestd = DateUtil.offsetDay(d, -1);
           startTime = sdfDate.format(yestd) +" 14:00:00";
        } catch (ParseException e) {
            e.printStackTrace();
        }
       */
       //因为理货单是14:00-15:00生成,所以应该取 那天的14:00-15:00生成的理货单
        String startTime=exportTime+" 14:00:00";
        String endTime=exportTime+" 15:00:01";

        List<TallySheetGoodsEntity> tallySheetGoodsEntityList = tallySheetGoodsMapperCommon.purchaseOrder(startTime,endTime);

        if (tallySheetGoodsEntityList.size() == 0) {
            throw new BadRequestException("该日期没有理货单，所以没有需要采购的商品");
        }

        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        headContent.put("采购单日期区间："+startTime+"至"+endTime, 3);
        headContent.put("采购单编号：" + StringUtils.generateDataUniqueCode(), 3);
        List<Map<String, Object>> list = new ArrayList<>(1);

        tallySheetGoodsEntityList.forEach(tallySheetGoodsEntity -> {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("供应商名称", tallySheetGoodsEntity.getSupplierName());
            map.put("商品名称", tallySheetGoodsEntity.getGoodsName());
            //map.put("商品供应商code", tallySheetGoodsEntity.getGoodsSupplierCode());
            //map.put("商品服务费", tallySheetGoodsEntity.getGoodsServiceFee());
            map.put("规格", tallySheetGoodsEntity.getSpecification());
            map.put("数量", tallySheetGoodsEntity.getGoodsNum());
            map.put("备注", "");
            //map.put("销售单价", tallySheetGoodsEntity.getSalePrice() + " 元/" + tallySheetGoodsEntity.getPriceUnit());
            //map.put("总重量", tallySheetGoodsEntity.getForecastWeight());
            list.add(map);
        });

        //再次循环将list封装为bigSheetMap，以不同的供应商来分
        Map<String,List<Map<String, Object>>> bigSheetMap = new LinkedHashMap<>();
        String tmpSupplierName = "" ;
        //1.先通过循环一遍，找到sheetName，和第几个索引是不同的供应商。
        List<Integer> idxList = new ArrayList<>();
        for(int i=0 ; i<list.size(); i++){
            Map<String, Object> map = list.get(i);
            //String thisName = (String)map.get("供应商名称");
            String thisName = (String)map.get("供应商名称")==null?"默认":(String)map.get("供应商名称") ;
            if(!tmpSupplierName.equalsIgnoreCase(thisName)){
                idxList.add(i);
                tmpSupplierName = new String(thisName);
            }
        }
        //2.再通过循环一遍idxList，并对照原始list的索引位置，新增对应的list封装为bigSheetMap。
        int cnt = 0;
        for (int k=0; k < idxList.size();k++) {
            Integer theV = idxList.get(k);
            List<Map<String, Object>> theNewList = new ArrayList<>();
            Map<String, Object> m = list.get(theV.intValue());
            String supplierName =  (String)m.get("供应商名称");
            theNewList.add(m);
            cnt ++ ;
            //循环到下一个的索引，默认下一个索引是总list的size-1; 读取下一个索引如果有则赋值，没有择是size-1
            if(k+1< idxList.size()){
                 Integer theNextV = idxList.get(k+1);
                 if(cnt >= theNextV.intValue()){
                     //说明就一行，则不循环。上面都添加了
                 }else{
                     for(int j=cnt;j< theNextV ;j++){
                         Map<String, Object> m1 = list.get(cnt);
                         theNewList.add(m1);
                         cnt ++ ;
                     }
                 }
            }else{
                //说明到最后一个了
                Integer theNextV = list.size()-1;
                if(cnt > theNextV.intValue()){
                    //说明就一行，则不循环。
                }else{
                    for(int j=cnt;j<= theNextV ;j++){
                        Map<String, Object> m1 = list.get(cnt);
                        theNewList.add(m1);
                        cnt ++ ;
                    }
                }
            }

            bigSheetMap.put(supplierName,theNewList);
        }

        try {
            FileUtil.downloadExcelMulSheet(headContent,null, bigSheetMap, response,  "采购单 " + exportTime);
        } catch (IOException e) {
            throw new BadRequestException("采购单导出失败 " + e.getMessage());
        }
    }

    @Override
    public void jiSuanPurchaseOrder(HttpServletResponse response, String exportTime) {
        Integer count = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_CHECK.getValue())
                .likeRight(TallySheetEntity::getCreateTime, exportTime)
                .count();
        if (count > 0) {
            throw new BadRequestException("当前选择的日期仍有未校核的理货单的，请校验后再导出结算单");
        }

       /* String startTime="";
        String endTime=exportTime+" 14:00:01";
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date d = sdfDate.parse(exportTime);
            Date yestd = DateUtil.offsetDay(d, -1);
            startTime = sdfDate.format(yestd) +" 14:00:00";
        } catch (ParseException e) {
            e.printStackTrace();
        }
        */
        //因为理货单是14:00-15:00生成,所以应该取 那天的14:00-15:00生成的理货单
        String startTime=exportTime+" 14:00:00";
        String endTime=exportTime+" 15:00:01";

        List<TallySheetGoodsEntity> tallySheetGoodsEntityList = tallySheetGoodsMapperCommon.purchaseOrder(startTime,endTime);

        if (tallySheetGoodsEntityList.size() == 0) {
            throw new BadRequestException("该日期没有理货单，所以没有需要采购的商品");
        }

        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        headContent.put("结算单日期区间："+startTime+"至"+endTime, 8);
        headContent.put("结算单编号：" + StringUtils.generateDataUniqueCode(), 8);
        List<Map<String, Object>> list = new ArrayList<>(1);


        for(TallySheetGoodsEntity tallySheetGoodsEntity: tallySheetGoodsEntityList) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("供应商名称", tallySheetGoodsEntity.getSupplierName());
            map.put("商品名称", tallySheetGoodsEntity.getGoodsName());
            map.put("规格", tallySheetGoodsEntity.getSpecification());
            map.put("数量", tallySheetGoodsEntity.getGoodsNum());
            map.put("销售单价", tallySheetGoodsEntity.getSalePrice() + " 元/" + tallySheetGoodsEntity.getPriceUnit());
            //计算销售总价：
            BigDecimal zongjia = tallySheetGoodsEntity.getSalePrice().multiply(new BigDecimal( tallySheetGoodsEntity.getGoodsNum()));
            map.put("销售总价", zongjia);
            map.put("服务费", (tallySheetGoodsEntity.getGoodsServiceFee()==null?new BigDecimal(0):tallySheetGoodsEntity.getGoodsServiceFee()));
            //计算结算总价：
            BigDecimal jiSuanZongjia = (tallySheetGoodsEntity.getSalePrice().subtract(tallySheetGoodsEntity.getGoodsServiceFee()==null?new BigDecimal(0):tallySheetGoodsEntity.getGoodsServiceFee())).multiply(new BigDecimal( tallySheetGoodsEntity.getGoodsNum()));
            map.put("结算总价", jiSuanZongjia);
            map.put("备注", "");

            list.add(map);
        }


        //再次循环将list封装为bigSheetMap，以不同的供应商来分
        Map<String,List<Map<String, Object>>> bigSheetMap = new LinkedHashMap<>();
        String tmpSupplierName = "" ;
        //1.先通过循环一遍，找到sheetName，和第几个索引是不同的供应商。
        List<Integer> idxList = new ArrayList<>();
        for(int i=0 ; i<list.size(); i++){
            Map<String, Object> map = list.get(i);
            String thisName = (String)map.get("供应商名称")==null?"默认":(String)map.get("供应商名称") ;
            if(!tmpSupplierName.equalsIgnoreCase(thisName)){
                idxList.add(i);
                tmpSupplierName = new String(thisName);
            }
        }
        //2.再通过循环一遍idxList，并对照原始list的索引位置，新增对应的list封装为bigSheetMap。
        int cnt = 0;
        for (int k=0; k < idxList.size();k++) {
            Integer theV = idxList.get(k);
            List<Map<String, Object>> theNewList = new ArrayList<>();
            Map<String, Object> m = list.get(theV.intValue());
            String supplierName =  (String)m.get("供应商名称");
            theNewList.add(m);
            cnt ++ ;
            //循环到下一个的索引，默认下一个索引是总list的size-1; 读取下一个索引如果有则赋值，没有择是size-1
            if(k+1< idxList.size()){
                Integer theNextV = idxList.get(k+1);
                if(cnt > theNextV.intValue()){
                    //说明就一行，则不循环。上面都添加了
                }else{
                    for(int j=cnt;j< theNextV ;j++){
                        Map<String, Object> m1 = list.get(cnt);
                        theNewList.add(m1);
                        cnt ++ ;
                    }
                }
            }else{
                //说明到最后一个了
                Integer theNextV = list.size()-1;
                if(cnt > theNextV.intValue()){
                    //说明就一行，则不循环。
                }else{
                    for(int j=cnt;j<= theNextV ;j++){
                        //这里必须<=
                        Map<String, Object> m1 = list.get(cnt);
                        theNewList.add(m1);
                        cnt ++ ;
                    }
                }
            }

            bigSheetMap.put(supplierName,theNewList);
        }

        //在采购单基础上增加： 销售单价，销售总价，服务费，结算总价
        //		销售总价 = 销售单价* 数量
        //		结算总价 = (销售单价-服务费)*数量
        //定义合计的几个数据：
        List<Map<Object, Integer>> footContentList = new ArrayList<>();
        for (String key : bigSheetMap.keySet()) {
            List<Map<String, Object>> listTmp = bigSheetMap.get(key);
            BigDecimal saleZong = new BigDecimal(0);
            BigDecimal serviceFeeZong = new BigDecimal(0);
            BigDecimal jiSuanZong = new BigDecimal(0);
            for(Map<String, Object> m : listTmp){
                BigDecimal zongjia = (BigDecimal)m.get("销售总价");
                BigDecimal serviceFee = (BigDecimal)m.get("服务费");
                Integer goodNum = (Integer)m.get("数量");
                BigDecimal jiSuanZongjia = (BigDecimal)m.get("结算总价");
                saleZong=saleZong.add(zongjia);
                serviceFeeZong=serviceFeeZong.add(serviceFee.multiply(new BigDecimal(goodNum)));
                jiSuanZong=jiSuanZong.add(jiSuanZongjia);
            }
            Map<Object, Integer> footContent = new LinkedHashMap<>(1);
            footContent.put("销售总价："+saleZong, 8);//1是指的merge几个单元格
            footContent.put("服务费："+serviceFeeZong, 8);
            footContent.put("结算总价："+jiSuanZong, 8);
            footContentList.add(footContent);
        }
        try {
            FileUtil.downloadExcelMulSheet(headContent,footContentList, bigSheetMap, response,  "采购单 " + exportTime);
        } catch (IOException e) {
            throw new BadRequestException("采购单导出失败 " + e.getMessage());
        }
    }

    @Override
    public void exportZhuangcheOrder(HttpServletResponse response, String exportTime, String deliverMemo) {
        Integer count = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_CHECK.getValue())
                .likeRight(TallySheetEntity::getCreateTime, exportTime)
                .count();
        if (count > 0) {
            throw new BadRequestException("当前选择的日期仍有未校核的理货单的，请校验后再导出结算单");
        }

        /*String startTime="";
        String endTime=exportTime+" 14:00:01";
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date d = sdfDate.parse(exportTime);
            Date yestd = DateUtil.offsetDay(d, -1);
            startTime = sdfDate.format(yestd) +" 14:00:00";
        } catch (ParseException e) {
            e.printStackTrace();
        }*/
        //因为理货单是14:00-15:00生成,所以应该取 那天的14:00-15:00生成的理货单
        String startTime=exportTime+" 14:00:00";
        String endTime=exportTime+" 15:00:01";
        String deliverMemoLike = "%"+deliverMemo+"%"; // like就要这样用，不能带单引号，而且写到外面

        List<HashMap<String,Object>> maps = tallySheetGoodsMapperCommon.purchaseOrderBydeliverMemo(startTime,endTime,deliverMemoLike);

        if (maps.size() == 0) {
            throw new BadRequestException("该日期或送货标志没有理货单，所以没有需要装车的商品");
        }

        //---开始封装数据 bigSheetMap
        Map<String,Map<String, Object>> bigSheetMap = new LinkedHashMap<>();

        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        headContent.put("装车单编号：" + StringUtils.generateDataUniqueCode(), 3);
        headContent.put("装车单日期："+exportTime, 3);
        headContent.put("送货标识："+deliverMemo, 3);
        //店铺列表：
        String dianListStr = "" ;
        List<Map<String, Object>> list = new ArrayList<>(1);

        for(HashMap<String,Object> entity: maps) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("商品名称", (String)entity.get("goods_name"));
            map.put("规格", (String)entity.get("specification"));
            map.put("数量", entity.get("goods_num"));
            map.put("备注", "");
            String shopName = (String)entity.get("storeName");
            String shopDliverMemo = (String)entity.get("deliverMemo");
            if(dianListStr.equalsIgnoreCase("")){
                dianListStr = dianListStr+shopName+"("+shopDliverMemo+")";
            }else{
                dianListStr = dianListStr+","+shopName+"("+shopDliverMemo+")";
            }
            list.add(map);
        }
       // headContent.put("店铺列表："+dianListStr, 3); //上面算的店铺列表不准，因为后面以商品名称group by了。暂时不显示。
       //封装第一个sheet封面页的map
        Map<String, Object> firstSheetMap =  new LinkedHashMap<>();
        firstSheetMap.put("headContent",headContent);
        firstSheetMap.put("list",list);
        //没有footContent
        bigSheetMap.put("装车汇总单",firstSheetMap);

        //循环取每个理货单，封装为sheetMap
        List<HashMap<String,Object>> mapIds = tallySheetGoodsMapperCommon.getTallySheetIds(startTime,endTime,deliverMemoLike);
        for(HashMap<String,Object> mapid : mapIds){
            Integer tallySheetId =(Integer) mapid.get("tally_sheet_id");
            String storeName =(String) mapid.get("storeName");
            TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                    .eq(TallySheetEntity::getTallySheetId, tallySheetId)
                    .one();
            Map<String, Object> content = tallySheetExportContent(tallySheet);
            bigSheetMap.put(storeName,content);
        }

        try {
            FileUtil.downloadExcelMulSheetPlus(bigSheetMap, response,  "装车单 " + exportTime);
        } catch (IOException e) {
            throw new BadRequestException("装车单导出失败 " + e.getMessage());
        }
    }

    @Override
    public void exportSupplierSheet(HttpServletResponse response, String[] exportTime, String supplierCodeInfo) {
        Integer count = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_CHECK.getValue())
                .likeRight(TallySheetEntity::getCreateTime, exportTime)
                .count();
        if (count > 0) {
            throw new BadRequestException("当前选择的日期仍有未校核的理货单的，请校验后再导出结算单");
        }

        String startTime="";
        String endTime="";
        String exportTime1=exportTime[0];
        String exportTime2=exportTime[1];
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date d1 = sdfTime.parse(exportTime1);
            Date d2 = sdfTime.parse(exportTime2);
            if(d1.before(d2)){
                startTime = exportTime1;
                endTime = exportTime2;
            }else{
                startTime = exportTime2;
                endTime = exportTime1;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        List<HashMap<String,Object>> maps = tallySheetGoodsMapperCommon.exportSupplierSheet(startTime,endTime,supplierCodeInfo);

        if (maps.size() == 0) {
            throw new BadRequestException("该日期没有理货单");
        }

        //---开始封装数据 bigSheetMap
        Map<String,Map<String, Object>> bigSheetMap = new LinkedHashMap<>();

        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        headContent.put("日期区间："+startTime+"至"+endTime, 9);
        //店铺列表：
        String supplierName = "" ;
        BigDecimal saleZong = new BigDecimal(0);
        BigDecimal serviceFeeZong = new BigDecimal(0);
        BigDecimal peiSongZong = new BigDecimal(0);
        List<Map<String, Object>> list = new ArrayList<>(1);
        for(HashMap<String,Object> entity: maps) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("门店名称", (String)entity.get("storeName"));
            supplierName = (String)entity.get("supplier_name");
            String person =(String)entity.get("contactName")+"("+(String)entity.get("contactPhone")+")";
            map.put("收货人", person);
            map.put("商品名", entity.get("goods_name"));
            map.put("规格", entity.get("specification"));
            map.put("数量", entity.get("goods_num"));
            map.put("售价", entity.get("sale_price"));

            BigDecimal xiaoJi= new BigDecimal(0);
            BigDecimal price = (BigDecimal)entity.get("sale_price");
            Integer goodNum = (Integer)entity.get("goods_num");
            xiaoJi= price.multiply(new BigDecimal(goodNum));
            map.put("商品小计", xiaoJi);
            saleZong = saleZong.add(xiaoJi);//商品总价合计

            BigDecimal serviceFee = (BigDecimal)entity.get("goodsServiceFee");
            BigDecimal  serviceFeeRateB = new BigDecimal(serviceFeeRate);
            BigDecimal serviceFeeAct= serviceFee.multiply(serviceFeeRateB);
            map.put("服务费", serviceFeeAct);
            serviceFeeZong =serviceFeeZong.add(serviceFeeAct);

            BigDecimal deliverFeeAct= serviceFee.subtract(serviceFeeAct);
            map.put("配送费", deliverFeeAct);
            peiSongZong = peiSongZong.add(deliverFeeAct);
            map.put("购买时间", entity.get("create_time"));
            list.add(map);
        }
        //封装第一个sheet封面页的map
        headContent.put("供应商："+supplierName, 9);
        Map<String, Object> firstSheetMap =  new LinkedHashMap<>();
        firstSheetMap.put("headContent",headContent);
        firstSheetMap.put("list",list);
        //没有footContent
        Map<Object, Integer> footContent = new LinkedHashMap<>(1);
        footContent.put("商品总计："+saleZong, 1);//1是指的merge几个单元格
        footContent.put("服务费总计："+serviceFeeZong, 1);
        footContent.put("配送费总计："+peiSongZong, 1);
        firstSheetMap.put("footContent",footContent);
        bigSheetMap.put(supplierName,firstSheetMap);

        //循环取每个理货单，封装为sheetMap
        /*List<HashMap<String,Object>> mapIds = tallySheetGoodsMapperCommon.getTallySheetIds(startTime,endTime,supplierCodeInfo);
        for(HashMap<String,Object> mapid : mapIds){
            Integer tallySheetId =(Integer) mapid.get("tally_sheet_id");
            String storeName =(String) mapid.get("storeName");
            TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                    .eq(TallySheetEntity::getTallySheetId, tallySheetId)
                    .one();
            Map<String, Object> content = tallySheetExportContent(tallySheet);
            bigSheetMap.put(storeName,content);
        }*/
        try {
            FileUtil.downloadExcelMulSheetPlus(bigSheetMap, response,  supplierName+"供应商清单");
        } catch (IOException e) {
            throw new BadRequestException("供应商清单导出失败 " + e.getMessage());
        }
    }

    @Override
    public void exportShopSheet(HttpServletResponse response, String[] exportTime, String storeInfoCode, String deliverMemo) {
        Integer count = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getStatus, TallySheetStatusEnum.TO_CHECK.getValue())
                .likeRight(TallySheetEntity::getCreateTime, exportTime)
                .count();
        if (count > 0) {
            throw new BadRequestException("当前选择的日期仍有未校核的理货单的，请校验后再导出结算单");
        }

        String startTime="";
        String endTime="";
        String exportTime1=exportTime[0];
        String exportTime2=exportTime[1];
        SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date d1 = sdfTime.parse(exportTime1);
            Date d2 = sdfTime.parse(exportTime2);
            if(d1.before(d2)){
                startTime = exportTime1;
                endTime = exportTime2;
            }else{
                startTime = exportTime2;
                endTime = exportTime1;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String deliverMemoLike ="";
        if(deliverMemo!=null && !deliverMemo.equals("")){
            deliverMemoLike = "%"+deliverMemo+"%"; // like就要这样用，不能带单引号，而且写到外面
        }


        List<HashMap<String,Object>> maps = tallySheetGoodsMapperCommon.exportShopSheet(startTime,endTime,storeInfoCode,deliverMemoLike);

        if (maps.size() == 0) {
            throw new BadRequestException("该日期没有理货单");
        }

        //---开始封装数据 bigSheetMap
        Map<String,Map<String, Object>> bigSheetMap = new LinkedHashMap<>();

        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        headContent.put("日期区间："+startTime+"至"+endTime, 6);
        //店铺名称：
        String shopName = "",shopPerson="",shopAddress="",shopDeliverMemo="" ;
        BigDecimal saleZong = new BigDecimal(0);
        //BigDecimal serviceFeeZong = new BigDecimal(0);
        //BigDecimal peiSongZong = new BigDecimal(0);
        List<Map<String, Object>> list = new ArrayList<>(1);
        for(HashMap<String,Object> entity: maps) {
            Map<String,Object> map = new LinkedHashMap<>();

            shopName = (String)entity.get("storeName");
            shopPerson =(String)entity.get("contactName")+"("+(String)entity.get("contactPhone")+")";
            shopAddress = (String)entity.get("shopAddress");
            shopDeliverMemo=  (String)entity.get("deliverMemo");
            map.put("门店名称", shopName);
            map.put("门店地址", shopAddress+"\r" +shopDeliverMemo);
            //map.put("供应商名称", (String)entity.get("supplier_name"));
            map.put("商品名称", entity.get("goods_name"));
            map.put("规格", entity.get("specification"));
            map.put("数量", entity.get("goods_num"));
            //map.put("采购单价", entity.get("sale_price").toString()+"元/"+(String)entity.get("price_unit"));
            BigDecimal xiaoJi= new BigDecimal(0);
            BigDecimal price = (BigDecimal)entity.get("sale_price");
            Integer goodNum = (Integer)entity.get("goods_num");
            xiaoJi= price.multiply(new BigDecimal(goodNum));
            map.put("采购总价", xiaoJi);
            saleZong = saleZong.add(xiaoJi);//商品总价合计
            map.put("采购时间", entity.get("create_time"));
            list.add(map);
        }
        //封装第一个sheet封面页的map
        //headContent.put("门店名称："+shopName, 6);
       // headContent.put("收货人："+shopPerson, 6);
       // headContent.put("收货地址："+shopAddress, 6);
        headContent.put("送货标识："+deliverMemo, 6);
        Map<String, Object> firstSheetMap =  new LinkedHashMap<>();
        firstSheetMap.put("headContent",headContent);
        firstSheetMap.put("list",list);
        //没有footContent
        Map<Object, Integer> footContent = new LinkedHashMap<>(1);
        footContent.put("采购总计："+saleZong, 1);//1是指的merge几个单元格
        firstSheetMap.put("footContent",footContent);
        bigSheetMap.put(shopName,firstSheetMap);

        //循环取每个理货单，封装为sheetMap
        /*List<HashMap<String,Object>> mapIds = tallySheetGoodsMapperCommon.getTallySheetIds(startTime,endTime,supplierCodeInfo);
        for(HashMap<String,Object> mapid : mapIds){
            Integer tallySheetId =(Integer) mapid.get("tally_sheet_id");
            String storeName =(String) mapid.get("storeName");
            TallySheetEntity tallySheet = tallySheetDao.lambdaQuery()
                    .eq(TallySheetEntity::getTallySheetId, tallySheetId)
                    .one();
            Map<String, Object> content = tallySheetExportContent(tallySheet);
            bigSheetMap.put(storeName,content);
        }*/
        try {
            FileUtil.downloadExcelMulSheetPlus(bigSheetMap, response,  shopName+"门店采购清单");
        } catch (IOException e) {
            throw new BadRequestException("门店采购清单导出失败 " + e.getMessage());
        }
    }


    @Override
    public void printLabel(PrintLabelRequest printLabelRequest) {
        List<TallySheetGoodsEntity> tallySheetGoodsEntityList;
        if (StrUtil.isNotEmpty(printLabelRequest.getGenerateDate())) {
            tallySheetGoodsEntityList = tallySheetGoodsDao.lambdaQuery()
                    .likeRight(TallySheetGoodsEntity::getCreateTime, printLabelRequest.getGenerateDate())
                    .list();
        } else {
            tallySheetGoodsEntityList = tallySheetGoodsDao.lambdaQuery()
                    .eq(TallySheetGoodsEntity::getTallSheetCode, printLabelRequest.getTallySheetCode())
                    .list();
        }
        tallySheetGoodsEntityList.forEach(tallySheetGoodsEntity -> {
            //if (!tallySheetGoodsEntity.getPriceUnit().equals("斤")) {
                TsplTemplatePrintRequest tsplTemplatePrintRequest = new TsplTemplatePrintRequest();
                ResponseEnvelope responseEnvelope = null;
                try {
                    JSONObject jsonObject = new JSONObject();
                    ArrayList<Map<String, Object>> arrayList = new ArrayList<>(1);
                    Map<String, Object> map = new HashMap<>();
                    map.put("goods_name", tallySheetGoodsEntity.getGoodsType().equals("area")?tallySheetGoodsEntity.getGoodsName():"【爆】" + tallySheetGoodsEntity.getGoodsName());
                    map.put("qrcode", tallySheetGoodsEntity.getGoodsType() + "@" + tallySheetGoodsEntity.getGoodsInfoCode() + "@集采采商品@" + DateUtil.today());
                    arrayList.add(map);
                    //下面这个by_piece_sticker 就是对应的，快麦网站上配置的模板上，那个表名？
                    jsonObject.set("by_piece_sticker", arrayList);

                    Integer TemplateId =1634957101; // 这个是快麦上 https://admin.iot.kuaimai.com/template_manage/template_edit 编辑的那个模板id
                    tsplTemplatePrintRequest.setSn(printLabelRequest.getMachineCode())
                            .setTemplateId(TemplateId)
                            .setRenderDataJson(jsonObject)
                            .setModel(1)
                            .setPrintTimes(tallySheetGoodsEntity.getGoodsNum());
                    responseEnvelope = kuaimaiCustomClient.tsplTemplatePrint(tsplTemplatePrintRequest);
                    log.info("{} 打印不干胶日志：{}", tallySheetGoodsEntity.getTallSheetCode(), BeanUtil.beanToMap(responseEnvelope));
                } catch (Exception e) {
                    logUtil.sendCustomLog("TallySheetServiceImpl.printLabel", BeanUtil.beanToMap(tsplTemplatePrintRequest), responseEnvelope, e);
                }
            //}
        });
    }

    private Map<String, Object> tallySheetExportContent(TallySheetEntity tallySheet) {
        Map<String, Object> content = new HashMap<>();
        Map<Object, Integer> headContent = new LinkedHashMap<>(1);
        List<Map<String, Object>> list = new ArrayList<>(1);

        List<TallySheetGoodsEntity> goodsList = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, tallySheet.getTallySheetCode())
                .list();
        int row = 5;
        if (TallySheetStatusEnum.TO_REVIEW.getValue().equals(tallySheet.getStatus())
                || TallySheetStatusEnum.HAD_REVIEW.getValue().equals(tallySheet.getStatus())
                || TallySheetStatusEnum.TO_CHECK.getValue().equals(tallySheet.getStatus())) {
            row = 5;
        }
        headContent.put("理货单编号：" + tallySheet.getTallySheetCode(), row);
        headContent.put("买家：" + tallySheet.getStoreContactName() + "(" + tallySheet.getStoreContactPhone() + ")", row);
        headContent.put("门店名称：" + tallySheet.getStoreName(), row);
        headContent.put("收货人：" + tallySheet.getStoreContactName() + "(" + tallySheet.getStoreContactPhone() + ")", row);
        headContent.put("收货地址：" + tallySheet.getDeliveryAddress(), row);
        headContent.put("商品总数量：" + goodsList.stream().mapToInt(TallySheetGoodsEntity::getGoodsNum).sum(), row);
        headContent.put("商品支付：¥" + tallySheet.getForecastRealPayAmount(), row);
        //headContent.put("理货单备注：" + tallySheet.getRemark(), row);
        headContent.put("理货单送货标志：" + tallySheet.getDeliverMemo(), row);

        TallySheetStatusEnum tallySheetStatusEnum = TallySheetStatusEnum.getByValue(tallySheet.getStatus());
        switch (tallySheetStatusEnum) {
            case TO_MAKE_PAYMENT:
                headContent.put("商品需付：¥" + tallySheet.getActualRealPayAmount(), row);
                break;
            case COMPLETED:
                headContent.put("商品实付：¥" + tallySheet.getActualRealPayAmount() + "；线下运费金额实付：¥" + tallySheet.getOfflineFreightAmount() + "；完结备注：" + tallySheet.getFinishRemark(), row);
                break;
            default:
                break;
        }
        //导出二维码
        headContent.put(QrCodeUtil.generate(tallySheet.getTallySheetCode(), 70, 70), row);
        switch (tallySheetStatusEnum) {
            case TO_REVIEW:
            case HAD_REVIEW:
            case TO_CHECK:
                goodsList.forEach(tallySheetGoodsEntity -> {
                    Map<String,Object> map = new LinkedHashMap<>();
                    map.put("商品名", "       " + tallySheetGoodsEntity.getGoodsName() + "       ");
                    map.put("销售单位", "       " + tallySheetGoodsEntity.getSellUnit() + "       ");
                    map.put("规格", "       " + tallySheetGoodsEntity.getSpecification() + "       ");
                    map.put("数量", "       " + tallySheetGoodsEntity.getGoodsNum() + "       ");
                    //map.put("总重量(总数量)", "              " + tallySheetGoodsEntity.getForecastWeight().multiply(Convert.toBigDecimal(tallySheetGoodsEntity.getGoodsNum())) + "              ");
                    map.put("售价", "       " + tallySheetGoodsEntity.getSalePrice().multiply(tallySheetGoodsEntity.getForecastWeight()).setScale(2, RoundingMode.HALF_UP) + "       ");
                    //map.put("商品总优惠", "              " + tallySheetGoodsEntity.getForecastDiscountAmount() + "              ");
                    map.put("商品小计", "              " + tallySheetGoodsEntity.getForecastRealPayAmount() + "              ");
                    list.add(map);
                });
                break;
            case TO_MAKE_PAYMENT:
            case COMPLETED:
                goodsList.forEach(tallySheetGoodsEntity -> {
                    Map<String,Object> map = new LinkedHashMap<>();
                    map.put("商品名", "       " + tallySheetGoodsEntity.getGoodsName() + "       ");
                    map.put("销售单位", "       " + tallySheetGoodsEntity.getSellUnit() + "       ");
                    map.put("规格", "       " + tallySheetGoodsEntity.getSpecification() + "       ");
                    map.put("数量", "       " + tallySheetGoodsEntity.getGoodsNum() + "       ");
                    //map.put("总重量(总数量)", "              " + tallySheetGoodsEntity.getForecastWeight().multiply(Convert.toBigDecimal(tallySheetGoodsEntity.getGoodsNum())) + "              ");
                    //map.put("校核总重量(总数量)", "              " + tallySheetGoodsEntity.getActualTotalWeight() + "       ");
                    map.put("售价", "       " + tallySheetGoodsEntity.getSalePrice().multiply(tallySheetGoodsEntity.getForecastWeight()) + "              ");
                    //map.put("校核售价(单件商品平均值)", "              " + tallySheetGoodsEntity.getCheckSalePrice() + "              ");
                    //map.put("商品总优惠", "              " + tallySheetGoodsEntity.getForecastDiscountAmount() + "              ");
                   // map.put("实际商品总优惠", "              " + tallySheetGoodsEntity.getActualDiscountAmount() + "              ");
                    map.put("商品小计", "              " + tallySheetGoodsEntity.getForecastRealPayAmount() + "              ");
                    //map.put("校核金额小计", "              " + tallySheetGoodsEntity.getActualRealPayAmount() + "              ");
                    list.add(map);
                });
                break;
            default:
                break;
        }

        content.put("headContent", headContent);
        content.put("list", list);

        return content;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TallySheetDto create(TallySheet resources) {
        if(tallySheetRepository.findByTallySheetCode(resources.getTallySheetCode()) != null){
            throw new EntityExistException(TallySheet.class,"tally_sheet_code",resources.getTallySheetCode());
        }
        return tallySheetMapper.toDto(tallySheetRepository.save(resources));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(TallySheet resources) {
        TallySheet tallySheet = tallySheetRepository.findById(resources.getTallySheetId()).orElseGet(TallySheet::new);
        ValidationUtil.isNull( tallySheet.getTallySheetId(),"TallySheet","id",resources.getTallySheetId());
        TallySheet tallySheet1 = null;
        tallySheet1 = tallySheetRepository.findByTallySheetCode(resources.getTallySheetCode());
        if(tallySheet1 != null && !tallySheet1.getTallySheetId().equals(tallySheet.getTallySheetId())){
            throw new EntityExistException(TallySheet.class,"tally_sheet_code",resources.getTallySheetCode());
        }

        //如果状态想变为已完结，但是当前状态不是待送达，就不能完结
        if (TallySheetStatusEnum.COMPLETED.getValue().equals(resources.getStatus())
                && !TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue().equals(tallySheet.getStatus())) {
            throw new BadRequestException("理货单状态不是为待送达，无法完结");
        }
        //如果状态想变为已完结，把已截单的订单也变成已完成，且填写理货单完成时间
        if (TallySheetStatusEnum.COMPLETED.getValue().equals(resources.getStatus())) {
            //填写理货单完成时间
            resources.setCompleteTime(new Date());

            //订单变成已完成
            orderInfoDao.lambdaUpdate()
                    .eq(OrderInfoEntity::getTallySheetCode, tallySheet.getTallySheetCode())
                    .ne(OrderInfoEntity::getStatus, OrderInfoStatusEnum.HAD_CUT_SHEET.getValue())
                    .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.COMPLETED.getValue())
                    .update();
            resources.setPayType("offline");
        }
        if (StrUtil.isNotEmpty(resources.getDeliveryPhone()) && StrUtil.isNotEmpty(resources.getDeliveryName())) {
            resources.setAllocateDriverTime(new Date());
        }

        tallySheet.copy(resources);
        tallySheetRepository.save(tallySheet);
    }

    @Override
    public void deleteAll(Integer[] ids) {
        for (Integer tallySheetId : ids) {
            tallySheetRepository.deleteById(tallySheetId);
        }
    }

    @Override
    public void download(List<TallySheetEntity> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TallySheetEntity tallySheet : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("理货单编码", tallySheet.getTallySheetCode());
            List<TallySheetGoodsEntity> goodsEntityList = tallySheetGoodsDao.lambdaQuery()
                    .eq(TallySheetGoodsEntity::getTallSheetCode, tallySheet.getTallySheetCode())
                    .list();
            map.put("商品数量", goodsEntityList.stream().mapToInt(TallySheetGoodsEntity::getGoodsNum).sum());
            map.put("配送信息", tallySheet.getDeliveryName() + tallySheet.getDeliveryPhone());
            map.put("门店/联系人", tallySheet.getStoreName() + "/" + tallySheet.getStoreContactName() + tallySheet.getStoreContactPhone());
            map.put("商品应付", tallySheet.getForecastRealPayAmount());
            map.put("商品实收", tallySheet.getActualRealPayAmount());
            TallySheetStatusEnum tallySheetStatusEnum = TallySheetStatusEnum.getByValue(tallySheet.getStatus());
            map.put("理货单状态", tallySheetStatusEnum.getTypeMsg());
            map.put("生成时间", tallySheet.getCreateTime());
            map.put("理货单备注", tallySheet.getRemark());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer correctTallySheetWithCreate(CorrectTallySheetRequest correctTallySheetRequest) {
        //判断选择的商品是否已经在理货单商品里了
        Integer exitsCount = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallSheetCode, correctTallySheetRequest.getTallySheetCode())
                .eq(TallySheetGoodsEntity::getGoodsType, correctTallySheetRequest.getGoodsType())
                .eq(TallySheetGoodsEntity::getGoodsInfoCode, correctTallySheetRequest.getGoodsInfoCode())
                .count();
        if (exitsCount > 0) {
            throw new BadRequestException("填加的商品已在理货单商品列表内，请在原有商品列上添加相应商品");
        }

        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, correctTallySheetRequest.getTallySheetCode())
                .one();
        TallySheetGoodsEntity tallySheetGoodsEntity;
        if (correctTallySheetRequest.getGoodsType().equals("area")) {
            AreaGoodsInfoEntity areaGoodsInfo = areaGoodsInfoDao.lambdaQuery()
                    .eq(AreaGoodsInfoEntity::getAreaGoodsInfoCode, correctTallySheetRequest.getGoodsInfoCode())
                    .one();
            GoodsInfoEntity goodsInfo = goodsInfoDao.lambdaQuery()
                    .eq(GoodsInfoEntity::getGoodsInfoCode, areaGoodsInfo.getGoodsInfoCode())
                    .one();
            tallySheetGoodsEntity = BeanUtil.toBean(goodsInfo, TallySheetGoodsEntity.class);
            tallySheetGoodsEntity.setGoodsInfoCode(areaGoodsInfo.getAreaGoodsInfoCode())
                    .setSalePrice(areaGoodsInfo.getSalePrice())
                    .setOriginalSalePrice(BigDecimal.ZERO);
        } else {
            ActivityGoodsInfoEntity activityGoodsInfo = activityGoodsInfoDao.lambdaQuery()
                    .eq(ActivityGoodsInfoEntity::getActivityGoodsInfoCode, correctTallySheetRequest.getGoodsInfoCode())
                    .one();
            GoodsInfoEntity goodsInfo = goodsInfoDao.lambdaQuery()
                    .eq(GoodsInfoEntity::getGoodsInfoCode, activityGoodsInfo.getGoodsInfoCode())
                    .one();
            tallySheetGoodsEntity = BeanUtil.toBean(goodsInfo, TallySheetGoodsEntity.class);
            tallySheetGoodsEntity.setGoodsInfoCode(activityGoodsInfo.getActivityGoodsInfoCode())
                    .setSalePrice(activityGoodsInfo.getSalePrice())
                    .setOriginalSalePrice(goodsInfo.getSalePrice());
        }
        tallySheetGoodsEntity.setGoodsNum(correctTallySheetRequest.getNum())
                .setTallSheetCode(tallySheetEntity.getTallySheetCode())
                .setStoreInfoCode(tallySheetEntity.getStoreInfoCode())
                .setGoodsNum(correctTallySheetRequest.getNum())
                .setGoodsType(correctTallySheetRequest.getGoodsType())
                .setCreateTime(new Date());

        //生成操作日志
        TallySheetOperationLogEntity tallySheetOperationLogEntity = new TallySheetOperationLogEntity();
        String operationContent = "新增商品 " + tallySheetGoodsEntity.getGoodsName()
                + "\n 商品数量为 " + tallySheetGoodsEntity.getGoodsNum();
        tallySheetOperationLogEntity.setTallySheetCode(tallySheetGoodsEntity.getTallSheetCode())
                .setGoodsInfoType(tallySheetGoodsEntity.getGoodsType())
                .setGoodsInfoCode(tallySheetGoodsEntity.getGoodsInfoCode())
                .setOperationPersonName(SecurityUtils.getCurrentUsername())
                .setAction("审查")
                .setOperationContent(operationContent)
                .setCreateTime(new Date());
        tallySheetOperationLogDao.save(tallySheetOperationLogEntity);

        return finalCorrect(tallySheetEntity, tallySheetGoodsEntity);
    }

    @Override
    public List<GoodsSearchDto> goodsSearch(GoodsSearchRequest goodsSearchRequest) {
        List<GoodsSearchDto> goodsSearchDtoList;
        if (goodsSearchRequest.getGoodsType().equals("area")) {
            goodsSearchDtoList = areaGoodsInfoMapperCommon.tallySheetGoodsSearch(goodsSearchRequest.getKeywords());
        } else {
            goodsSearchDtoList = activityGoodsInfoMapperCommon.tallySheetGoodsSearch(goodsSearchRequest.getKeywords());
        }
        goodsSearchDtoList.forEach(goodsSearchDto -> {
            CityCodeEnum cityCodeEnum = CityCodeEnum.getByName(goodsSearchDto.getCityCode());
            goodsSearchDto.setGoodsInfoName(goodsSearchDto.getGoodsInfoName() + "[" + cityCodeEnum.getName() + "]");
        });

        return goodsSearchDtoList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer correctTallySheet(CorrectTallySheetRequest correctTallySheetRequest) {
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, correctTallySheetRequest.getTallySheetCode())
                .one();

        //查询理货单商品信息，因为调用该方法有多处，所以查询的条件不一样
        TallySheetGoodsEntity tallySheetGoodsEntity;
        if (correctTallySheetRequest.getTallySheetGoodsId() != null && correctTallySheetRequest.getTallySheetGoodsId() != 0) {
            tallySheetGoodsEntity = tallySheetGoodsDao.lambdaQuery()
                    .eq(TallySheetGoodsEntity::getTallySheetGoodsId, correctTallySheetRequest.getTallySheetGoodsId())
                    .one();
        } else {
            //从订单退货过来的
            tallySheetGoodsEntity = tallySheetGoodsDao.lambdaQuery()
                    .eq(TallySheetGoodsEntity::getTallSheetCode, tallySheetEntity.getTallySheetCode())
                    .eq(TallySheetGoodsEntity::getGoodsInfoCode, correctTallySheetRequest.getGoodsInfoCode())
                    .one();
            //判断下当前这个理货单商品目前数量是为0 因为订单过来的肯定是退货，所以num为负数，所以该理货单商品为0的话就不需要处理了
            if (tallySheetGoodsEntity.getGoodsNum() == 0) {
                return 0;
            }
        }

        //先把该商品的金额从理货单扣除
        tallySheetEntity.setForecastTotalAmount(tallySheetEntity.getForecastTotalAmount().subtract(tallySheetGoodsEntity.getForecastTotalAmount()))
                .setForecastDiscountAmount(tallySheetEntity.getForecastDiscountAmount().subtract(tallySheetGoodsEntity.getForecastDiscountAmount()))
                .setForecastRealPayAmount(tallySheetEntity.getForecastRealPayAmount().subtract(tallySheetGoodsEntity.getForecastRealPayAmount()));

        //操作日志修改前数量值
        Integer modNum = tallySheetGoodsEntity.getGoodsNum(); //最后修改成的数量

        //把该商品的金额重新计算下, 如果不是最终数量，需要加下计算出最终数量
        if (!correctTallySheetRequest.getIsFinalValue()) {
            //判断下当前这个理货单商品目前数量是否比num的绝对值要小，如果是，那把该理货单商品设置为0
            if (Math.abs(correctTallySheetRequest.getNum()) > tallySheetGoodsEntity.getGoodsNum()) {
                tallySheetGoodsEntity.setGoodsNum(0);
            } else {
                tallySheetGoodsEntity.setGoodsNum(tallySheetGoodsEntity.getGoodsNum() + correctTallySheetRequest.getNum());
            }
        } else {
            tallySheetGoodsEntity.setGoodsNum(correctTallySheetRequest.getNum());
        }

        //生成操作日志
        TallySheetOperationLogEntity tallySheetOperationLogEntity = new TallySheetOperationLogEntity();
        String operationContent = "修改商品 " + tallySheetGoodsEntity.getGoodsName()
                + "\n 把商品数量 " + modNum + " 改成 " + tallySheetGoodsEntity.getGoodsNum();
        tallySheetOperationLogEntity.setTallySheetCode(tallySheetGoodsEntity.getTallSheetCode())
                .setGoodsInfoType(tallySheetGoodsEntity.getGoodsType())
                .setGoodsInfoCode(tallySheetGoodsEntity.getGoodsInfoCode())
                .setOperationPersonName(SecurityUtils.getCurrentUsername())
                .setAction("审查")
                .setOperationContent(operationContent)
                .setCreateTime(new Date());
        tallySheetOperationLogDao.save(tallySheetOperationLogEntity);

        return finalCorrect(tallySheetEntity, tallySheetGoodsEntity);
    }

    @Override
    public void reviewSubmit(String tallySheetCode) {
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery().eq(TallySheetEntity::getTallySheetCode, tallySheetCode).one();
        if (!TallySheetStatusEnum.TO_REVIEW.getValue().equals(tallySheetEntity.getStatus())) {
            throw new BadRequestException("理货单状态不是待审查，无法变成已审查状态");
        }

        tallySheetEntity.setStatus(TallySheetStatusEnum.HAD_REVIEW.getValue()).setUpdateTime(new Date());

        tallySheetDao.updateById(tallySheetEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer goodsCheck(GoodsCheckRequest goodsCheckRequest) {
        if (null == goodsCheckRequest.getActualTotalWeight()) {
            throw new BadRequestException("实际总重量/总数量不能为空");
        }
        if (null == goodsCheckRequest.getGoodsNum()) {
            throw new BadRequestException("商品数量不能为空");
        }

        TallySheetGoodsEntity tallySheetGoodsEntity = tallySheetGoodsDao.lambdaQuery()
                .eq(TallySheetGoodsEntity::getTallySheetGoodsId, goodsCheckRequest.getTallySheetGoodsId())
                .last("for update")
                .one();
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tallySheetGoodsEntity.getTallSheetCode())
                .last("for update")
                .one();

        //生成操作日志
        TallySheetOperationLogEntity tallySheetOperationLogEntity = new TallySheetOperationLogEntity();
        String operationContent = "";
        /*if (tallySheetGoodsEntity.getPriceUnit().equals("斤")) {
            if (tallySheetGoodsEntity.getCheckNumber() != goodsCheckRequest.getGoodsNum()) {
                operationContent += "\n 把校核件数 " + tallySheetGoodsEntity.getCheckNumber() + " 改成 " + goodsCheckRequest.getGoodsNum();
            }
            if (tallySheetGoodsEntity.getActualTotalWeight().compareTo(goodsCheckRequest.getActualTotalWeight()) != 0) {
                operationContent += "\n 把校核总重 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + goodsCheckRequest.getActualTotalWeight();
            }
        } else {*/
            if (tallySheetGoodsEntity.getActualTotalWeight().compareTo(goodsCheckRequest.getActualTotalWeight()) != 0) {
                operationContent += "\n 把校核总量 " + tallySheetGoodsEntity.getActualTotalWeight() + " 改成 " + goodsCheckRequest.getActualTotalWeight();
            }
        //}

        if (StrUtil.isNotEmpty(operationContent)) {
            operationContent = "后台校核： " + tallySheetGoodsEntity.getGoodsName() + operationContent;
            tallySheetOperationLogEntity.setTallySheetCode(tallySheetGoodsEntity.getTallSheetCode())
                    .setGoodsInfoType(tallySheetGoodsEntity.getGoodsType())
                    .setGoodsInfoCode(tallySheetGoodsEntity.getGoodsInfoCode())
                    .setOperationPersonName(SecurityUtils.getCurrentUsername())
                    .setAction("后台校核")
                    .setOperationContent(operationContent)
                    .setCreateTime(new Date());
            tallySheetOperationLogDao.save(tallySheetOperationLogEntity);
        }

        BigDecimal actualTotalAmount;
        BigDecimal actualDiscountAmount;
        BigDecimal actualRealPayAmount;
        if (tallySheetGoodsEntity.getOriginalSalePrice().compareTo(BigDecimal.ZERO) > 0) {
            actualTotalAmount = tallySheetGoodsEntity.getOriginalSalePrice()
                    .multiply(goodsCheckRequest.getActualTotalWeight());
            actualDiscountAmount = (tallySheetGoodsEntity.getOriginalSalePrice()
                    .subtract(tallySheetGoodsEntity.getSalePrice()))
                    .multiply(goodsCheckRequest.getActualTotalWeight());
            actualRealPayAmount = actualTotalAmount.subtract(actualDiscountAmount);
        } else {
            actualTotalAmount = tallySheetGoodsEntity.getSalePrice()
                    .multiply(goodsCheckRequest.getActualTotalWeight());
            actualDiscountAmount = BigDecimal.ZERO;
            actualRealPayAmount = actualTotalAmount;
        }
        BigDecimal checkSalePrice;
        if (goodsCheckRequest.getGoodsNum() == 0) {
            checkSalePrice = BigDecimal.ZERO;
        } else {
            checkSalePrice = goodsCheckRequest.getActualTotalWeight()
                    .multiply(tallySheetGoodsEntity.getSalePrice())
                    .divide(Convert.toBigDecimal(goodsCheckRequest.getGoodsNum()), 2, RoundingMode.HALF_UP);
        }

        tallySheetEntity.setActualTotalAmount(tallySheetEntity.getActualTotalAmount().subtract(tallySheetGoodsEntity.getActualTotalAmount()).add(actualTotalAmount))
                .setActualDiscountAmount(tallySheetEntity.getActualDiscountAmount().subtract(tallySheetGoodsEntity.getActualDiscountAmount()).add(actualDiscountAmount))
                .setActualRealPayAmount(tallySheetEntity.getActualRealPayAmount().subtract(tallySheetGoodsEntity.getActualRealPayAmount()).add(actualRealPayAmount))
                .setUpdateTime(new Date());
        tallySheetGoodsEntity.setActualTotalAmount(actualTotalAmount)
                .setActualDiscountAmount(actualDiscountAmount)
                .setActualRealPayAmount(actualRealPayAmount)
                .setCheckSalePrice(checkSalePrice)
                .setActualTotalWeight(goodsCheckRequest.getActualTotalWeight())
                .setCheckNumber(goodsCheckRequest.getGoodsNum())
                .setUpdateTime(new Date());

        //根据实际金额计算需收运费
        BigDecimal freight = freightUtil.calculateFreight(tallySheetEntity.getActualRealPayAmount());
        tallySheetEntity.setNeedFreightAmount(freight);

        tallySheetDao.updateById(tallySheetEntity);
        tallySheetGoodsDao.updateById(tallySheetGoodsEntity);

        return goodsCheckRequest.getTallySheetGoodsId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submit(TallySheetSubmitRequest tallySheetSubmitRequest) {
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tallySheetSubmitRequest.getTallySheetCode())
                .last("for update")
                .one();
//        if (!TallySheetStatusEnum.TO_CHECK.getValue().equals(tallySheetEntity.getStatus())) {
//            throw new BadRequestException("理货单不是待校核状态，无法改成待送达状态");
//        }

        tallySheetEntity.setStatus(TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue())
                .setDeliveryStatus(DeliveryStatusEnum.HAD_DELIVERED.getValue())
                .setUpdateTime(new Date());
        if (tallySheetEntity.getCheckTime() == null) {
            tallySheetEntity.setCheckTime(new Date());
        }

        //订单状态改为待送达
        orderInfoDao.lambdaUpdate()
                .eq(OrderInfoEntity::getTallySheetCode, tallySheetEntity.getTallySheetCode())
                .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.TO_BE_SERVED.getValue())
                .set(OrderInfoEntity::getDeliveryTime, new Date())
                .update();

        tallySheetDao.updateById(tallySheetEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reorder(String tallySheetCode) {
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tallySheetCode)
                .last("for update")
                .one();
        if (!TallySheetStatusEnum.TO_MAKE_PAYMENT.getValue().equals(tallySheetEntity.getStatus())) {
            throw new BadRequestException("理货单不是待送达状态，无法返单");
        }

        tallySheetEntity.setStatus(TallySheetStatusEnum.TO_CHECK.getValue())
                .setUpdateTime(new Date());
        tallySheetDao.updateById(tallySheetEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void close(String tallySheetCode) {
        TallySheetEntity tallySheetEntity = tallySheetDao.lambdaQuery()
                .eq(TallySheetEntity::getTallySheetCode, tallySheetCode)
                .last("for update")
                .one();
        //已完结的订单无法关闭
        if (TallySheetStatusEnum.COMPLETED.getValue().equals(tallySheetEntity.getStatus())) {
            throw new BadRequestException("理货单不是待送达状态，无法返单");
        }

        tallySheetEntity.setStatus(TallySheetStatusEnum.CLOSED.getValue())
                .setNeedFreightAmount(BigDecimal.ZERO)
                .setUpdateTime(new Date());
        tallySheetDao.updateById(tallySheetEntity);

        //订单也改为取消
        orderInfoDao.lambdaUpdate()
                .eq(OrderInfoEntity::getTallySheetCode, tallySheetEntity.getTallySheetCode())
                .set(OrderInfoEntity::getStatus, OrderInfoStatusEnum.CANCEL.getValue())
                .update();
    }

    @Override
    public void refundFreight(Integer tallySheetId) {
        TallySheetEntity tallySheet = tallySheetDao.lambdaQuery().eq(TallySheetEntity::getTallySheetId, tallySheetId).one();
        if (!TallySheetStatusEnum.COMPLETED.getValue().equals(tallySheet.getStatus())
                && !TallySheetStatusEnum.CLOSED.getValue().equals(tallySheet.getStatus())) {
            throw new BadRequestException("只有完成的或者关闭的理货单才能退款");
        }
        //如果这个理货单未处理过退款 并且 实收运费 > 需收运费
        if (tallySheet.getRefundFreightAmountStatus() == 1
                && tallySheet.getActualFreightAmount().compareTo(tallySheet.getNeedFreightAmount()) > 0) {
            BigDecimal needRefundFreightAmount = tallySheet.getActualFreightAmount().subtract(tallySheet.getNeedFreightAmount());
            RefundRequest refundRequest = new RefundRequest();
            refundRequest.setOrderNo(tallySheet.getPaidFreightOrderNo())
                    .setOrderAmount(tallySheet.getActualRealPayAmount())
                    .setAmount(tallySheet.getActualRealPayAmount());
                //.setOrderAmount(new BigDecimal("1.11"))
               // .setAmount(new BigDecimal("1.11"));
            if (!env.equals("prod")) {
                //refundRequest.setAmount(new BigDecimal("0.01"));
            }
            PayResponse refund = payFactory.getPayClient(PayTypeEnum.WECHAT).refund(refundRequest);
            if (!refund.getCode().equals(PayConstant.SUCCESS_NUM_VALUE)) {
                throw new BadRequestException("退款失败，请联系系统管理员~");
            }
            tallySheet.setRefundFreightAmountStatus(2)
                    .setActualTotalAmount(tallySheet.getNeedFreightAmount());
            tallySheetDao.updateById(tallySheet);
        }
    }

    /**
     * 理货单订正的最后一步
     * @param tallySheetGoodsEntity
     * @param tallySheetEntity
     */
    @Transactional(rollbackFor = Exception.class)
    Integer finalCorrect(TallySheetEntity tallySheetEntity, TallySheetGoodsEntity tallySheetGoodsEntity) {
        //重新计算下理货单商品信息
        BigDecimal forecastTotalAmount;
        BigDecimal forecastDiscountAmount;
        BigDecimal forecastRealPayAmount;
        if (tallySheetGoodsEntity.getOriginalSalePrice().compareTo(BigDecimal.ZERO) > 0) {
            forecastTotalAmount = tallySheetGoodsEntity.getOriginalSalePrice()
                    .multiply(tallySheetGoodsEntity.getForecastWeight())
                    .multiply(Convert.toBigDecimal(tallySheetGoodsEntity.getGoodsNum()));
            forecastDiscountAmount = (tallySheetGoodsEntity.getOriginalSalePrice().subtract(tallySheetGoodsEntity.getSalePrice()))
                    .multiply(tallySheetGoodsEntity.getForecastWeight())
                    .multiply(Convert.toBigDecimal(tallySheetGoodsEntity.getGoodsNum()));
            forecastRealPayAmount = forecastTotalAmount.subtract(forecastDiscountAmount);
        } else {
            forecastTotalAmount = tallySheetGoodsEntity.getSalePrice()
                    .multiply(tallySheetGoodsEntity.getForecastWeight())
                    .multiply(Convert.toBigDecimal(tallySheetGoodsEntity.getGoodsNum()));
            forecastDiscountAmount = BigDecimal.ZERO;
            forecastRealPayAmount = forecastTotalAmount;
        }
        tallySheetGoodsEntity.setForecastTotalAmount(forecastTotalAmount)
                .setForecastDiscountAmount(forecastDiscountAmount)
                .setForecastRealPayAmount(forecastRealPayAmount);
        tallySheetEntity.setForecastTotalAmount(tallySheetEntity.getForecastTotalAmount().add(tallySheetGoodsEntity.getForecastTotalAmount()))
                .setForecastDiscountAmount(tallySheetEntity.getForecastDiscountAmount().add(tallySheetGoodsEntity.getForecastDiscountAmount()))
                .setForecastRealPayAmount(tallySheetEntity.getForecastRealPayAmount().add(tallySheetGoodsEntity.getForecastRealPayAmount()));

        //计算运费
        tallySheetEntity.setNeedFreightAmount(freightUtil.calculateFreight(tallySheetEntity.getForecastRealPayAmount()))
                .setUpdateTime(new Date());

        tallySheetDao.updateById(tallySheetEntity);
        tallySheetGoodsDao.saveOrUpdate(tallySheetGoodsEntity);

        return tallySheetGoodsEntity.getTallySheetGoodsId();
    }
}