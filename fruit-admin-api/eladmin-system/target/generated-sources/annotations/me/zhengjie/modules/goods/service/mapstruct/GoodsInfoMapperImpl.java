package me.zhengjie.modules.goods.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.goods.domain.GoodsInfo;
import me.zhengjie.modules.goods.service.dto.GoodsInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class GoodsInfoMapperImpl implements GoodsInfoMapper {

    @Override
    public GoodsInfo toEntity(GoodsInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        GoodsInfo goodsInfo = new GoodsInfo();

        goodsInfo.setGoodsInfoId( dto.getGoodsInfoId() );
        goodsInfo.setGoodsInfoCode( dto.getGoodsInfoCode() );
        goodsInfo.setCategoryId( dto.getCategoryId() );
        goodsInfo.setIndexCategoryId( dto.getIndexCategoryId() );
        goodsInfo.setGoodsName( dto.getGoodsName() );
        goodsInfo.setGoodsDescription( dto.getGoodsDescription() );
        goodsInfo.setGoodsImg( dto.getGoodsImg() );
        goodsInfo.setGoodsDetailImgs( dto.getGoodsDetailImgs() );
        goodsInfo.setGoodsDetail( dto.getGoodsDetail() );
        goodsInfo.setPurchaseSpecification( dto.getPurchaseSpecification() );
        goodsInfo.setCostPrice( dto.getCostPrice() );
        goodsInfo.setSalePrice( dto.getSalePrice() );
        goodsInfo.setServiceFee( dto.getServiceFee() );
        goodsInfo.setSupplierCode( dto.getSupplierCode() );
        goodsInfo.setPriceUnit( dto.getPriceUnit() );
        goodsInfo.setSellUnit( dto.getSellUnit() );
        goodsInfo.setForecastWeight( dto.getForecastWeight() );
        goodsInfo.setForecastPrice( dto.getForecastPrice() );
        goodsInfo.setPriceLabel( dto.getPriceLabel() );
        goodsInfo.setAttribute( dto.getAttribute() );
        goodsInfo.setWeight( dto.getWeight() );
        goodsInfo.setStatus( dto.getStatus() );
        goodsInfo.setCornerMark( dto.getCornerMark() );
        goodsInfo.setTag( dto.getTag() );
        goodsInfo.setIsRecommendShoppingCart( dto.getIsRecommendShoppingCart() );
        goodsInfo.setStock( dto.getStock() );
        goodsInfo.setSpecification( dto.getSpecification() );
        goodsInfo.setSales( dto.getSales() );
        goodsInfo.setActualSales( dto.getActualSales() );
        goodsInfo.setIsDelete( dto.getIsDelete() );
        goodsInfo.setCreateTime( dto.getCreateTime() );
        goodsInfo.setUpdateTime( dto.getUpdateTime() );

        return goodsInfo;
    }

    @Override
    public GoodsInfoDto toDto(GoodsInfo entity) {
        if ( entity == null ) {
            return null;
        }

        GoodsInfoDto goodsInfoDto = new GoodsInfoDto();

        goodsInfoDto.setGoodsInfoId( entity.getGoodsInfoId() );
        goodsInfoDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        goodsInfoDto.setCategoryId( entity.getCategoryId() );
        goodsInfoDto.setIndexCategoryId( entity.getIndexCategoryId() );
        goodsInfoDto.setGoodsName( entity.getGoodsName() );
        goodsInfoDto.setGoodsDescription( entity.getGoodsDescription() );
        goodsInfoDto.setGoodsImg( entity.getGoodsImg() );
        goodsInfoDto.setGoodsDetailImgs( entity.getGoodsDetailImgs() );
        goodsInfoDto.setGoodsDetail( entity.getGoodsDetail() );
        goodsInfoDto.setPurchaseSpecification( entity.getPurchaseSpecification() );
        goodsInfoDto.setCostPrice( entity.getCostPrice() );
        goodsInfoDto.setSalePrice( entity.getSalePrice() );
        goodsInfoDto.setPriceUnit( entity.getPriceUnit() );
        goodsInfoDto.setSellUnit( entity.getSellUnit() );
        goodsInfoDto.setForecastWeight( entity.getForecastWeight() );
        goodsInfoDto.setForecastPrice( entity.getForecastPrice() );
        goodsInfoDto.setPriceLabel( entity.getPriceLabel() );
        goodsInfoDto.setAttribute( entity.getAttribute() );
        goodsInfoDto.setWeight( entity.getWeight() );
        goodsInfoDto.setStatus( entity.getStatus() );
        goodsInfoDto.setCornerMark( entity.getCornerMark() );
        goodsInfoDto.setTag( entity.getTag() );
        goodsInfoDto.setIsRecommendShoppingCart( entity.getIsRecommendShoppingCart() );
        goodsInfoDto.setStock( entity.getStock() );
        goodsInfoDto.setSpecification( entity.getSpecification() );
        goodsInfoDto.setSales( entity.getSales() );
        goodsInfoDto.setActualSales( entity.getActualSales() );
        goodsInfoDto.setIsDelete( entity.getIsDelete() );
        goodsInfoDto.setCreateTime( entity.getCreateTime() );
        goodsInfoDto.setUpdateTime( entity.getUpdateTime() );
        goodsInfoDto.setServiceFee( entity.getServiceFee() );
        goodsInfoDto.setSupplierCode( entity.getSupplierCode() );

        return goodsInfoDto;
    }

    @Override
    public List<GoodsInfo> toEntity(List<GoodsInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<GoodsInfo> list = new ArrayList<GoodsInfo>( dtoList.size() );
        for ( GoodsInfoDto goodsInfoDto : dtoList ) {
            list.add( toEntity( goodsInfoDto ) );
        }

        return list;
    }

    @Override
    public List<GoodsInfoDto> toDto(List<GoodsInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<GoodsInfoDto> list = new ArrayList<GoodsInfoDto>( entityList.size() );
        for ( GoodsInfo goodsInfo : entityList ) {
            list.add( toDto( goodsInfo ) );
        }

        return list;
    }
}
