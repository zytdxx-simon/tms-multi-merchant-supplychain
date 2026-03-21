package me.zhengjie.modules.marketing.service.mapstruct;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.marketing.domain.Banner;
import me.zhengjie.modules.marketing.service.dto.BannerDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:21+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class BannerMapperImpl implements BannerMapper {

    @Override
    public Banner toEntity(BannerDto dto) {
        if ( dto == null ) {
            return null;
        }

        Banner banner = new Banner();

        banner.setBannerId( dto.getBannerId() );
        banner.setTitle( dto.getTitle() );
        banner.setType( dto.getType() );
        banner.setUrl( dto.getUrl() );
        banner.setGoodsInfoCode( dto.getGoodsInfoCode() );
        banner.setImg( dto.getImg() );
        banner.setCityCode( dto.getCityCode() );
        banner.setStatus( dto.getStatus() );
        banner.setCreateTime( dto.getCreateTime() );
        banner.setUpdateTime( dto.getUpdateTime() );

        return banner;
    }

    @Override
    public BannerDto toDto(Banner entity) {
        if ( entity == null ) {
            return null;
        }

        BannerDto bannerDto = new BannerDto();

        bannerDto.setBannerId( entity.getBannerId() );
        bannerDto.setTitle( entity.getTitle() );
        bannerDto.setType( entity.getType() );
        bannerDto.setUrl( entity.getUrl() );
        bannerDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        bannerDto.setImg( entity.getImg() );
        bannerDto.setCityCode( entity.getCityCode() );
        bannerDto.setStatus( entity.getStatus() );
        if ( entity.getCreateTime() != null ) {
            bannerDto.setCreateTime( new Timestamp( entity.getCreateTime().getTime() ) );
        }
        if ( entity.getUpdateTime() != null ) {
            bannerDto.setUpdateTime( new Timestamp( entity.getUpdateTime().getTime() ) );
        }

        return bannerDto;
    }

    @Override
    public List<Banner> toEntity(List<BannerDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<Banner> list = new ArrayList<Banner>( dtoList.size() );
        for ( BannerDto bannerDto : dtoList ) {
            list.add( toEntity( bannerDto ) );
        }

        return list;
    }

    @Override
    public List<BannerDto> toDto(List<Banner> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<BannerDto> list = new ArrayList<BannerDto>( entityList.size() );
        for ( Banner banner : entityList ) {
            list.add( toDto( banner ) );
        }

        return list;
    }
}
