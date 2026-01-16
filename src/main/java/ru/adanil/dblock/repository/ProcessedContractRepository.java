package ru.adanil.dblock.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProcessedContractRepository {

    private final JdbcTemplate jdbcTemplate;


    public int insert(long contractId, String status) {
        String sql = """
            INSERT INTO processed_contract (contract_id, status)
            VALUES (?, ?)
        """;

        return jdbcTemplate.update(sql, contractId, status);
    }

}
