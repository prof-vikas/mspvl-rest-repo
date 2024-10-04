package com.sipl.mspvl.dao.repositories;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.Transaction;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class TransactionSpecification {

	@Autowired
	private EntityManager em;

	public List<Transaction> filterByDateRangeAndModuleLine(LocalDateTime fromDate, LocalDateTime toDate,
			int moduleLineId, Integer modeOftransection) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Transaction> cq = cb.createQuery(Transaction.class);
		Root<Transaction> root = cq.from(Transaction.class);
		List<Predicate> predicates = new ArrayList<>();

		predicates.add(cb.greaterThanOrEqualTo(root.get("creationTime"), fromDate));
		predicates.add(cb.lessThanOrEqualTo(root.get("creationTime"), toDate));

		if (modeOftransection > 0 && moduleLineId == 0) {
			predicates.add(cb.equal(root.get("modeOfTransaction"), modeOftransection));
		} else {

			if (moduleLineId > 0) {
				Join<Transaction, SunSimulator> sunSimJoin = root.join("sunSimulator", JoinType.INNER);
				predicates.add(cb.equal(sunSimJoin.get("moduleLine"), moduleLineId));
			}

			if (modeOftransection > 0) {
				predicates.add(cb.equal(root.get("modeOfTransaction"), modeOftransection));
			}
		}

		cq.where(cb.and(predicates.toArray(new Predicate[0])));
		TypedQuery<Transaction> query = em.createQuery(cq);
		List<Transaction> resultList = query.getResultList();
		log.info("Fetched {} results from the database", resultList.size());

		return resultList;
	}
}
