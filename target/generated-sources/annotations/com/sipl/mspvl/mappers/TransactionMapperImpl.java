package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.ModuleLine;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.service.sp.model.DashboardTransaction;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionReportDto;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-10-04T10:02:47+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public List<TransactionDto> mapDashboardTransactionsToTransactionDtos(List<DashboardTransaction> dashboardTransactionDtos) {
        if ( dashboardTransactionDtos == null ) {
            return null;
        }

        List<TransactionDto> list = new ArrayList<TransactionDto>( dashboardTransactionDtos.size() );
        for ( DashboardTransaction dashboardTransaction : dashboardTransactionDtos ) {
            list.add( mapDashboardTransactionToTransactionDto( dashboardTransaction ) );
        }

        return list;
    }

    @Override
    public TransactionDto mapDashboardTransactionToTransactionDto(DashboardTransaction dashboardTransactionDto) {
        if ( dashboardTransactionDto == null ) {
            return null;
        }

        TransactionDto transactionDto = new TransactionDto();

        transactionDto.setModuleSerialNumber( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getBarcode() ) );
        transactionDto.setRemark( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getRemark1() ) );
        transactionDto.setTransactionTime( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getCreationTime() ) );
        transactionDto.setVisualDefectLocation( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getVisualDefectLocation() ) );
        transactionDto.setElDefectLocation( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getElDefectLocation() ) );
        transactionDto.setRemark2( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getRemark2() ) );
        transactionDto.setIrradiance( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getIrradiance() ) );
        transactionDto.setModTemp( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getModTemp() ) );
        transactionDto.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getAmbientTemp() ) );
        transactionDto.setVoltPMax( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getVoltPMax() ) );
        transactionDto.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getCurrentPMax() ) );
        transactionDto.setCellArea( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getCellArea() ) );
        transactionDto.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getCellEfficiency() ) );
        transactionDto.setPMax( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getPMax() ) );
        transactionDto.setIsc( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getIsc() ) );
        transactionDto.setVoc( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getVoc() ) );
        transactionDto.setClassDescription( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getClassDescription() ) );
        transactionDto.setFf( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getFf() ) );
        transactionDto.setRserie( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getRserie() ) );
        transactionDto.setRshunt( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getRshunt() ) );
        transactionDto.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getModuleEfficiency() ) );
        transactionDto.setClassLabel( TransactionMapper.getEmptyStringIfNull( dashboardTransactionDto.getClassLabel() ) );

        return transactionDto;
    }

    @Override
    public Transaction mapSunSimulatorModuleTransactionToTransaction(SunSimulatorModuleTransaction sunSimulatorModuleTransaction) {
        if ( sunSimulatorModuleTransaction == null ) {
            return null;
        }

        Transaction transaction = new Transaction();

        transaction.setSunSimPk( sunSimulatorModuleTransaction.getId() );
        transaction.setBarcode( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getBarcode() ) );
        transaction.setPMax( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getPMax() ) );
        transaction.setVoc( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getVoc() ) );
        transaction.setIsc( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getIsc() ) );
        transaction.setVoltPMax( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getVoltPMax() ) );
        transaction.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getCurrentPMax() ) );
        transaction.setFf( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getFf() ) );
        transaction.setRserie( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getRserie() ) );
        transaction.setRshunt( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getRshunt() ) );
        transaction.setIrradiance( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getIrradiance() ) );
        transaction.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getModuleEfficiency() ) );
        transaction.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getCellEfficiency() ) );
        transaction.setModTemp( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getModTemp() ) );
        transaction.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getAmbientTemp() ) );
        transaction.setCellArea( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getCellArea() ) );
        transaction.setClassDescription( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getClassDescription() ) );
        transaction.setClassLabel( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getClassLabel() ) );
        transaction.setCreationTime( sunSimulatorModuleTransaction.getCreationTime() );
        transaction.setTMod1( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getTMod1() ) );
        transaction.setTMod2( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getTMod2() ) );
        transaction.setTObject( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getTObject() ) );
        transaction.setTMonCell( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getTMonCell() ) );
        transaction.setIrrTarget( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getIrrTarget() ) );
        transaction.setTTarget( TransactionMapper.getEmptyStringIfNull( sunSimulatorModuleTransaction.getTTarget() ) );
        transaction.setOfflineGradingTime( sunSimulatorModuleTransaction.getOfflineGradingTime() );

        return transaction;
    }

    @Override
    public TransactionDto toTransactionDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionDto transactionDto = new TransactionDto();

        transactionDto.setElDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getElDefectLocation() ) );
        transactionDto.setRserie( TransactionMapper.getEmptyStringIfNull( transaction.getRserie() ) );
        transactionDto.setElectricalDefect( TransactionMapper.getElectricalDefectCode( transaction.getElectricalDefectCode() ) );
        String name = transactionSunSimulatorModuleLineName( transaction );
        if ( name != null ) {
            transactionDto.setLineName( TransactionMapper.getEmptyStringIfNull( name ) );
        }
        transactionDto.setRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRemark1() ) );
        transactionDto.setVisualDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getVisualDefectLocation() ) );
        transactionDto.setTransactionTime( TransactionMapper.getTransactionTimeInRequiredFormat( transaction.getCreationTime() ) );
        transactionDto.setGrade( TransactionMapper.getGrade( transaction.getGrade() ) );
        transactionDto.setModuleSerialNumber( TransactionMapper.getEmptyStringIfNull( transaction.getBarcode() ) );
        transactionDto.setRshunt( TransactionMapper.getEmptyStringIfNull( transaction.getRshunt() ) );
        String userId = transactionUserUserId( transaction );
        if ( userId != null ) {
            transactionDto.setUser( TransactionMapper.getEmptyStringIfNull( userId ) );
        }
        transactionDto.setVisualDefect( TransactionMapper.getVisualDefectCode( transaction.getVisualDefectCode() ) );
        String name1 = transactionSunSimulatorName( transaction );
        if ( name1 != null ) {
            transactionDto.setSunSimulatorName( TransactionMapper.getEmptyStringIfNull( name1 ) );
        }
        transactionDto.setId( transaction.getId() );
        transactionDto.setRemark2( TransactionMapper.getEmptyStringIfNull( transaction.getRemark2() ) );
        transactionDto.setIrradiance( TransactionMapper.getEmptyStringIfNull( transaction.getIrradiance() ) );
        transactionDto.setModTemp( TransactionMapper.getEmptyStringIfNull( transaction.getModTemp() ) );
        transactionDto.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( transaction.getAmbientTemp() ) );
        transactionDto.setVoltPMax( TransactionMapper.getEmptyStringIfNull( transaction.getVoltPMax() ) );
        transactionDto.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( transaction.getCurrentPMax() ) );
        transactionDto.setCellArea( TransactionMapper.getEmptyStringIfNull( transaction.getCellArea() ) );
        transactionDto.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getCellEfficiency() ) );
        transactionDto.setPMax( TransactionMapper.getEmptyStringIfNull( transaction.getPMax() ) );
        transactionDto.setIsc( TransactionMapper.getEmptyStringIfNull( transaction.getIsc() ) );
        transactionDto.setVoc( TransactionMapper.getEmptyStringIfNull( transaction.getVoc() ) );
        transactionDto.setClassDescription( TransactionMapper.getEmptyStringIfNull( transaction.getClassDescription() ) );
        transactionDto.setFf( TransactionMapper.getEmptyStringIfNull( transaction.getFf() ) );
        transactionDto.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getModuleEfficiency() ) );
        transactionDto.setClassLabel( TransactionMapper.getEmptyStringIfNull( transaction.getClassLabel() ) );
        transactionDto.setIsApprovedByAdmin( transaction.getIsApprovedByAdmin() );
        transactionDto.setIsReviewed( transaction.getIsReviewed() );
        transactionDto.setReviewRemark( TransactionMapper.getEmptyStringIfNull( transaction.getReviewRemark() ) );
        transactionDto.setIsRejected( transaction.getIsRejected() );
        transactionDto.setRejectionRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRejectionRemark() ) );
        transactionDto.setTMod1( TransactionMapper.getEmptyStringIfNull( transaction.getTMod1() ) );
        transactionDto.setTMod2( TransactionMapper.getEmptyStringIfNull( transaction.getTMod2() ) );
        transactionDto.setTObject( TransactionMapper.getEmptyStringIfNull( transaction.getTObject() ) );
        transactionDto.setTMonCell( TransactionMapper.getEmptyStringIfNull( transaction.getTMonCell() ) );
        transactionDto.setIrrTarget( TransactionMapper.getEmptyStringIfNull( transaction.getIrrTarget() ) );
        transactionDto.setTTarget( TransactionMapper.getEmptyStringIfNull( transaction.getTTarget() ) );
        transactionDto.setModeOfTransaction( transaction.getModeOfTransaction() );

        return transactionDto;
    }

    @Override
    public Transaction mapTransactioDtoToTransaction(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        Transaction transaction = new Transaction();

        transaction.setSunSimulator( transactionDtoToSunSimulator( transactionDto ) );
        transaction.setUser( transactionDtoToUser( transactionDto ) );
        transaction.setVisualDefectCode( transactionDtoToVisualDefectCode( transactionDto ) );
        transaction.setGrade( transactionDtoToGrade( transactionDto ) );
        transaction.setElectricalDefectCode( transactionDtoToElectricalDefectCode( transactionDto ) );
        if ( transactionDto.getTransactionTime() != null ) {
            transaction.setCreationTime( LocalDateTime.parse( transactionDto.getTransactionTime() ) );
        }
        transaction.setRemark1( TransactionMapper.getEmptyStringIfNull( transactionDto.getRemark() ) );
        transaction.setBarcode( TransactionMapper.getEmptyStringIfNull( transactionDto.getModuleSerialNumber() ) );
        transaction.setId( transactionDto.getId() );
        transaction.setPMax( TransactionMapper.getEmptyStringIfNull( transactionDto.getPMax() ) );
        transaction.setVoc( TransactionMapper.getEmptyStringIfNull( transactionDto.getVoc() ) );
        transaction.setIsc( TransactionMapper.getEmptyStringIfNull( transactionDto.getIsc() ) );
        transaction.setVoltPMax( TransactionMapper.getEmptyStringIfNull( transactionDto.getVoltPMax() ) );
        transaction.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( transactionDto.getCurrentPMax() ) );
        transaction.setFf( TransactionMapper.getEmptyStringIfNull( transactionDto.getFf() ) );
        transaction.setRserie( TransactionMapper.getEmptyStringIfNull( transactionDto.getRserie() ) );
        transaction.setRshunt( TransactionMapper.getEmptyStringIfNull( transactionDto.getRshunt() ) );
        transaction.setIrradiance( TransactionMapper.getEmptyStringIfNull( transactionDto.getIrradiance() ) );
        transaction.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( transactionDto.getModuleEfficiency() ) );
        transaction.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( transactionDto.getCellEfficiency() ) );
        transaction.setModTemp( TransactionMapper.getEmptyStringIfNull( transactionDto.getModTemp() ) );
        transaction.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( transactionDto.getAmbientTemp() ) );
        transaction.setCellArea( TransactionMapper.getEmptyStringIfNull( transactionDto.getCellArea() ) );
        transaction.setClassDescription( TransactionMapper.getEmptyStringIfNull( transactionDto.getClassDescription() ) );
        transaction.setClassLabel( TransactionMapper.getEmptyStringIfNull( transactionDto.getClassLabel() ) );
        transaction.setVisualDefectLocation( TransactionMapper.getEmptyStringIfNull( transactionDto.getVisualDefectLocation() ) );
        transaction.setElDefectLocation( TransactionMapper.getEmptyStringIfNull( transactionDto.getElDefectLocation() ) );
        transaction.setRemark2( TransactionMapper.getEmptyStringIfNull( transactionDto.getRemark2() ) );
        transaction.setIsRejected( transactionDto.getIsRejected() );
        transaction.setRejectionRemark( TransactionMapper.getEmptyStringIfNull( transactionDto.getRejectionRemark() ) );
        transaction.setIsReviewed( transactionDto.getIsReviewed() );
        transaction.setReviewRemark( TransactionMapper.getEmptyStringIfNull( transactionDto.getReviewRemark() ) );
        transaction.setIsApprovedByAdmin( transactionDto.getIsApprovedByAdmin() );
        transaction.setTMod1( TransactionMapper.getEmptyStringIfNull( transactionDto.getTMod1() ) );
        transaction.setTMod2( TransactionMapper.getEmptyStringIfNull( transactionDto.getTMod2() ) );
        transaction.setTObject( TransactionMapper.getEmptyStringIfNull( transactionDto.getTObject() ) );
        transaction.setTMonCell( TransactionMapper.getEmptyStringIfNull( transactionDto.getTMonCell() ) );
        transaction.setIrrTarget( TransactionMapper.getEmptyStringIfNull( transactionDto.getIrrTarget() ) );
        transaction.setTTarget( TransactionMapper.getEmptyStringIfNull( transactionDto.getTTarget() ) );
        transaction.setModeOfTransaction( transactionDto.getModeOfTransaction() );

        return transaction;
    }

    @Override
    public List<TransactionDto> toTransactionDtos(List<Transaction> transactions) {
        if ( transactions == null ) {
            return null;
        }

        List<TransactionDto> list = new ArrayList<TransactionDto>( transactions.size() );
        for ( Transaction transaction : transactions ) {
            list.add( toTransactionDto( transaction ) );
        }

        return list;
    }

    @Override
    public TransactionReportDto mapTransactionToTransactionReportDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionReportDto transactionReportDto = new TransactionReportDto();

        transactionReportDto.setElDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getElDefectLocation() ) );
        transactionReportDto.setRserie( TransactionMapper.getEmptyStringIfNull( transaction.getRserie() ) );
        transactionReportDto.setElectricalDefect( TransactionMapper.getElectricalDefectCode( transaction.getElectricalDefectCode() ) );
        String name = transactionSunSimulatorModuleLineName( transaction );
        if ( name != null ) {
            transactionReportDto.setLineName( TransactionMapper.getEmptyStringIfNull( name ) );
        }
        transactionReportDto.setRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRemark1() ) );
        transactionReportDto.setVisualDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getVisualDefectLocation() ) );
        transactionReportDto.setTransactionTime( TransactionMapper.getTransactionTimeInRequiredFormat( transaction.getCreationTime() ) );
        transactionReportDto.setGrade( TransactionMapper.getGrade( transaction.getGrade() ) );
        transactionReportDto.setModuleSerialNumber( TransactionMapper.getEmptyStringIfNull( transaction.getBarcode() ) );
        transactionReportDto.setRshunt( TransactionMapper.getEmptyStringIfNull( transaction.getRshunt() ) );
        String userId = transactionUserUserId( transaction );
        if ( userId != null ) {
            transactionReportDto.setUser( TransactionMapper.getEmptyStringIfNull( userId ) );
        }
        transactionReportDto.setVisualDefect( TransactionMapper.getVisualDefectCode( transaction.getVisualDefectCode() ) );
        String name1 = transactionSunSimulatorName( transaction );
        if ( name1 != null ) {
            transactionReportDto.setSunSimulatorName( TransactionMapper.getEmptyStringIfNull( name1 ) );
        }
        transactionReportDto.setId( transaction.getId() );
        transactionReportDto.setRemark2( TransactionMapper.getEmptyStringIfNull( transaction.getRemark2() ) );
        transactionReportDto.setIrradiance( TransactionMapper.getEmptyStringIfNull( transaction.getIrradiance() ) );
        transactionReportDto.setModTemp( TransactionMapper.getEmptyStringIfNull( transaction.getModTemp() ) );
        transactionReportDto.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( transaction.getAmbientTemp() ) );
        transactionReportDto.setVoltPMax( TransactionMapper.getEmptyStringIfNull( transaction.getVoltPMax() ) );
        transactionReportDto.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( transaction.getCurrentPMax() ) );
        transactionReportDto.setCellArea( TransactionMapper.getEmptyStringIfNull( transaction.getCellArea() ) );
        transactionReportDto.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getCellEfficiency() ) );
        transactionReportDto.setPMax( TransactionMapper.getEmptyStringIfNull( transaction.getPMax() ) );
        transactionReportDto.setIsc( TransactionMapper.getEmptyStringIfNull( transaction.getIsc() ) );
        transactionReportDto.setVoc( TransactionMapper.getEmptyStringIfNull( transaction.getVoc() ) );
        transactionReportDto.setClassDescription( TransactionMapper.getEmptyStringIfNull( transaction.getClassDescription() ) );
        transactionReportDto.setFf( TransactionMapper.getEmptyStringIfNull( transaction.getFf() ) );
        transactionReportDto.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getModuleEfficiency() ) );
        transactionReportDto.setClassLabel( TransactionMapper.getEmptyStringIfNull( transaction.getClassLabel() ) );
        transactionReportDto.setIsApprovedByAdmin( transaction.getIsApprovedByAdmin() );
        transactionReportDto.setIsReviewed( transaction.getIsReviewed() );
        transactionReportDto.setReviewRemark( TransactionMapper.getEmptyStringIfNull( transaction.getReviewRemark() ) );
        transactionReportDto.setIsRejected( transaction.getIsRejected() );
        transactionReportDto.setRejectionRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRejectionRemark() ) );
        transactionReportDto.setTMod1( TransactionMapper.getEmptyStringIfNull( transaction.getTMod1() ) );
        transactionReportDto.setTMod2( TransactionMapper.getEmptyStringIfNull( transaction.getTMod2() ) );
        transactionReportDto.setTObject( TransactionMapper.getEmptyStringIfNull( transaction.getTObject() ) );
        transactionReportDto.setTMonCell( TransactionMapper.getEmptyStringIfNull( transaction.getTMonCell() ) );
        transactionReportDto.setIrrTarget( TransactionMapper.getEmptyStringIfNull( transaction.getIrrTarget() ) );
        transactionReportDto.setTTarget( TransactionMapper.getEmptyStringIfNull( transaction.getTTarget() ) );
        transactionReportDto.setModeOfTransaction( transaction.getModeOfTransaction() );

        return transactionReportDto;
    }

    @Override
    public TransactionReportMetadataDto mapTransactionToTransactionReportMetaDataDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionReportMetadataDto transactionReportMetadataDto = new TransactionReportMetadataDto();

        transactionReportMetadataDto.setElDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getElDefectLocation() ) );
        transactionReportMetadataDto.setRserie( TransactionMapper.getEmptyStringIfNull( transaction.getRserie() ) );
        transactionReportMetadataDto.setElectricalDefect( TransactionMapper.getElectricalDefectCode( transaction.getElectricalDefectCode() ) );
        String name = transactionSunSimulatorModuleLineName( transaction );
        if ( name != null ) {
            transactionReportMetadataDto.setLineName( TransactionMapper.getEmptyStringIfNull( name ) );
        }
        transactionReportMetadataDto.setRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRemark1() ) );
        transactionReportMetadataDto.setVisualDefectLocation( TransactionMapper.getEmptyStringIfNull( transaction.getVisualDefectLocation() ) );
        transactionReportMetadataDto.setTransactionTime( TransactionMapper.getTransactionTimeInRequiredFormat( transaction.getCreationTime() ) );
        transactionReportMetadataDto.setGrade( TransactionMapper.getGrade( transaction.getGrade() ) );
        transactionReportMetadataDto.setModuleSerialNumber( TransactionMapper.getEmptyStringIfNull( transaction.getBarcode() ) );
        transactionReportMetadataDto.setRshunt( TransactionMapper.getEmptyStringIfNull( transaction.getRshunt() ) );
        String userId = transactionUserUserId( transaction );
        if ( userId != null ) {
            transactionReportMetadataDto.setUser( TransactionMapper.getEmptyStringIfNull( userId ) );
        }
        transactionReportMetadataDto.setVisualDefect( TransactionMapper.getVisualDefectCode( transaction.getVisualDefectCode() ) );
        String name1 = transactionSunSimulatorName( transaction );
        if ( name1 != null ) {
            transactionReportMetadataDto.setSunSimulatorName( TransactionMapper.getEmptyStringIfNull( name1 ) );
        }
        transactionReportMetadataDto.setId( transaction.getId() );
        transactionReportMetadataDto.setRemark2( TransactionMapper.getEmptyStringIfNull( transaction.getRemark2() ) );
        transactionReportMetadataDto.setIrradiance( TransactionMapper.getEmptyStringIfNull( transaction.getIrradiance() ) );
        transactionReportMetadataDto.setModTemp( TransactionMapper.getEmptyStringIfNull( transaction.getModTemp() ) );
        transactionReportMetadataDto.setAmbientTemp( TransactionMapper.getEmptyStringIfNull( transaction.getAmbientTemp() ) );
        transactionReportMetadataDto.setVoltPMax( TransactionMapper.getEmptyStringIfNull( transaction.getVoltPMax() ) );
        transactionReportMetadataDto.setCurrentPMax( TransactionMapper.getEmptyStringIfNull( transaction.getCurrentPMax() ) );
        transactionReportMetadataDto.setCellArea( TransactionMapper.getEmptyStringIfNull( transaction.getCellArea() ) );
        transactionReportMetadataDto.setCellEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getCellEfficiency() ) );
        transactionReportMetadataDto.setPMax( TransactionMapper.getEmptyStringIfNull( transaction.getPMax() ) );
        transactionReportMetadataDto.setIsc( TransactionMapper.getEmptyStringIfNull( transaction.getIsc() ) );
        transactionReportMetadataDto.setVoc( TransactionMapper.getEmptyStringIfNull( transaction.getVoc() ) );
        transactionReportMetadataDto.setClassDescription( TransactionMapper.getEmptyStringIfNull( transaction.getClassDescription() ) );
        transactionReportMetadataDto.setFf( TransactionMapper.getEmptyStringIfNull( transaction.getFf() ) );
        transactionReportMetadataDto.setModuleEfficiency( TransactionMapper.getEmptyStringIfNull( transaction.getModuleEfficiency() ) );
        transactionReportMetadataDto.setClassLabel( TransactionMapper.getEmptyStringIfNull( transaction.getClassLabel() ) );
        transactionReportMetadataDto.setIsApprovedByAdmin( transaction.getIsApprovedByAdmin() );
        transactionReportMetadataDto.setIsReviewed( transaction.getIsReviewed() );
        transactionReportMetadataDto.setReviewRemark( TransactionMapper.getEmptyStringIfNull( transaction.getReviewRemark() ) );
        transactionReportMetadataDto.setIsRejected( transaction.getIsRejected() );
        transactionReportMetadataDto.setRejectionRemark( TransactionMapper.getEmptyStringIfNull( transaction.getRejectionRemark() ) );
        transactionReportMetadataDto.setTMod1( TransactionMapper.getEmptyStringIfNull( transaction.getTMod1() ) );
        transactionReportMetadataDto.setTMod2( TransactionMapper.getEmptyStringIfNull( transaction.getTMod2() ) );
        transactionReportMetadataDto.setTObject( TransactionMapper.getEmptyStringIfNull( transaction.getTObject() ) );
        transactionReportMetadataDto.setTMonCell( TransactionMapper.getEmptyStringIfNull( transaction.getTMonCell() ) );
        transactionReportMetadataDto.setIrrTarget( TransactionMapper.getEmptyStringIfNull( transaction.getIrrTarget() ) );
        transactionReportMetadataDto.setTTarget( TransactionMapper.getEmptyStringIfNull( transaction.getTTarget() ) );
        transactionReportMetadataDto.setModeOfTransaction( transaction.getModeOfTransaction() );

        return transactionReportMetadataDto;
    }

    @Override
    public List<TransactionReportDto> mapTransactionsToTransactionReportDtos(List<Transaction> getGradeUpdateTransactions) {
        if ( getGradeUpdateTransactions == null ) {
            return null;
        }

        List<TransactionReportDto> list = new ArrayList<TransactionReportDto>( getGradeUpdateTransactions.size() );
        for ( Transaction transaction : getGradeUpdateTransactions ) {
            list.add( mapTransactionToTransactionReportDto( transaction ) );
        }

        return list;
    }

    @Override
    public Transaction mapSunSimulatorModuleTransactionToTransaction(String barcode) {
        if ( barcode == null ) {
            return null;
        }

        Transaction transaction = new Transaction();

        transaction.setBarcode( TransactionMapper.getEmptyStringIfNull( barcode ) );

        return transaction;
    }

    private String transactionSunSimulatorModuleLineName(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }
        SunSimulator sunSimulator = transaction.getSunSimulator();
        if ( sunSimulator == null ) {
            return null;
        }
        ModuleLine moduleLine = sunSimulator.getModuleLine();
        if ( moduleLine == null ) {
            return null;
        }
        String name = moduleLine.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private String transactionUserUserId(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }
        User user = transaction.getUser();
        if ( user == null ) {
            return null;
        }
        String userId = user.getUserId();
        if ( userId == null ) {
            return null;
        }
        return userId;
    }

    private String transactionSunSimulatorName(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }
        SunSimulator sunSimulator = transaction.getSunSimulator();
        if ( sunSimulator == null ) {
            return null;
        }
        String name = sunSimulator.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    protected SunSimulator transactionDtoToSunSimulator(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        SunSimulator sunSimulator = new SunSimulator();

        sunSimulator.setName( TransactionMapper.getEmptyStringIfNull( transactionDto.getSunSimulatorName() ) );

        return sunSimulator;
    }

    protected User transactionDtoToUser(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        User user = new User();

        user.setUserId( TransactionMapper.getEmptyStringIfNull( transactionDto.getUser() ) );

        return user;
    }

    protected VisualDefectCode transactionDtoToVisualDefectCode(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        VisualDefectCode visualDefectCode = new VisualDefectCode();

        visualDefectCode.setCode( TransactionMapper.getEmptyStringIfNull( transactionDto.getVisualDefect() ) );

        return visualDefectCode;
    }

    protected Grade transactionDtoToGrade(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        Grade grade = new Grade();

        grade.setName( TransactionMapper.getEmptyStringIfNull( transactionDto.getGrade() ) );

        return grade;
    }

    protected ElectricalDefectCode transactionDtoToElectricalDefectCode(TransactionDto transactionDto) {
        if ( transactionDto == null ) {
            return null;
        }

        ElectricalDefectCode electricalDefectCode = new ElectricalDefectCode();

        electricalDefectCode.setCode( TransactionMapper.getEmptyStringIfNull( transactionDto.getElectricalDefect() ) );

        return electricalDefectCode;
    }
}
