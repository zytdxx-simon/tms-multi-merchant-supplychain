package me.zhengjie.modules.merchant.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.merchant.domain.MerchantInfo;
import me.zhengjie.modules.merchant.service.dto.MerchantInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class MerchantInfoMapperImpl implements MerchantInfoMapper {

    @Override
    public MerchantInfo toEntity(MerchantInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        MerchantInfo merchantInfo = new MerchantInfo();

        merchantInfo.setMerchantInfoId( dto.getMerchantInfoId() );
        merchantInfo.setMerchantInfoCode( dto.getMerchantInfoCode() );
        merchantInfo.setUserInfoCode( dto.getUserInfoCode() );
        merchantInfo.setMerchantName( dto.getMerchantName() );
        merchantInfo.setMerchantPhone( dto.getMerchantPhone() );
        merchantInfo.setCreateTime( dto.getCreateTime() );
        merchantInfo.setUpdateTime( dto.getUpdateTime() );
        merchantInfo.setLoginAccount( dto.getLoginAccount() );

        return merchantInfo;
    }

    @Override
    public MerchantInfoDto toDto(MerchantInfo entity) {
        if ( entity == null ) {
            return null;
        }

        MerchantInfoDto merchantInfoDto = new MerchantInfoDto();

        merchantInfoDto.setMerchantInfoId( entity.getMerchantInfoId() );
        merchantInfoDto.setMerchantInfoCode( entity.getMerchantInfoCode() );
        merchantInfoDto.setUserInfoCode( entity.getUserInfoCode() );
        merchantInfoDto.setMerchantName( entity.getMerchantName() );
        merchantInfoDto.setMerchantPhone( entity.getMerchantPhone() );
        merchantInfoDto.setCreateTime( entity.getCreateTime() );
        merchantInfoDto.setUpdateTime( entity.getUpdateTime() );
        merchantInfoDto.setLoginAccount( entity.getLoginAccount() );

        return merchantInfoDto;
    }

    @Override
    public List<MerchantInfo> toEntity(List<MerchantInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<MerchantInfo> list = new ArrayList<MerchantInfo>( dtoList.size() );
        for ( MerchantInfoDto merchantInfoDto : dtoList ) {
            list.add( toEntity( merchantInfoDto ) );
        }

        return list;
    }

    @Override
    public List<MerchantInfoDto> toDto(List<MerchantInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<MerchantInfoDto> list = new ArrayList<MerchantInfoDto>( entityList.size() );
        for ( MerchantInfo merchantInfo : entityList ) {
            list.add( toDto( merchantInfo ) );
        }

        return list;
    }
}
