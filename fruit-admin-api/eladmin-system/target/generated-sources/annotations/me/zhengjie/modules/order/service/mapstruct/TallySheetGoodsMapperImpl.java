package me.zhengjie.modules.order.service.mapstruct;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.TallySheetGoods;
import me.zhengjie.modules.order.service.dto.TallySheetGoodsDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class TallySheetGoodsMapperImpl implements TallySheetGoodsMapper {

    @Override
    public TallySheetGoods toEntity(TallySheetGoodsDto dto) {
        if ( dto == null ) {
            return null;
        }

        TallySheetGoods tallySheetGoods = new TallySheetGoods();

        tallySheetGoods.setTallySheetGoodsId( dto.getTallySheetGoodsId() );
        tallySheetGoods.setTallSheetCode( dto.getTallSheetCode() );
        tallySheetGoods.setRelatedOrderNo( dto.getRelatedOrderNo() );
        tallySheetGoods.setStoreInfoCode( dto.getStoreInfoCode() );
        tallySheetGoods.setGoodsType( dto.getGoodsType() );
        tallySheetGoods.setGoodsInfoCode( dto.getGoodsInfoCode() );
        tallySheetGoods.setGoodsName( dto.getGoodsName() );
        tallySheetGoods.setGoodsImg( dto.getGoodsImg() );
        tallySheetGoods.setOriginalSalePrice( dto.getOriginalSalePrice() );
        tallySheetGoods.setSalePrice( dto.getSalePrice() );
        if ( dto.getPriceUnit() != null ) {
            tallySheetGoods.setPriceUnit( dto.getPriceUnit().toString() );
        }
        if ( dto.getSellUnit() != null ) {
            tallySheetGoods.setSellUnit( dto.getSellUnit().toString() );
        }
        tallySheetGoods.setForecastWeight( dto.getForecastWeight() );
        tallySheetGoods.setActualWeight( dto.getActualWeight() );
        tallySheetGoods.setGoodsNum( dto.getGoodsNum() );
        tallySheetGoods.setCheckNumber( dto.getCheckNumber() );
        tallySheetGoods.setForecastTotalAmount( dto.getForecastTotalAmount() );
        tallySheetGoods.setForecastDiscountAmount( dto.getForecastDiscountAmount() );
        tallySheetGoods.setForecastRealPayAmount( dto.getForecastRealPayAmount() );
        tallySheetGoods.setActualDiscountAmount( dto.getActualDiscountAmount() );
        tallySheetGoods.setActualRealPayAmount( dto.getActualRealPayAmount() );
        tallySheetGoods.setActualTotalAmount( dto.getActualTotalAmount() );
        tallySheetGoods.setSpecification( dto.getSpecification() );
        tallySheetGoods.setCreateTime( dto.getCreateTime() );
        tallySheetGoods.setUpdateTime( dto.getUpdateTime() );

        return tallySheetGoods;
    }

    @Override
    public TallySheetGoodsDto toDto(TallySheetGoods entity) {
        if ( entity == null ) {
            return null;
        }

        TallySheetGoodsDto tallySheetGoodsDto = new TallySheetGoodsDto();

        tallySheetGoodsDto.setTallySheetGoodsId( entity.getTallySheetGoodsId() );
        tallySheetGoodsDto.setTallSheetCode( entity.getTallSheetCode() );
        tallySheetGoodsDto.setRelatedOrderNo( entity.getRelatedOrderNo() );
        tallySheetGoodsDto.setStoreInfoCode( entity.getStoreInfoCode() );
        tallySheetGoodsDto.setGoodsType( entity.getGoodsType() );
        tallySheetGoodsDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        tallySheetGoodsDto.setGoodsName( entity.getGoodsName() );
        tallySheetGoodsDto.setGoodsImg( entity.getGoodsImg() );
        tallySheetGoodsDto.setOriginalSalePrice( entity.getOriginalSalePrice() );
        tallySheetGoodsDto.setSalePrice( entity.getSalePrice() );
        if ( entity.getPriceUnit() != null ) {
            tallySheetGoodsDto.setPriceUnit( new BigDecimal( entity.getPriceUnit() ) );
        }
        if ( entity.getSellUnit() != null ) {
            tallySheetGoodsDto.setSellUnit( new BigDecimal( entity.getSellUnit() ) );
        }
        tallySheetGoodsDto.setForecastWeight( entity.getForecastWeight() );
        tallySheetGoodsDto.setActualWeight( entity.getActualWeight() );
        tallySheetGoodsDto.setGoodsNum( entity.getGoodsNum() );
        tallySheetGoodsDto.setForecastTotalAmount( entity.getForecastTotalAmount() );
        tallySheetGoodsDto.setForecastDiscountAmount( entity.getForecastDiscountAmount() );
        tallySheetGoodsDto.setForecastRealPayAmount( entity.getForecastRealPayAmount() );
        tallySheetGoodsDto.setActualDiscountAmount( entity.getActualDiscountAmount() );
        tallySheetGoodsDto.setActualRealPayAmount( entity.getActualRealPayAmount() );
        tallySheetGoodsDto.setActualTotalAmount( entity.getActualTotalAmount() );
        tallySheetGoodsDto.setSpecification( entity.getSpecification() );
        tallySheetGoodsDto.setCreateTime( entity.getCreateTime() );
        tallySheetGoodsDto.setUpdateTime( entity.getUpdateTime() );
        tallySheetGoodsDto.setCheckNumber( entity.getCheckNumber() );

        return tallySheetGoodsDto;
    }

    @Override
    public List<TallySheetGoods> toEntity(List<TallySheetGoodsDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<TallySheetGoods> list = new ArrayList<TallySheetGoods>( dtoList.size() );
        for ( TallySheetGoodsDto tallySheetGoodsDto : dtoList ) {
            list.add( toEntity( tallySheetGoodsDto ) );
        }

        return list;
    }

    @Override
    public List<TallySheetGoodsDto> toDto(List<TallySheetGoods> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<TallySheetGoodsDto> list = new ArrayList<TallySheetGoodsDto>( entityList.size() );
        for ( TallySheetGoods tallySheetGoods : entityList ) {
            list.add( toDto( tallySheetGoods ) );
        }

        return list;
    }
}
