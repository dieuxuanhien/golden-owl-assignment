package com.Application.Gscore.seeder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final int STUDENT_COLUMN_COUNT = 11;
    private static final String INSERT_STUDENT_SQL =
            "INSERT INTO students (registration_number, math, literature, foreign_language, physics, "
                    + "chemistry, biology, history, geography, civic_education, foreign_language_code) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;
    private final Path seedFile;
    private final int batchSize;

    public DataSeeder(JdbcTemplate jdbcTemplate,
                      PlatformTransactionManager transactionManager,
                      @Value("${app.seed.file}") String seedFile,
                      @Value("${app.seed.batch-size:5000}") int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Seed batch size must be greater than zero");
        }

        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.seedFile = Path.of(seedFile);
        this.batchSize = batchSize;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (studentsAlreadyExist()) {
            log.info("students table already has data, skipping seed");
            return;
        }

        if (!Files.isReadable(seedFile)) {
            log.warn("Seed file {} not found, skipping seed", seedFile.toAbsolutePath());
            return;
        }

        log.info("Seeding students from {}", seedFile.toAbsolutePath());
        long startTime = System.currentTimeMillis();
        Long insertedRows = transactionTemplate.execute(status -> loadStudents());
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        log.info("Seeding finished: {} rows in {} s", insertedRows, elapsedSeconds);
    }

    private boolean studentsAlreadyExist() {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM students)",
                Boolean.class
        );
        return Boolean.TRUE.equals(exists);
    }

    private long loadStudents() {
        long insertedRows = 0;
        long skippedRows = 0;
        List<String[]> studentBatch = new ArrayList<>(batchSize);

        try (BufferedReader reader = Files.newBufferedReader(seedFile, StandardCharsets.UTF_8)) {
            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",", -1);
                if (!isValidStudent(columns)) {
                    skippedRows++;
                    continue;
                }

                studentBatch.add(columns);
                if (studentBatch.size() == batchSize) {
                    insertedRows += insertBatch(studentBatch);
                    studentBatch.clear();
                    logProgress(insertedRows);
                }
            }

            if (!studentBatch.isEmpty()) {
                insertedRows += insertBatch(studentBatch);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + seedFile, e);
        }

        if (skippedRows > 0) {
            log.warn("Skipped {} malformed lines", skippedRows);
        }

        return insertedRows;
    }

    private boolean isValidStudent(String[] columns) {
        return columns.length == STUDENT_COLUMN_COUNT && !columns[0].isBlank();
    }

    private void logProgress(long insertedRows) {
        if (insertedRows > 0 && insertedRows % 100_000 == 0) {
            log.info("... {} rows", insertedRows);
        }
    }

    private int insertBatch(List<String[]> students) {
        jdbcTemplate.batchUpdate(INSERT_STUDENT_SQL, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement statement, int rowIndex) throws SQLException {
                String[] columns = students.get(rowIndex);
                statement.setString(1, columns[0].trim());

                for (int columnIndex = 1; columnIndex <= 9; columnIndex++) {
                    setScore(statement, columnIndex + 1, columns[columnIndex]);
                }

                String languageCode = columns[10].trim();
                if (languageCode.isEmpty()) {
                    statement.setNull(11, Types.VARCHAR);
                } else {
                    statement.setString(11, languageCode);
                }
            }

            @Override
            public int getBatchSize() {
                return students.size();
            }
        });

        return students.size();
    }

    private static void setScore(PreparedStatement statement, int index, String score) throws SQLException {
        String value = score.trim();
        if (value.isEmpty()) {
            statement.setNull(index, Types.NUMERIC);
        } else {
            statement.setBigDecimal(index, new BigDecimal(value));
        }
    }
}