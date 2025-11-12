package com.swift.migration.service;


import com.swift.migration.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataMigrationService implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataMigrationService.class);

    @Autowired
    private EmployeeMigrationService employeeMigrationService;

    @Autowired
    private DatabaseConfig databaseConfig;

    @Override
    public void run(String... args) throws Exception {
        if (!databaseConfig.isEnabled()) {
            logger.info("Data migration is disabled via configuration");
            return;
        }

        logger.info("Starting data migration process...");

        try {
            // Display counts before migration
            long sourceCount = employeeMigrationService.getSourceCount();
            long destinationCount = employeeMigrationService.getDestinationCount();

            logger.info("Source database has {} employees", sourceCount);
            logger.info("Destination database has {} employees", destinationCount);

            if (args.length > 0 && "incremental".equals(args[0])) {
                logger.info("Running incremental migration...");
                EmployeeMigrationService.MigrationResult result = employeeMigrationService.migrateEmployeesIncremental();
                logMigrationResult(result);
            } else if (args.length > 0 && "full".equals(args[0])) {
                logger.info("Running full migration...");
                EmployeeMigrationService.MigrationResult result = employeeMigrationService.migrateEmployees();
                logMigrationResult(result);
            } else if (args.length > 0 && "clear".equals(args[0])) {
                logger.info("Clearing destination table...");
                employeeMigrationService.clearDestination();
                logger.info("Destination table cleared");
            } else {
                logger.info("No specific migration type specified. Running full migration...");
                EmployeeMigrationService.MigrationResult result = employeeMigrationService.migrateEmployees();
                logMigrationResult(result);
            }

            // Display counts after migration
            destinationCount = employeeMigrationService.getDestinationCount();
            logger.info("Migration completed. Destination database now has {} employees", destinationCount);

        } catch (Exception e) {
            logger.error("Migration process failed", e);
        }
    }

    private void logMigrationResult(EmployeeMigrationService.MigrationResult result) {
        if (result.isSuccess()) {
            logger.info("Migration completed successfully:");
            logger.info("  Total records processed: {}", result.getTotalRecords());
            logger.info("  Records migrated: {}", result.getMigratedRecords());
            logger.info("  Execution time: {} ms", result.getExecutionTime());
        } else {
            logger.error("Migration failed: {}", result.getErrorMessage());
        }
    }
}