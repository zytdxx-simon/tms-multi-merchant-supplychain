package me.zhengjie.modules.user.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.user.domain.UserInfo;
import me.zhengjie.modules.user.service.dto.UserInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class UserInfoMapperImpl implements UserInfoMapper {

    @Override
    public UserInfo toEntity(UserInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        UserInfo userInfo = new UserInfo();

        userInfo.setUserInfoId( dto.getUserInfoId() );
        userInfo.setUserInfoCode( dto.getUserInfoCode() );
        userInfo.setUsername( dto.getUsername() );
        userInfo.setNickname( dto.getNickname() );
        userInfo.setRealname( dto.getRealname() );
        userInfo.setAvatar( dto.getAvatar() );
        userInfo.setSex( dto.getSex() );
        userInfo.setPasswordHash( dto.getPasswordHash() );
        userInfo.setEmail( dto.getEmail() );
        userInfo.setPhone( dto.getPhone() );
        userInfo.setParentId( dto.getParentId() );
        userInfo.setStatus( dto.getStatus() );
        userInfo.setType( dto.getType() );
        userInfo.setCreateTime( dto.getCreateTime() );
        userInfo.setUpdateTime( dto.getUpdateTime() );
        userInfo.setLoginSalt( dto.getLoginSalt() );

        return userInfo;
    }

    @Override
    public UserInfoDto toDto(UserInfo entity) {
        if ( entity == null ) {
            return null;
        }

        UserInfoDto userInfoDto = new UserInfoDto();

        userInfoDto.setUserInfoId( entity.getUserInfoId() );
        userInfoDto.setUserInfoCode( entity.getUserInfoCode() );
        userInfoDto.setUsername( entity.getUsername() );
        userInfoDto.setNickname( entity.getNickname() );
        userInfoDto.setRealname( entity.getRealname() );
        userInfoDto.setAvatar( entity.getAvatar() );
        userInfoDto.setSex( entity.getSex() );
        userInfoDto.setPasswordHash( entity.getPasswordHash() );
        userInfoDto.setEmail( entity.getEmail() );
        userInfoDto.setPhone( entity.getPhone() );
        userInfoDto.setParentId( entity.getParentId() );
        userInfoDto.setStatus( entity.getStatus() );
        userInfoDto.setType( entity.getType() );
        userInfoDto.setCreateTime( entity.getCreateTime() );
        userInfoDto.setUpdateTime( entity.getUpdateTime() );
        userInfoDto.setLoginSalt( entity.getLoginSalt() );

        return userInfoDto;
    }

    @Override
    public List<UserInfo> toEntity(List<UserInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<UserInfo> list = new ArrayList<UserInfo>( dtoList.size() );
        for ( UserInfoDto userInfoDto : dtoList ) {
            list.add( toEntity( userInfoDto ) );
        }

        return list;
    }

    @Override
    public List<UserInfoDto> toDto(List<UserInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<UserInfoDto> list = new ArrayList<UserInfoDto>( entityList.size() );
        for ( UserInfo userInfo : entityList ) {
            list.add( toDto( userInfo ) );
        }

        return list;
    }
}
