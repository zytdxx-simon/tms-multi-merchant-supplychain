package me.zhengjie.modules.order.service.mapstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import me.zhengjie.modules.order.domain.TallySheet;
import me.zhengjie.modules.order.service.dto.TallySheetDto;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-04T16:36:13+0800",
    comments = "version: 1.3.1.Final, compiler: javac, environment: Java 1.8.0_171 (Oracle Corporation)"
)
@Component
public class TallySheetMapperImpl implements TallySheetMapper {

    @Override
    public TallySheet toEntity(TallySheetDto dto) {
        if ( dto == null ) {
            return null;
        }

        TallySheet tallySheet = new TallySheet();

        tallySheet.setTallySheetId( dto.getTallySheetId() );
        tallySheet.setTallySheetCode( dto.getTallySheetCode() );
        tallySheet.setMerchantInfoCode( dto.getMerchantInfoCode() );
        tallySheet.setStoreInfoCode( dto.getStoreInfoCode() );
        tallySheet.setStoreName( dto.getStoreName() );
        tallySheet.setStoreContactName( dto.getStoreContactName() );
        tallySheet.setStoreContactPhone( dto.getStoreContactPhone() );
        tallySheet.setDeliveryAddress( dto.getDeliveryAddress() );
        tallySheet.setDeliveryAddressLon( dto.getDeliveryAddressLon() );
        tallySheet.setDeliveryAddressLat( dto.getDeliveryAddressLat() );
        tallySheet.setDeliveryPhone( dto.getDeliveryPhone() );
        tallySheet.setDeliveryName( dto.getDeliveryName() );
        tallySheet.setPayType( dto.getPayType() );
        tallySheet.setForecastTotalAmount( dto.getForecastTotalAmount() );
        tallySheet.setForecastDiscountAmount( dto.getForecastDiscountAmount() );
        tallySheet.setForecastRealPayAmount( dto.getForecastRealPayAmount() );
        tallySheet.setActualTotalAmount( dto.getActualTotalAmount() );
        tallySheet.setActualDiscountAmount( dto.getActualDiscountAmount() );
        tallySheet.setActualRealPayAmount( dto.getActualRealPayAmount() );
        tallySheet.setNeedFreightAmount( dto.getNeedFreightAmount() );
        tallySheet.setRefundFreightAmount( dto.getRefundFreightAmount() );
        tallySheet.setActualFreightAmount( dto.getActualFreightAmount() );
        tallySheet.setExt( dto.getExt() );
        tallySheet.setRemark( dto.getRemark() );
        tallySheet.setRemarkImg( dto.getRemarkImg() );
        tallySheet.setStatus( dto.getStatus() );
        tallySheet.setCheckTime( dto.getCheckTime() );
        tallySheet.setDeliveryTime( dto.getDeliveryTime() );
        tallySheet.setCompleteTime( dto.getCompleteTime() );
        tallySheet.setCreateTime( dto.getCreateTime() );
        tallySheet.setUpdateTime( dto.getUpdateTime() );
        tallySheet.setCityCode( dto.getCityCode() );
        tallySheet.setDeliverMemo( dto.getDeliverMemo() );

        return tallySheet;
    }

    @Override
    public TallySheetDto toDto(TallySheet entity) {
        if ( entity == null ) {
            return null;
        }

        TallySheetDto tallySheetDto = new TallySheetDto();

        tallySheetDto.setTallySheetId( entity.getTallySheetId() );
        tallySheetDto.setTallySheetCode( entity.getTallySheetCode() );
        tallySheetDto.setMerchantInfoCode( entity.getMerchantInfoCode() );
        tallySheetDto.setStoreInfoCode( entity.getStoreInfoCode() );
        tallySheetDto.setStoreName( entity.getStoreName() );
        tallySheetDto.setStoreContactName( entity.getStoreContactName() );
        tallySheetDto.setStoreContactPhone( entity.getStoreContactPhone() );
        tallySheetDto.setDeliveryAddress( entity.getDeliveryAddress() );
        tallySheetDto.setDeliveryAddressLon( entity.getDeliveryAddressLon() );
        tallySheetDto.setDeliveryAddressLat( entity.getDeliveryAddressLat() );
        tallySheetDto.setDeliveryPhone( entity.getDeliveryPhone() );
        tallySheetDto.setDeliveryName( entity.getDeliveryName() );
        tallySheetDto.setPayType( entity.getPayType() );
        tallySheetDto.setForecastTotalAmount( entity.getForecastTotalAmount() );
        tallySheetDto.setForecastDiscountAmount( entity.getForecastDiscountAmount() );
        tallySheetDto.setForecastRealPayAmount( entity.getForecastRealPayAmount() );
        tallySheetDto.setActualTotalAmount( entity.getActualTotalAmount() );
        tallySheetDto.setActualDiscountAmount( entity.getActualDiscountAmount() );
        tallySheetDto.setActualRealPayAmount( entity.getActualRealPayAmount() );
        tallySheetDto.setNeedFreightAmount( entity.getNeedFreightAmount() );
        tallySheetDto.setRefundFreightAmount( entity.getRefundFreightAmount() );
        tallySheetDto.setActualFreightAmount( entity.getActualFreightAmount() );
        tallySheetDto.setExt( entity.getExt() );
        tallySheetDto.setRemark( entity.getRemark() );
        tallySheetDto.setRemarkImg( entity.getRemarkImg() );
        tallySheetDto.setStatus( entity.getStatus() );
        tallySheetDto.setCheckTime( entity.getCheckTime() );
        tallySheetDto.setDeliveryTime( entity.getDeliveryTime() );
        tallySheetDto.setCompleteTime( entity.getCompleteTime() );
        tallySheetDto.setCreateTime( entity.getCreateTime() );
        tallySheetDto.setUpdateTime( entity.getUpdateTime() );
        tallySheetDto.setCityCode( entity.getCityCode() );
        tallySheetDto.setDeliverMemo( entity.getDeliverMemo() );

        return tallySheetDto;
    }

    @Override
    public List<TallySheet> toEntity(List<TallySheetDto> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<TallySheet> list = new ArrayList<TallySheet>( dtoList.size() );
        for ( TallySheetDto tallySheetDto : dtoList ) {
            list.add( toEntity( tallySheetDto ) );
        }

        return list;
    }

    @Override
    public List<TallySheetDto> toDto(List<TallySheet> entityList) {
        if ( entityList == null ) {
            return null;
        }

        List<TallySheetDto> list = new ArrayList<TallySheetDto>( entityList.size() );
        for ( TallySheet tallySheet : entityList ) {
            list.add( toDto( tallySheet ) );
        }

        return list;
    }
}
