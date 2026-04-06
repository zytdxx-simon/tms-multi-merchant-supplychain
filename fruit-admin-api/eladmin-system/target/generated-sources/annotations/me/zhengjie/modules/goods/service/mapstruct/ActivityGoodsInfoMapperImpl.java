package me.zhengjie.modules.goods.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.goods.domain.ActivityGoodsInfo;
import me.zhengjie.modules.goods.service.dto.ActivityGoodsInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class ActivityGoodsInfoMapperImpl implements ActivityGoodsInfoMapper {

    @Override
    public ActivityGoodsInfo toEntity(ActivityGoodsInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        ActivityGoodsInfo activityGoodsInfo = new ActivityGoodsInfo();

        activityGoodsInfo.setActivityGoodsInfoId( dto.getActivityGoodsInfoId() );
        activityGoodsInfo.setActivityGoodsInfoCode( dto.getActivityGoodsInfoCode() );
        activityGoodsInfo.setActivityId( dto.getActivityId() );
        activityGoodsInfo.setGoodsInfoCode( dto.getGoodsInfoCode() );
        activityGoodsInfo.setCityCode( dto.getCityCode() );
        activityGoodsInfo.setSalePrice( dto.getSalePrice() );
        activityGoodsInfo.setPriceLabel( dto.getPriceLabel() );
        activityGoodsInfo.setStatus( dto.getStatus() );
        activityGoodsInfo.setStock( dto.getStock() );
        activityGoodsInfo.setSales( dto.getSales() );
        activityGoodsInfo.setActualSales( dto.getActualSales() );
        activityGoodsInfo.setStartTime( dto.getStartTime() );
        activityGoodsInfo.setEndTime( dto.getEndTime() );
        activityGoodsInfo.setWeight( dto.getWeight() );
        activityGoodsInfo.setIsDelete( dto.getIsDelete() );
        activityGoodsInfo.setCreateTime( dto.getCreateTime() );
        activityGoodsInfo.setUpdateTime( dto.getUpdateTime() );

        return activityGoodsInfo;
    }

    @Override
    public ActivityGoodsInfoDto toDto(ActivityGoodsInfo entity) {
        if ( entity == null ) {
            return null;
        }

        ActivityGoodsInfoDto activityGoodsInfoDto = new ActivityGoodsInfoDto();

        activityGoodsInfoDto.setActivityGoodsInfoId( entity.getActivityGoodsInfoId() );
        activityGoodsInfoDto.setActivityGoodsInfoCode( entity.getActivityGoodsInfoCode() );
        activityGoodsInfoDto.setActivityId( entity.getActivityId() );
        activityGoodsInfoDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        activityGoodsInfoDto.setCityCode( entity.getCityCode() );
        activityGoodsInfoDto.setSalePrice( entity.getSalePrice() );
        activityGoodsInfoDto.setPriceLabel( entity.getPriceLabel() );
        activityGoodsInfoDto.setStatus( entity.getStatus() );
        activityGoodsInfoDto.setStock( entity.getStock() );
        activityGoodsInfoDto.setSales( entity.getSales() );
        activityGoodsInfoDto.setActualSales( entity.getActualSales() );
        activityGoodsInfoDto.setStartTime( entity.getStartTime() );
        activityGoodsInfoDto.setEndTime( entity.getEndTime() );
        activityGoodsInfoDto.setWeight( entity.getWeight() );
        activityGoodsInfoDto.setIsDelete( entity.getIsDelete() );
        activityGoodsInfoDto.setCreateTime( entity.getCreateTime() );
        activityGoodsInfoDto.setUpdateTime( entity.getUpdateTime() );

        return activityGoodsInfoDto;
    }

    @Override
    public List<ActivityGoodsInfo> toEntity(List<ActivityGoodsInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<ActivityGoodsInfo> list = new ArrayList<ActivityGoodsInfo>( dtoList.size() );
        for ( ActivityGoodsInfoDto activityGoodsInfoDto : dtoList ) {
            list.add( toEntity( activityGoodsInfoDto ) );
        }

        return list;
    }

    @Override
    public List<ActivityGoodsInfoDto> toDto(List<ActivityGoodsInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<ActivityGoodsInfoDto> list = new ArrayList<ActivityGoodsInfoDto>( entityList.size() );
        for ( ActivityGoodsInfo activityGoodsInfo : entityList ) {
            list.add( toDto( activityGoodsInfo ) );
        }

        return list;
    }
}
