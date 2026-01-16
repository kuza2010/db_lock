package ru.adanil.dblock.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ContractRepository {


    private final JdbcTemplate jdbcTemplate;


    public List<Long> getContractIds() {
        // assume there is executed SQL with CTE's
        String sql = "SELECT c.id FROM contract c WHERE NOT EXISTS (SELECT * from processed_contract pc where pc.contract_id = c.id) ORDER BY c.id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("id"));
    }

    public List<Long> tryLock(List<Long> ids) {
        String sql = "SELECT id FROM contract WHERE id = ANY (?) FOR UPDATE SKIP LOCKED";

        return jdbcTemplate.query(
                sql,
                ps -> ps.setArray(1, ps.getConnection().createArrayOf("bigint", ids.toArray())),
                (rs, rowNum) -> rs.getLong("id")
        );
    }

}

