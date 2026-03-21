package me.zhengjie.modules.driver.service.mapstruct;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.driver.domain.DriverInfo;
import me.zhengjie.modules.driver.service.dto.DriverInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class DriverInfoMapperImpl implements DriverInfoMapper {

    @Override
    public DriverInfo toEntity(DriverInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        DriverInfo driverInfo = new DriverInfo();

        driverInfo.setDriverInfoId( dto.getDriverInfoId() );
        driverInfo.setDriverInfoCode( dto.getDriverInfoCode() );
        driverInfo.setLoginAccount( dto.getLoginAccount() );
        driverInfo.setUserInfoCode( dto.getUserInfoCode() );
        driverInfo.setDriverName( dto.getDriverName() );
        driverInfo.setDriverPhone( dto.getDriverPhone() );
        driverInfo.setRemark( dto.getRemark() );
        driverInfo.setCreateTime( dto.getCreateTime() );
        driverInfo.setUpdateTime( dto.getUpdateTime() );

        return driverInfo;
    }

    @Override
    public DriverInfoDto toDto(DriverInfo entity) {
        if ( entity == null ) {
            return null;
        }

        DriverInfoDto driverInfoDto = new DriverInfoDto();

        driverInfoDto.setDriverInfoId( entity.getDriverInfoId() );
        driverInfoDto.setDriverInfoCode( entity.getDriverInfoCode() );
        driverInfoDto.setLoginAccount( entity.getLoginAccount() );
        driverInfoDto.setUserInfoCode( entity.getUserInfoCode() );
        driverInfoDto.setDriverName( entity.getDriverName() );
        driverInfoDto.setDriverPhone( entity.getDriverPhone() );
        driverInfoDto.setRemark( entity.getRemark() );
        if ( entity.getCreateTime() != null ) {
            driverInfoDto.setCreateTime( new Timestamp( entity.getCreateTime().getTime() ) );
        }
        if ( entity.getUpdateTime() != null ) {
            driverInfoDto.setUpdateTime( new Timestamp( entity.getUpdateTime().getTime() ) );
        }

        return driverInfoDto;
    }

    @Override
    public List<DriverInfo> toEntity(List<DriverInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<DriverInfo> list = new ArrayList<DriverInfo>( dtoList.size() );
        for ( DriverInfoDto driverInfoDto : dtoList ) {
            list.add( toEntity( driverInfoDto ) );
        }

        return list;
    }

    @Override
    public List<DriverInfoDto> toDto(List<DriverInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<DriverInfoDto> list = new ArrayList<DriverInfoDto>( entityList.size() );
        for ( DriverInfo driverInfo : entityList ) {
            list.add( toDto( driverInfo ) );
        }

        return list;
    }
}
