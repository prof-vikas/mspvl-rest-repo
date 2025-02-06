package com.sipl.mspvl.dao.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.Grade;

@Repository
public interface GradeRespository extends JpaRepository<Grade, Long> {
	@Query("select g from Grade g where g.name=?1")
	Grade findGradeByName(String name);

//    @Query(nativeQuery = true, value = "select * from dbo.grade_master where active = 'true' order by grade")
//    List<Grade> findAll();

	@Query(nativeQuery = true, value = "SELECT * FROM dbo.grade_master WHERE active = 1 ORDER BY grade")
	List<Grade> findAll();

	@Query("select g from Grade g where g.id=?1 and g.active =true")
	Optional<Grade> findById(Integer gradeId);

	@Query("select g from Grade g where g.id=?1 and g.active =true")
	Optional<Grade> updateGrade(Integer gradeId);

	@Query("select g from Grade g where g.name='F'")
	Grade getFailedGradeName();

	@Query("select g from Grade g where g.id=?1 and g.active =true")
	Grade findByIdForSap(Integer grade);
}
