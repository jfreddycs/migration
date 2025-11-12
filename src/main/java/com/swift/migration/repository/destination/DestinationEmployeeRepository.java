package com.swift.migration.repository.destination;


import com.swift.migration.entity.destination.DestinationEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface DestinationEmployeeRepository extends JpaRepository<DestinationEmployee, Long> {

    @Query("SELECT COUNT(d) FROM DestinationEmployee d")
    long countAllEmployees();

    @Modifying
    @Transactional
    @Query("DELETE FROM DestinationEmployee")
    void deleteAllEmployees();

    List<DestinationEmployee> findByDepartmentId(Long departmentId);
}