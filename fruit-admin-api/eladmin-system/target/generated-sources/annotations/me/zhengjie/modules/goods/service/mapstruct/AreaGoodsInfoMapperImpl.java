package me.zhengjie.modules.goods.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.goods.domain.AreaGoodsInfo;
import me.zhengjie.modules.goods.service.dto.AreaGoodsInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class AreaGoodsInfoMapperImpl implements AreaGoodsInfoMapper {

    @Override
    public AreaGoodsInfo toEntity(AreaGoodsInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        AreaGoodsInfo areaGoodsInfo = new AreaGoodsInfo();

        areaGoodsInfo.setAreaGoodsInfoId( dto.getAreaGoodsInfoId() );
        areaGoodsInfo.setAreaGoodsInfoCode( dto.getAreaGoodsInfoCode() );
        areaGoodsInfo.setGoodsInfoCode( dto.getGoodsInfoCode() );
        areaGoodsInfo.setCityCode( dto.getCityCode() );
        areaGoodsInfo.setCostPrice( dto.getCostPrice() );
        areaGoodsInfo.setSalePrice( dto.getSalePrice() );
        areaGoodsInfo.setPriceLabel( dto.getPriceLabel() );
        areaGoodsInfo.setStatus( dto.getStatus() );
        areaGoodsInfo.setStock( dto.getStock() );
        areaGoodsInfo.setSales( dto.getSales() );
        areaGoodsInfo.setActualSales( dto.getActualSales() );
        areaGoodsInfo.setIsDelete( dto.getIsDelete() );
        areaGoodsInfo.setCreateTime( dto.getCreateTime() );
        areaGoodsInfo.setUpdateTime( dto.getUpdateTime() );

        return areaGoodsInfo;
    }

    @Override
    public AreaGoodsInfoDto toDto(AreaGoodsInfo entity) {
        if ( entity == null ) {
            return null;
        }

        AreaGoodsInfoDto areaGoodsInfoDto = new AreaGoodsInfoDto();

        areaGoodsInfoDto.setAreaGoodsInfoId( entity.getAreaGoodsInfoId() );
        areaGoodsInfoDto.setAreaGoodsInfoCode( entity.getAreaGoodsInfoCode() );
        areaGoodsInfoDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        areaGoodsInfoDto.setCityCode( entity.getCityCode() );
        areaGoodsInfoDto.setCostPrice( entity.getCostPrice() );
        areaGoodsInfoDto.setSalePrice( entity.getSalePrice() );
        areaGoodsInfoDto.setPriceLabel( entity.getPriceLabel() );
        areaGoodsInfoDto.setStatus( entity.getStatus() );
        areaGoodsInfoDto.setStock( entity.getStock() );
        areaGoodsInfoDto.setSales( entity.getSales() );
        areaGoodsInfoDto.setActualSales( entity.getActualSales() );
        areaGoodsInfoDto.setIsDelete( entity.getIsDelete() );
        areaGoodsInfoDto.setCreateTime( entity.getCreateTime() );
        areaGoodsInfoDto.setUpdateTime( entity.getUpdateTime() );

        return areaGoodsInfoDto;
    }

    @Override
    public List<AreaGoodsInfo> toEntity(List<AreaGoodsInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<AreaGoodsInfo> list = new ArrayList<AreaGoodsInfo>( dtoList.size() );
        for ( AreaGoodsInfoDto areaGoodsInfoDto : dtoList ) {
            list.add( toEntity( areaGoodsInfoDto ) );
        }

        return list;
    }

    @Override
    public List<AreaGoodsInfoDto> toDto(List<AreaGoodsInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<AreaGoodsInfoDto> list = new ArrayList<AreaGoodsInfoDto>( entityList.size() );
        for ( AreaGoodsInfo areaGoodsInfo : entityList ) {
            list.add( toDto( areaGoodsInfo ) );
        }

        return list;
    }
}
