package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.TransactionReportMetadata;



public interface TransactionReportMetadataRepository extends CrudRepository<TransactionReportMetadata, Integer> {

	//@Query("select transactionReportMetadata from TransactionReportMetadata transactionReportMetadata where transactionReportMetadata.userId=?1 and transactionReportMetadata.status not in ?2 order by transactionReportMetadata.id desc")
	//Page<TransactionReportMetadata> findByUserId(Integer userId, List<Integer> status, Pageable page); 

}
