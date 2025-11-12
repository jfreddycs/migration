package com.swift.migration.repository.source;


import com.swift.migration.entity.source.SourceEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SourceEmployeeRepository extends JpaRepository<SourceEmployee, Long> {

    @Query("SELECT e FROM SourceEmployee e ORDER BY e.employeeId")
    List<SourceEmployee> findAllOrderedById();

    @Query("SELECT COUNT(e) FROM SourceEmployee e")
    long countAllEmployees();

    List<SourceEmployee> findByDepartmentId(Long departmentId);
}