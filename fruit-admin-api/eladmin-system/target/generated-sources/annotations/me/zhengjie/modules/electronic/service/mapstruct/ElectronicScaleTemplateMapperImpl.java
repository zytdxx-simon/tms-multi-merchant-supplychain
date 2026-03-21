package me.zhengjie.modules.electronic.service.mapstruct;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.electronic.domain.ElectronicScaleTemplate;
import me.zhengjie.modules.electronic.service.dto.ElectronicScaleTemplateDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class ElectronicScaleTemplateMapperImpl implements ElectronicScaleTemplateMapper {

    @Override
    public ElectronicScaleTemplate toEntity(ElectronicScaleTemplateDto dto) {
        if ( dto == null ) {
            return null;
        }

        ElectronicScaleTemplate electronicScaleTemplate = new ElectronicScaleTemplate();

        electronicScaleTemplate.setElectronicScaleTemplateId( dto.getElectronicScaleTemplateId() );
        electronicScaleTemplate.setElectronicScaleCode( dto.getElectronicScaleCode() );
        electronicScaleTemplate.setGoodsInfoId( dto.getGoodsInfoId() );
        electronicScaleTemplate.setGoodsInfoName( dto.getGoodsInfoName() );
        electronicScaleTemplate.setGoodsInfoPriceUnit( dto.getGoodsInfoPriceUnit() );
        electronicScaleTemplate.setGoodsInfoSalePrice( dto.getGoodsInfoSalePrice() );
        electronicScaleTemplate.setGoodsInfoType( dto.getGoodsInfoType() );
        electronicScaleTemplate.setStatus( dto.getStatus() );
        electronicScaleTemplate.setIsDelete( dto.getIsDelete() );
        electronicScaleTemplate.setCreateTime( dto.getCreateTime() );
        electronicScaleTemplate.setUpdateTime( dto.getUpdateTime() );

        return electronicScaleTemplate;
    }

    @Override
    public ElectronicScaleTemplateDto toDto(ElectronicScaleTemplate entity) {
        if ( entity == null ) {
            return null;
        }

        ElectronicScaleTemplateDto electronicScaleTemplateDto = new ElectronicScaleTemplateDto();

        electronicScaleTemplateDto.setElectronicScaleTemplateId( entity.getElectronicScaleTemplateId() );
        electronicScaleTemplateDto.setElectronicScaleCode( entity.getElectronicScaleCode() );
        electronicScaleTemplateDto.setGoodsInfoId( entity.getGoodsInfoId() );
        electronicScaleTemplateDto.setGoodsInfoName( entity.getGoodsInfoName() );
        electronicScaleTemplateDto.setGoodsInfoPriceUnit( entity.getGoodsInfoPriceUnit() );
        electronicScaleTemplateDto.setGoodsInfoSalePrice( entity.getGoodsInfoSalePrice() );
        electronicScaleTemplateDto.setGoodsInfoType( entity.getGoodsInfoType() );
        electronicScaleTemplateDto.setStatus( entity.getStatus() );
        electronicScaleTemplateDto.setIsDelete( entity.getIsDelete() );
        if ( entity.getCreateTime() != null ) {
            electronicScaleTemplateDto.setCreateTime( new Timestamp( entity.getCreateTime().getTime() ) );
        }
        if ( entity.getUpdateTime() != null ) {
            electronicScaleTemplateDto.setUpdateTime( new Timestamp( entity.getUpdateTime().getTime() ) );
        }

        return electronicScaleTemplateDto;
    }

    @Override
    public List<ElectronicScaleTemplate> toEntity(List<ElectronicScaleTemplateDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<ElectronicScaleTemplate> list = new ArrayList<ElectronicScaleTemplate>( dtoList.size() );
        for ( ElectronicScaleTemplateDto electronicScaleTemplateDto : dtoList ) {
            list.add( toEntity( electronicScaleTemplateDto ) );
        }

        return list;
    }

    @Override
    public List<ElectronicScaleTemplateDto> toDto(List<ElectronicScaleTemplate> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<ElectronicScaleTemplateDto> list = new ArrayList<ElectronicScaleTemplateDto>( entityList.size() );
        for ( ElectronicScaleTemplate electronicScaleTemplate : entityList ) {
            list.add( toDto( electronicScaleTemplate ) );
        }

        return list;
    }
}
