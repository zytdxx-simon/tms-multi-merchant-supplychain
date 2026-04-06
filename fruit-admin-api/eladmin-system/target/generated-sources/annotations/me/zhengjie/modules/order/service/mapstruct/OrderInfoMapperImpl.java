package me.zhengjie.modules.order.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.OrderInfo;
import me.zhengjie.modules.order.service.dto.OrderInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class OrderInfoMapperImpl implements OrderInfoMapper {

    @Override
    public OrderInfo toEntity(OrderInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        OrderInfo orderInfo = new OrderInfo();

        orderInfo.setOrderInfoId( dto.getOrderInfoId() );
        orderInfo.setOrderNo( dto.getOrderNo() );
        orderInfo.setOutTradeNo( dto.getOutTradeNo() );
        orderInfo.setMerchantInfoCode( dto.getMerchantInfoCode() );
        orderInfo.setStoreInfoCode( dto.getStoreInfoCode() );
        orderInfo.setTallySheetCode( dto.getTallySheetCode() );
        orderInfo.setOrderAmount( dto.getOrderAmount() );
        orderInfo.setDiscountAmount( dto.getDiscountAmount() );
        orderInfo.setRealPayAmount( dto.getRealPayAmount() );
        orderInfo.setNeedFreightAmount( dto.getNeedFreightAmount() );
        orderInfo.setFreightAmount( dto.getFreightAmount() );
        orderInfo.setRefundFreightAmount( dto.getRefundFreightAmount() );
        orderInfo.setPayType( dto.getPayType() );
        orderInfo.setExt( dto.getExt() );
        orderInfo.setRemark( dto.getRemark() );
        orderInfo.setNeedForePayAmount( dto.getNeedForePayAmount() );
        orderInfo.setStatus( dto.getStatus() );
        orderInfo.setPayTime( dto.getPayTime() );
        orderInfo.setCutOffTime( dto.getCutOffTime() );
        orderInfo.setDeliveryTime( dto.getDeliveryTime() );
        orderInfo.setCompleteTime( dto.getCompleteTime() );
        orderInfo.setCreateTime( dto.getCreateTime() );
        orderInfo.setUpdateTime( dto.getUpdateTime() );

        return orderInfo;
    }

    @Override
    public OrderInfoDto toDto(OrderInfo entity) {
        if ( entity == null ) {
            return null;
        }

        OrderInfoDto orderInfoDto = new OrderInfoDto();

        orderInfoDto.setOrderInfoId( entity.getOrderInfoId() );
        orderInfoDto.setOrderNo( entity.getOrderNo() );
        orderInfoDto.setOutTradeNo( entity.getOutTradeNo() );
        orderInfoDto.setMerchantInfoCode( entity.getMerchantInfoCode() );
        orderInfoDto.setStoreInfoCode( entity.getStoreInfoCode() );
        orderInfoDto.setTallySheetCode( entity.getTallySheetCode() );
        orderInfoDto.setOrderAmount( entity.getOrderAmount() );
        orderInfoDto.setDiscountAmount( entity.getDiscountAmount() );
        orderInfoDto.setRealPayAmount( entity.getRealPayAmount() );
        orderInfoDto.setNeedFreightAmount( entity.getNeedFreightAmount() );
        orderInfoDto.setFreightAmount( entity.getFreightAmount() );
        orderInfoDto.setRefundFreightAmount( entity.getRefundFreightAmount() );
        orderInfoDto.setNeedForePayAmount( entity.getNeedForePayAmount() );
        orderInfoDto.setPayType( entity.getPayType() );
        orderInfoDto.setExt( entity.getExt() );
        orderInfoDto.setRemark( entity.getRemark() );
        orderInfoDto.setStatus( entity.getStatus() );
        orderInfoDto.setPayTime( entity.getPayTime() );
        orderInfoDto.setCutOffTime( entity.getCutOffTime() );
        orderInfoDto.setDeliveryTime( entity.getDeliveryTime() );
        orderInfoDto.setCompleteTime( entity.getCompleteTime() );
        orderInfoDto.setCreateTime( entity.getCreateTime() );
        orderInfoDto.setUpdateTime( entity.getUpdateTime() );

        return orderInfoDto;
    }

    @Override
    public List<OrderInfo> toEntity(List<OrderInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<OrderInfo> list = new ArrayList<OrderInfo>( dtoList.size() );
        for ( OrderInfoDto orderInfoDto : dtoList ) {
            list.add( toEntity( orderInfoDto ) );
        }

        return list;
    }

    @Override
    public List<OrderInfoDto> toDto(List<OrderInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<OrderInfoDto> list = new ArrayList<OrderInfoDto>( entityList.size() );
        for ( OrderInfo orderInfo : entityList ) {
            list.add( toDto( orderInfo ) );
        }

        return list;
    }
}
