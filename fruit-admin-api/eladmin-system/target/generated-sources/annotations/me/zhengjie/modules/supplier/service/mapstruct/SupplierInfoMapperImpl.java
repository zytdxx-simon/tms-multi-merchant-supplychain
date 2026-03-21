package me.zhengjie.modules.supplier.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.supplier.domain.SupplierInfo;
import me.zhengjie.modules.supplier.service.dto.SupplierInfoDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-03-31T19:36:20+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_131 (Oracle Corporation)"
)
@Component
public class SupplierInfoMapperImpl implements SupplierInfoMapper {

    @Override
    public SupplierInfo toEntity(SupplierInfoDto dto) {
        if ( dto == null ) {
            return null;
        }

        SupplierInfo supplierInfo = new SupplierInfo();

        supplierInfo.setSupplierId( dto.getSupplierId() );
        supplierInfo.setSupplierCode( dto.getSupplierCode() );
        supplierInfo.setSupplierName( dto.getSupplierName() );
        supplierInfo.setSupplierAddress( dto.getSupplierAddress() );
        supplierInfo.setSupplierLinkman( dto.getSupplierLinkman() );
        supplierInfo.setSupplierLinkmobile( dto.getSupplierLinkmobile() );
        supplierInfo.setSupplierType( dto.getSupplierType() );
        supplierInfo.setSupplierFullname( dto.getSupplierFullname() );

        return supplierInfo;
    }

    @Override
    public SupplierInfoDto toDto(SupplierInfo entity) {
        if ( entity == null ) {
            return null;
        }

        SupplierInfoDto supplierInfoDto = new SupplierInfoDto();

        supplierInfoDto.setSupplierId( entity.getSupplierId() );
        supplierInfoDto.setSupplierCode( entity.getSupplierCode() );
        supplierInfoDto.setSupplierName( entity.getSupplierName() );
        supplierInfoDto.setSupplierAddress( entity.getSupplierAddress() );
        supplierInfoDto.setSupplierLinkman( entity.getSupplierLinkman() );
        supplierInfoDto.setSupplierLinkmobile( entity.getSupplierLinkmobile() );
        supplierInfoDto.setSupplierType( entity.getSupplierType() );
        supplierInfoDto.setSupplierFullname( entity.getSupplierFullname() );

        return supplierInfoDto;
    }

    @Override
    public List<SupplierInfo> toEntity(List<SupplierInfoDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<SupplierInfo> list = new ArrayList<SupplierInfo>( dtoList.size() );
        for ( SupplierInfoDto supplierInfoDto : dtoList ) {
            list.add( toEntity( supplierInfoDto ) );
        }

        return list;
    }

    @Override
    public List<SupplierInfoDto> toDto(List<SupplierInfo> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<SupplierInfoDto> list = new ArrayList<SupplierInfoDto>( entityList.size() );
        for ( SupplierInfo supplierInfo : entityList ) {
            list.add( toDto( supplierInfo ) );
        }

        return list;
    }
}
