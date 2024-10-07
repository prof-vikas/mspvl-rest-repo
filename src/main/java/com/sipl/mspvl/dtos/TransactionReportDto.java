package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

import com.opencsv.bean.CsvBindByPosition;
import com.opencsv.bean.CsvDate;
import com.sipl.mspvl.dao.entities.SunSimulator;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionReportDto implements Serializable{
	private static final long serialVersionUID = 1L;
	
    @CsvBindByPosition(position = 0)
    private Integer id;
    
    @CsvBindByPosition(position = 1)
    private String moduleSerialNumber;
    
    @CsvDate(value = "yyyy-MM-dd")
	@CsvBindByPosition(position = 2)
	private LocalDateTime transactionDate;
	
    @CsvBindByPosition(position = 2)
    private String sunSimulatorName;
    
    @CsvBindByPosition(position = 3)
    private String electricalDefect;
    
    @CsvBindByPosition(position = 4)
    private String visualDefect;
    
    @CsvBindByPosition(position = 5)
    private String visualDefectLocation;
    
    @CsvBindByPosition(position = 6)
    private String elDefectLocation;
    
    @CsvBindByPosition(position = 7)
    private String remark2;
    
    @CsvBindByPosition(position = 8)
    private String irradiance;
    
    @CsvBindByPosition(position = 9)
    private String modTemp;
    
    @CsvBindByPosition(position = 10)
    private String ambientTemp;
    
    @CsvBindByPosition(position = 11)
    private String voltPMax;
    
    @CsvBindByPosition(position = 12)
    private String currentPMax;
    
    @CsvBindByPosition(position = 13)
    private String cellArea;
    
    @CsvBindByPosition(position = 14)
    private String cellEfficiency;
    
    @CsvBindByPosition(position = 15)
    private String grade;
    
    @CsvBindByPosition(position = 16)
    private String remark;
    
    @CsvBindByPosition(position = 17)
    private String pMax;
    
    @CsvBindByPosition(position = 18)
    private String isc;
    
    @CsvBindByPosition(position = 19)
    private String voc;
    
    @CsvBindByPosition(position = 20)
    private String classDescription;
    
    @CsvBindByPosition(position = 21)
    private String ff;
    
    @CsvBindByPosition(position = 22)
    private String rserie;
    
    @CsvBindByPosition(position = 23)
    private String rshunt;
    
    @CsvBindByPosition(position = 24)
    private String moduleEfficiency;
    
    @CsvBindByPosition(position = 25)
    private String classLabel;
    
    @CsvBindByPosition(position = 26)
    private String transactionTime;
    
    @CsvBindByPosition(position = 27)
    private String user;
    
    @CsvBindByPosition(position = 28)
    private Boolean isApprovedByAdmin;
    
    @CsvBindByPosition(position = 29)
    private Boolean isReviewed;
    
    @CsvBindByPosition(position = 30)
    private String reviewRemark;
    
    @CsvBindByPosition(position = 31)
    private Boolean isRejected;
    
    @CsvBindByPosition(position = 32)
    private String rejectionRemark;
    
    @CsvBindByPosition(position = 33)
    private String tMod1;
    
    @CsvBindByPosition(position = 34)
    private String tMod2;
    
    @CsvBindByPosition(position = 35)
    private String tObject;
    
    @CsvBindByPosition(position = 36)
    private String tMonCell;
    
    @CsvBindByPosition(position = 37)
    private String irrTarget;
    
    @CsvBindByPosition(position = 38)
    private String tTarget;
    
    @CsvBindByPosition(position = 39)
    private String lineName;
    
    @CsvBindByPosition(position = 40)
   	private String moduleLineMaster;
   	
   	@CsvBindByPosition(position = 41)
   	private String sideMaster;
   	
   	@CsvBindByPosition(position = 42)
   	private String shiftMaster;
   	
    @CsvBindByPosition(position = 43)
    private Integer modeOfTransaction;

    public String getModeOfTransaction() {
        if (modeOfTransaction == 1) {
            return "offline";
        } else if (modeOfTransaction == 2) {
            return "online";
        } else {
            return "unknown";
        }
    }

    // Setter for modeOfTransaction
    public void setModeOfTransaction(Integer modeOfTransaction) {
        this.modeOfTransaction = modeOfTransaction;
    }

    
    @CsvBindByPosition(position = 44)
	private LocalDateTime offlineGradingTime;
}
