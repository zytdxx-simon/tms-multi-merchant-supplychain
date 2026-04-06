package me.zhengjie.modules.order.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.OrderAfterSale;
import me.zhengjie.modules.order.service.dto.OrderAfterSaleDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class OrderAfterSaleMapperImpl implements OrderAfterSaleMapper {

    @Override
    public OrderAfterSale toEntity(OrderAfterSaleDto dto) {
        if ( dto == null ) {
            return null;
        }

        OrderAfterSale orderAfterSale = new OrderAfterSale();

        orderAfterSale.setOrderAfterSaleId( dto.getOrderAfterSaleId() );
        orderAfterSale.setOrderAfterSaleCode( dto.getOrderAfterSaleCode() );
        orderAfterSale.setOrderNo( dto.getOrderNo() );
        orderAfterSale.setForecastRefundMoney( dto.getForecastRefundMoney() );
        orderAfterSale.setForecastRealPayAmount( dto.getForecastRealPayAmount() );
        orderAfterSale.setPhone( dto.getPhone() );
        orderAfterSale.setType( dto.getType() );
        orderAfterSale.setRefundNum( dto.getRefundNum() );
        orderAfterSale.setRefundReason( dto.getRefundReason() );
        orderAfterSale.setRefundImgs( dto.getRefundImgs() );
        orderAfterSale.setGoodsName( dto.getGoodsName() );
        orderAfterSale.setGoodsImg( dto.getGoodsImg() );
        orderAfterSale.setSalePrice( dto.getSalePrice() );
        orderAfterSale.setPriceUnit( dto.getPriceUnit() );
        orderAfterSale.setSellUnit( dto.getSellUnit() );
        orderAfterSale.setForecastRefundAmount( dto.getForecastRefundAmount() );
        orderAfterSale.setGoodsNum( dto.getGoodsNum() );
        orderAfterSale.setSpecification( dto.getSpecification() );
        orderAfterSale.setStatus( dto.getStatus() );
        orderAfterSale.setRefundTime( dto.getRefundTime() );
        orderAfterSale.setCreateTime( dto.getCreateTime() );
        orderAfterSale.setUpdateTime( dto.getUpdateTime() );

        return orderAfterSale;
    }

    @Override
    public OrderAfterSaleDto toDto(OrderAfterSale entity) {
        if ( entity == null ) {
            return null;
        }

        OrderAfterSaleDto orderAfterSaleDto = new OrderAfterSaleDto();

        orderAfterSaleDto.setOrderAfterSaleId( entity.getOrderAfterSaleId() );
        orderAfterSaleDto.setOrderAfterSaleCode( entity.getOrderAfterSaleCode() );
        orderAfterSaleDto.setOrderNo( entity.getOrderNo() );
        orderAfterSaleDto.setForecastRefundMoney( entity.getForecastRefundMoney() );
        orderAfterSaleDto.setForecastRealPayAmount( entity.getForecastRealPayAmount() );
        orderAfterSaleDto.setPhone( entity.getPhone() );
        orderAfterSaleDto.setType( entity.getType() );
        orderAfterSaleDto.setRefundNum( entity.getRefundNum() );
        orderAfterSaleDto.setRefundReason( entity.getRefundReason() );
        orderAfterSaleDto.setRefundImgs( entity.getRefundImgs() );
        orderAfterSaleDto.setGoodsName( entity.getGoodsName() );
        orderAfterSaleDto.setGoodsImg( entity.getGoodsImg() );
        orderAfterSaleDto.setSalePrice( entity.getSalePrice() );
        orderAfterSaleDto.setPriceUnit( entity.getPriceUnit() );
        orderAfterSaleDto.setSellUnit( entity.getSellUnit() );
        orderAfterSaleDto.setForecastRefundAmount( entity.getForecastRefundAmount() );
        orderAfterSaleDto.setGoodsNum( entity.getGoodsNum() );
        orderAfterSaleDto.setSpecification( entity.getSpecification() );
        orderAfterSaleDto.setStatus( entity.getStatus() );
        orderAfterSaleDto.setRefundTime( entity.getRefundTime() );
        orderAfterSaleDto.setCreateTime( entity.getCreateTime() );
        orderAfterSaleDto.setUpdateTime( entity.getUpdateTime() );

        return orderAfterSaleDto;
    }

    @Override
    public List<OrderAfterSale> toEntity(List<OrderAfterSaleDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<OrderAfterSale> list = new ArrayList<OrderAfterSale>( dtoList.size() );
        for ( OrderAfterSaleDto orderAfterSaleDto : dtoList ) {
            list.add( toEntity( orderAfterSaleDto ) );
        }

        return list;
    }

    @Override
    public List<OrderAfterSaleDto> toDto(List<OrderAfterSale> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<OrderAfterSaleDto> list = new ArrayList<OrderAfterSaleDto>( entityList.size() );
        for ( OrderAfterSale orderAfterSale : entityList ) {
            list.add( toDto( orderAfterSale ) );
        }

        return list;
    }
}
