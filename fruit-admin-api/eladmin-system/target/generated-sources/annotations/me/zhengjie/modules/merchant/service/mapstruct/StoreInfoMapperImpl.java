package me.zhengjie.modules.merchant.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.merchant.domain.StoreInfo;
import me.zhengjie.modules.merchant.service.dto.StoreInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class StoreInfoMapperImpl implements StoreInfoMapper {

    @Override
    public StoreInfo toEntity(StoreInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        StoreInfo storeInfo = new StoreInfo();

        storeInfo.setStoreInfoId( dto.getStoreInfoId() );
        storeInfo.setStoreInfoCode( dto.getStoreInfoCode() );
        storeInfo.setApplyCode( dto.getApplyCode() );
        storeInfo.setStoreName( dto.getStoreName() );
        storeInfo.setMerchantInfoCode( dto.getMerchantInfoCode() );
        storeInfo.setProvince( dto.getProvince() );
        storeInfo.setProvinceCode( dto.getProvinceCode() );
        storeInfo.setCity( dto.getCity() );
        storeInfo.setCityCode( dto.getCityCode() );
        storeInfo.setRegion( dto.getRegion() );
        storeInfo.setRegionCode( dto.getRegionCode() );
        storeInfo.setAddress( dto.getAddress() );
        storeInfo.setContactPhone( dto.getContactPhone() );
        storeInfo.setContactName( dto.getContactName() );
        storeInfo.setLogo( dto.getLogo() );
        storeInfo.setShopImage( dto.getShopImage() );
        storeInfo.setAuditStatus( dto.getAuditStatus() );
        storeInfo.setAuditReason( dto.getAuditReason() );
        storeInfo.setStatus( dto.getStatus() );
        storeInfo.setLon( dto.getLon() );
        storeInfo.setLat( dto.getLat() );
        storeInfo.setRemark( dto.getRemark() );
        storeInfo.setDeliverMemo( dto.getDeliverMemo() );
        storeInfo.setApplyTime( dto.getApplyTime() );
        storeInfo.setApprovedTime( dto.getApprovedTime() );
        storeInfo.setAuditFailureTime( dto.getAuditFailureTime() );
        storeInfo.setCreateTime( dto.getCreateTime() );
        storeInfo.setUpdateTime( dto.getUpdateTime() );

        return storeInfo;
    }

    @Override
    public StoreInfoDto toDto(StoreInfo entity) {
        if ( entity == null ) {
            return null;
        }

        StoreInfoDto storeInfoDto = new StoreInfoDto();

        storeInfoDto.setStoreInfoId( entity.getStoreInfoId() );
        storeInfoDto.setStoreInfoCode( entity.getStoreInfoCode() );
        storeInfoDto.setApplyCode( entity.getApplyCode() );
        storeInfoDto.setStoreName( entity.getStoreName() );
        storeInfoDto.setMerchantInfoCode( entity.getMerchantInfoCode() );
        storeInfoDto.setProvince( entity.getProvince() );
        storeInfoDto.setProvinceCode( entity.getProvinceCode() );
        storeInfoDto.setCity( entity.getCity() );
        storeInfoDto.setCityCode( entity.getCityCode() );
        storeInfoDto.setRegion( entity.getRegion() );
        storeInfoDto.setRegionCode( entity.getRegionCode() );
        storeInfoDto.setAddress( entity.getAddress() );
        storeInfoDto.setContactPhone( entity.getContactPhone() );
        storeInfoDto.setContactName( entity.getContactName() );
        storeInfoDto.setLogo( entity.getLogo() );
        storeInfoDto.setShopImage( entity.getShopImage() );
        storeInfoDto.setAuditStatus( entity.getAuditStatus() );
        storeInfoDto.setAuditReason( entity.getAuditReason() );
        storeInfoDto.setStatus( entity.getStatus() );
        storeInfoDto.setLon( entity.getLon() );
        storeInfoDto.setLat( entity.getLat() );
        storeInfoDto.setRemark( entity.getRemark() );
        storeInfoDto.setApplyTime( entity.getApplyTime() );
        storeInfoDto.setApprovedTime( entity.getApprovedTime() );
        storeInfoDto.setAuditFailureTime( entity.getAuditFailureTime() );
        storeInfoDto.setCreateTime( entity.getCreateTime() );
        storeInfoDto.setUpdateTime( entity.getUpdateTime() );
        storeInfoDto.setDeliverMemo( entity.getDeliverMemo() );

        return storeInfoDto;
    }

    @Override
    public List<StoreInfo> toEntity(List<StoreInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<StoreInfo> list = new ArrayList<StoreInfo>( dtoList.size() );
        for ( StoreInfoDto storeInfoDto : dtoList ) {
            list.add( toEntity( storeInfoDto ) );
        }

        return list;
    }

    @Override
    public List<StoreInfoDto> toDto(List<StoreInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<StoreInfoDto> list = new ArrayList<StoreInfoDto>( entityList.size() );
        for ( StoreInfo storeInfo : entityList ) {
            list.add( toDto( storeInfo ) );
        }

        return list;
    }
}
