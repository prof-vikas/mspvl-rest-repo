package com.sipl.mspvl.dao.repositories;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.persistence.Tuple;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.Transaction;

public interface TransactionRespository extends CrudRepository<Transaction, Integer> {

	@Query(nativeQuery = true, value = "select top (?1) * from transaction_table tt join sun_simulator_master ss on tt.sun_sim_id=ss.ID where ss.module_line_id=?2 order by tt.creation_time desc")
	List<Transaction> getTopTransactionsFiltereByLineId(int transactionCount, int moduleLineId);

	@Query(nativeQuery = true, value = "select * from transaction_table tt join sun_simulator_master ss on tt.sun_sim_id=ss.ID where ss.module_line_id=?3  and tt.creation_time >= ?1 and tt.creation_time <= ?2 and tt.mode_of_transaction IN (?4)")
	List<Transaction> getTopTransactionsFiltereByDateRange(String fromDate, String toDate, int moduleLineId,
			Integer modeOftransection);

	@Query(nativeQuery = true, value = "select * from transaction_table tt where tt.creation_time >= ?1 and tt.creation_time <= ?2 ")
	List<Transaction> getAllTransactionsFiltereByDateRange(String fromDate, String toDate);

	@Query(nativeQuery = true, value = "select top(1)* from [dbo].[transaction_table] where barcode_id=?1 And is_reviewed = 0 And is_rejected= 1 and is_rfid_set=1  order by id desc")
	Transaction getRejectedTransactionWithRfidCheck(String barcode);

	@Query(nativeQuery = true, value = "select top(1)* from [dbo].[transaction_table] where barcode_id=?1 And is_reviewed = 0 And is_rejected= 1  order by id desc")
	Transaction getRejectedTransactionwithoutRfidCheck(String barcode);

	@Query(nativeQuery = true, value = "SELECT Distinct (SELECT COUNT(*) FROM [transaction_table] WHERE is_completed=1 and cast(creation_time as date) between ?1 and ?2) as TotalCompleted,(SELECT COUNT(*) from [transaction_table] WHERE is_rejected=1 and cast(creation_time as date) between ?1 and ?2) as TotalRejected  FROM  [transaction_table] ")
	Tuple getTotalCompletedAndRejectedTransaction(Date startDate, Date endDate);

//	@Query(nativeQuery = true, value = "select top(1) *  FROM [dbo].[transaction_table] t where t.[barcode_id]=?1 and t.[is_completed]=1 order by t.id desc")

	@Query(nativeQuery = true, value = "select top(1) *  FROM [dbo].[transaction_table] t where t.[barcode_id]=?1 and t.[is_completed]=1 AND t.[creation_time] >= DATEADD(MONTH, -6, GETDATE()) ORDER BY t.id DESC")
	Optional<Transaction> findPreviousTransactionBasedOnInputField(String moduleSerialNumber);

	@Query(nativeQuery = true, value = "select  *  FROM [dbo].[transaction_table] t where t.[barcode_id]=?1 order by t.id desc")
	List<Transaction> findAllPreviousTransactionBasedOnInputField(String barcodes);

	@Query("select  t  from Transaction t where t.barcode=?1 and t.isGradeUpdated=0")
	Optional<Transaction> findGradeUpdateTransactionBasedOnTransactionId(String moduleSerialNumber);

	@Query("select  t  from Transaction t where t.barcode=?1")
	List<Transaction> findAllGradeUpdateTransactionBasedOnBarcodeNo(String moduleSerialNumber);

//	@Query("select  t  from Transaction t where t.id=?1 and t.isCompleted=0")
	// change as per client request and for hang issue

	@Query(nativeQuery = true, value = "select TOP(1) * FROM [MSPVLDB].[dbo].[transaction_table] t where t.id=?1 and t.[is_completed]=0 AND t.[creation_time] >= DATEADD(MONTH, -6, GETDATE()) ORDER BY t.id DESC")
	Optional<Transaction> findByTransactionId(Integer transactionId);

	@Query("select  t  from Transaction t where t.id=?1 and t.isRejected=true")
	Optional<Transaction> findByRejectedTransactionId(Integer transactionId);

	@Query(nativeQuery = true, value = "select * from transaction_table tt where tt.creation_time >= ?1 and tt.creation_time <= ?2 and tt.mode_of_transaction IN (?3)")
	List<Transaction> getAllTransactionsFiltereByDateRangeWithMode(String fromDate, String toDate,
			Integer modeOftransection);

	@Query(nativeQuery = true, value = "select * from transaction_table ")
	List<Transaction> findAll(Specification<Transaction> spec);

	/*
	 * @Query("SELECT p from PreELModuleTransaction p where p.transactionDate between ?1 and ?2 and p.moduleLineMaster.id in (?3) and p.sideMaster.id in(?4) and p.shiftMaster.id in (?5) order by id DESC "
	 * ) List<Transaction> retrievePreElTransactionsBasedOnInputFields(LocalDate
	 * startDate, LocalDate endDate, List<Integer> lineId, List<Integer> lineSideId,
	 * List<Integer> shiftIds);
	 */
}
