package me.zhengjie.modules.order.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.OrderGoods;
import me.zhengjie.modules.order.service.dto.OrderGoodsDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class OrderGoodsMapperImpl implements OrderGoodsMapper {

    @Override
    public OrderGoods toEntity(OrderGoodsDto dto) {
        if ( dto == null ) {
            return null;
        }

        OrderGoods orderGoods = new OrderGoods();

        orderGoods.setOrderGoodsId( dto.getOrderGoodsId() );
        orderGoods.setOrderNo( dto.getOrderNo() );
        orderGoods.setStoreInfoCode( dto.getStoreInfoCode() );
        orderGoods.setTallySheetCode( dto.getTallySheetCode() );
        orderGoods.setGoodsType( dto.getGoodsType() );
        orderGoods.setGoodsInfoCode( dto.getGoodsInfoCode() );
        orderGoods.setGoodsName( dto.getGoodsName() );
        orderGoods.setGoodsImg( dto.getGoodsImg() );
        orderGoods.setOriginalSalePrice( dto.getOriginalSalePrice() );
        orderGoods.setSalePrice( dto.getSalePrice() );
        orderGoods.setPriceUnit( dto.getPriceUnit() );
        orderGoods.setSellUnit( dto.getSellUnit() );
        orderGoods.setForecastWeight( dto.getForecastWeight() );
        orderGoods.setGoodsNum( dto.getGoodsNum() );
        orderGoods.setForecastTotalAmount( dto.getForecastTotalAmount() );
        orderGoods.setForecastDiscountAmount( dto.getForecastDiscountAmount() );
        orderGoods.setForecastRealPayAmount( dto.getForecastRealPayAmount() );
        orderGoods.setSpecification( dto.getSpecification() );
        orderGoods.setStatus( dto.getStatus() );
        orderGoods.setCreateTime( dto.getCreateTime() );
        orderGoods.setUpdateTime( dto.getUpdateTime() );

        return orderGoods;
    }

    @Override
    public OrderGoodsDto toDto(OrderGoods entity) {
        if ( entity == null ) {
            return null;
        }

        OrderGoodsDto orderGoodsDto = new OrderGoodsDto();

        orderGoodsDto.setOrderGoodsId( entity.getOrderGoodsId() );
        orderGoodsDto.setOrderNo( entity.getOrderNo() );
        orderGoodsDto.setStoreInfoCode( entity.getStoreInfoCode() );
        orderGoodsDto.setTallySheetCode( entity.getTallySheetCode() );
        orderGoodsDto.setGoodsType( entity.getGoodsType() );
        orderGoodsDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        orderGoodsDto.setGoodsName( entity.getGoodsName() );
        orderGoodsDto.setGoodsImg( entity.getGoodsImg() );
        orderGoodsDto.setOriginalSalePrice( entity.getOriginalSalePrice() );
        orderGoodsDto.setSalePrice( entity.getSalePrice() );
        orderGoodsDto.setPriceUnit( entity.getPriceUnit() );
        orderGoodsDto.setSellUnit( entity.getSellUnit() );
        orderGoodsDto.setForecastWeight( entity.getForecastWeight() );
        orderGoodsDto.setGoodsNum( entity.getGoodsNum() );
        orderGoodsDto.setForecastTotalAmount( entity.getForecastTotalAmount() );
        orderGoodsDto.setForecastDiscountAmount( entity.getForecastDiscountAmount() );
        orderGoodsDto.setForecastRealPayAmount( entity.getForecastRealPayAmount() );
        orderGoodsDto.setSpecification( entity.getSpecification() );
        orderGoodsDto.setStatus( entity.getStatus() );
        orderGoodsDto.setCreateTime( entity.getCreateTime() );
        orderGoodsDto.setUpdateTime( entity.getUpdateTime() );

        return orderGoodsDto;
    }

    @Override
    public List<OrderGoods> toEntity(List<OrderGoodsDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<OrderGoods> list = new ArrayList<OrderGoods>( dtoList.size() );
        for ( OrderGoodsDto orderGoodsDto : dtoList ) {
            list.add( toEntity( orderGoodsDto ) );
        }

        return list;
    }

    @Override
    public List<OrderGoodsDto> toDto(List<OrderGoods> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<OrderGoodsDto> list = new ArrayList<OrderGoodsDto>( entityList.size() );
        for ( OrderGoods orderGoods : entityList ) {
            list.add( toDto( orderGoods ) );
        }

        return list;
    }
}
