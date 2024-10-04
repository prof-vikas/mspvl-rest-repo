package com.sipl.mspvl.dao.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sipl.mspvl.dao.entities.OfflineTransaction;

public interface OfflineTransactionRepository extends JpaRepository<OfflineTransaction, Long>{

}
