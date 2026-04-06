package me.zhengjie.modules.order.service.mapstruct;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.TallySheetOperationLog;
import me.zhengjie.modules.order.service.dto.TallySheetOperationLogDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class TallySheetOperationLogMapperImpl implements TallySheetOperationLogMapper {

    @Override
    public TallySheetOperationLog toEntity(TallySheetOperationLogDto dto) {
        if ( dto == null ) {
            return null;
        }

        TallySheetOperationLog tallySheetOperationLog = new TallySheetOperationLog();

        tallySheetOperationLog.setTallySheetOperationLogId( dto.getTallySheetOperationLogId() );
        tallySheetOperationLog.setGoodsInfoType( dto.getGoodsInfoType() );
        tallySheetOperationLog.setGoodsInfoCode( dto.getGoodsInfoCode() );
        tallySheetOperationLog.setOperationPersonName( dto.getOperationPersonName() );
        tallySheetOperationLog.setOperationPersonPhone( dto.getOperationPersonPhone() );
        tallySheetOperationLog.setAction( dto.getAction() );
        tallySheetOperationLog.setOperationContent( dto.getOperationContent() );
        tallySheetOperationLog.setCreateTime( dto.getCreateTime() );
        tallySheetOperationLog.setUpdateTime( dto.getUpdateTime() );
        tallySheetOperationLog.setTallySheetCode( dto.getTallySheetCode() );

        return tallySheetOperationLog;
    }

    @Override
    public TallySheetOperationLogDto toDto(TallySheetOperationLog entity) {
        if ( entity == null ) {
            return null;
        }

        TallySheetOperationLogDto tallySheetOperationLogDto = new TallySheetOperationLogDto();

        tallySheetOperationLogDto.setTallySheetOperationLogId( entity.getTallySheetOperationLogId() );
        tallySheetOperationLogDto.setGoodsInfoType( entity.getGoodsInfoType() );
        tallySheetOperationLogDto.setGoodsInfoCode( entity.getGoodsInfoCode() );
        tallySheetOperationLogDto.setOperationPersonName( entity.getOperationPersonName() );
        tallySheetOperationLogDto.setOperationPersonPhone( entity.getOperationPersonPhone() );
        tallySheetOperationLogDto.setAction( entity.getAction() );
        tallySheetOperationLogDto.setOperationContent( entity.getOperationContent() );
        if ( entity.getCreateTime() != null ) {
            tallySheetOperationLogDto.setCreateTime( new Timestamp( entity.getCreateTime().getTime() ) );
        }
        if ( entity.getUpdateTime() != null ) {
            tallySheetOperationLogDto.setUpdateTime( new Timestamp( entity.getUpdateTime().getTime() ) );
        }
        tallySheetOperationLogDto.setTallySheetCode( entity.getTallySheetCode() );

        return tallySheetOperationLogDto;
    }

    @Override
    public List<TallySheetOperationLog> toEntity(List<TallySheetOperationLogDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<TallySheetOperationLog> list = new ArrayList<TallySheetOperationLog>( dtoList.size() );
        for ( TallySheetOperationLogDto tallySheetOperationLogDto : dtoList ) {
            list.add( toEntity( tallySheetOperationLogDto ) );
        }

        return list;
    }

    @Override
    public List<TallySheetOperationLogDto> toDto(List<TallySheetOperationLog> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<TallySheetOperationLogDto> list = new ArrayList<TallySheetOperationLogDto>( entityList.size() );
        for ( TallySheetOperationLog tallySheetOperationLog : entityList ) {
            list.add( toDto( tallySheetOperationLog ) );
        }

        return list;
    }
}
