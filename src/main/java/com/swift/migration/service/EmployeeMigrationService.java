package com.swift.migration.service;


import com.swift.migration.entity.destination.DestinationEmployee;
import com.swift.migration.entity.source.SourceEmployee;
import com.swift.migration.repository.destination.DestinationEmployeeRepository;
import com.swift.migration.repository.source.SourceEmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeMigrationService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeMigrationService.class);

    @Autowired
    private SourceEmployeeRepository sourceEmployeeRepository;

    @Autowired
    private DestinationEmployeeRepository destinationEmployeeRepository;

    @Transactional
    public MigrationResult migrateEmployees() {
        logger.info("Starting employee migration...");

        long startTime = System.currentTimeMillis();
        MigrationResult result = new MigrationResult();

        try {
            // Get all employees from source
            List<SourceEmployee> sourceEmployees = sourceEmployeeRepository.findAllOrderedById();
            result.setTotalRecords(sourceEmployees.size());

            logger.info("Found {} employees to migrate", sourceEmployees.size());

            if (sourceEmployees.isEmpty()) {
                logger.warn("No employees found in source database");
                return result;
            }

            // Convert to destination entities
            List<DestinationEmployee> destinationEmployees = sourceEmployees.stream()
                    .map(this::convertToDestination)
                    .collect(Collectors.toList());

            // Save to destination in batches
            List<DestinationEmployee> savedEmployees = destinationEmployeeRepository.saveAll(destinationEmployees);
            result.setMigratedRecords(savedEmployees.size());

            long endTime = System.currentTimeMillis();
            result.setExecutionTime(endTime - startTime);

            logger.info("Successfully migrated {} employees in {} ms",
                    savedEmployees.size(), result.getExecutionTime());

        } catch (Exception e) {
            logger.error("Error during employee migration", e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    @Transactional
    public MigrationResult migrateEmployeesIncremental() {
        logger.info("Starting incremental employee migration...");

        long startTime = System.currentTimeMillis();
        MigrationResult result = new MigrationResult();

        try {
            // Find employees in source that don't exist in destination
            List<SourceEmployee> sourceEmployees = sourceEmployeeRepository.findAllOrderedById();
            List<Long> existingIds = destinationEmployeeRepository.findAll().stream()
                    .map(DestinationEmployee::getEmployeeId)
                    .collect(Collectors.toList());

            List<SourceEmployee> newEmployees = sourceEmployees.stream()
                    .filter(emp -> !existingIds.contains(emp.getEmployeeId()))
                    .collect(Collectors.toList());

            result.setTotalRecords(newEmployees.size());

            if (newEmployees.isEmpty()) {
                logger.info("No new employees to migrate");
                return result;
            }

            logger.info("Found {} new employees to migrate", newEmployees.size());

            // Convert and save new employees
            List<DestinationEmployee> destinationEmployees = newEmployees.stream()
                    .map(this::convertToDestination)
                    .collect(Collectors.toList());

            List<DestinationEmployee> savedEmployees = destinationEmployeeRepository.saveAll(destinationEmployees);
            result.setMigratedRecords(savedEmployees.size());

            long endTime = System.currentTimeMillis();
            result.setExecutionTime(endTime - startTime);

            logger.info("Successfully migrated {} new employees in {} ms",
                    savedEmployees.size(), result.getExecutionTime());

        } catch (Exception e) {
            logger.error("Error during incremental employee migration", e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    private DestinationEmployee convertToDestination(SourceEmployee source) {
        return new DestinationEmployee(
                source.getEmployeeId(),
                source.getFirstName(),
                source.getLastName(),
                source.getEmail(),
                source.getPhoneNumber(),
                source.getHireDate(),
                source.getJobId(),
                source.getSalary(),
                source.getCommissionPct(),
                source.getManagerId(),
                source.getDepartmentId()
        );
    }

    public long getSourceCount() {
        return sourceEmployeeRepository.countAllEmployees();
    }

    public long getDestinationCount() {
        return destinationEmployeeRepository.countAllEmployees();
    }

    @Transactional
    public void clearDestination() {
        logger.info("Clearing destination employee table");
        destinationEmployeeRepository.deleteAllEmployees();
    }

    public static class MigrationResult {
        private boolean success = true;
        private String errorMessage;
        private int totalRecords;
        private int migratedRecords;
        private long executionTime;

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public int getTotalRecords() { return totalRecords; }
        public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

        public int getMigratedRecords() { return migratedRecords; }
        public void setMigratedRecords(int migratedRecords) { this.migratedRecords = migratedRecords; }

        public long getExecutionTime() { return executionTime; }
        public void setExecutionTime(long executionTime) { this.executionTime = executionTime; }
    }
}
