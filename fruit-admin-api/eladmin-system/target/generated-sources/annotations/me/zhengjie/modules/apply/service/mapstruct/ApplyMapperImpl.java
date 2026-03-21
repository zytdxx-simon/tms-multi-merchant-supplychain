package me.zhengjie.modules.apply.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.apply.service.dto.ApplyDto;
import me.zhengjie.modules.merchant.domain.StoreInfo;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:21+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class ApplyMapperImpl implements ApplyMapper {

    @Override
    public StoreInfo toEntity(ApplyDto dto) {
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
        storeInfo.setApplyTime( dto.getApplyTime() );
        storeInfo.setApprovedTime( dto.getApprovedTime() );
        storeInfo.setAuditFailureTime( dto.getAuditFailureTime() );
        storeInfo.setCreateTime( dto.getCreateTime() );
        storeInfo.setUpdateTime( dto.getUpdateTime() );

        return storeInfo;
    }

    @Override
    public ApplyDto toDto(StoreInfo entity) {
        if ( entity == null ) {
            return null;
        }

        ApplyDto applyDto = new ApplyDto();

        applyDto.setStoreInfoId( entity.getStoreInfoId() );
        applyDto.setStoreInfoCode( entity.getStoreInfoCode() );
        applyDto.setApplyCode( entity.getApplyCode() );
        applyDto.setStoreName( entity.getStoreName() );
        applyDto.setMerchantInfoCode( entity.getMerchantInfoCode() );
        applyDto.setProvince( entity.getProvince() );
        applyDto.setProvinceCode( entity.getProvinceCode() );
        applyDto.setCity( entity.getCity() );
        applyDto.setCityCode( entity.getCityCode() );
        applyDto.setRegion( entity.getRegion() );
        applyDto.setRegionCode( entity.getRegionCode() );
        applyDto.setAddress( entity.getAddress() );
        applyDto.setContactPhone( entity.getContactPhone() );
        applyDto.setContactName( entity.getContactName() );
        applyDto.setLogo( entity.getLogo() );
        applyDto.setShopImage( entity.getShopImage() );
        applyDto.setAuditStatus( entity.getAuditStatus() );
        applyDto.setAuditReason( entity.getAuditReason() );
        applyDto.setStatus( entity.getStatus() );
        applyDto.setLon( entity.getLon() );
        applyDto.setLat( entity.getLat() );
        applyDto.setRemark( entity.getRemark() );
        applyDto.setApplyTime( entity.getApplyTime() );
        applyDto.setApprovedTime( entity.getApprovedTime() );
        applyDto.setAuditFailureTime( entity.getAuditFailureTime() );
        applyDto.setCreateTime( entity.getCreateTime() );
        applyDto.setUpdateTime( entity.getUpdateTime() );

        return applyDto;
    }

    @Override
    public List<StoreInfo> toEntity(List<ApplyDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<StoreInfo> list = new ArrayList<StoreInfo>( dtoList.size() );
        for ( ApplyDto applyDto : dtoList ) {
            list.add( toEntity( applyDto ) );
        }

        return list;
    }

    @Override
    public List<ApplyDto> toDto(List<StoreInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<ApplyDto> list = new ArrayList<ApplyDto>( entityList.size() );
        for ( StoreInfo storeInfo : entityList ) {
            list.add( toDto( storeInfo ) );
        }

        return list;
    }
}
