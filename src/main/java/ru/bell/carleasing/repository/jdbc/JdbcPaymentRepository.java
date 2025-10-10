package ru.bell.carleasing.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.PaymentEntity;
import ru.bell.carleasing.model.entity.PaymentId;
import ru.bell.carleasing.model.enumeration.PaymentStatus;
import ru.bell.carleasing.repository.PaymentRepository;

@Repository
@RequiredArgsConstructor
public class JdbcPaymentRepository implements PaymentRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String FIND_BY_LEASING_CONTRACT_ID =
        "SELECT leasing_contract_id, payment_number, amount, status FROM payments WHERE leasing_contract_id = ? ORDER BY payment_number";

    private static final String INSERT_PAYMENT =
        "INSERT INTO payments (leasing_contract_id, payment_number, amount, status) VALUES (?, ?, ?, ?)";

    private static final String UPDATE_PAYMENT =
        "UPDATE payments SET amount = ?, status = ? WHERE leasing_contract_id = ? AND payment_number = ?";

    private final PaymentRowMapper rowMapper = new PaymentRowMapper();

    @Override
    public List<PaymentEntity> findByPaymentIdLeasingContractId(UUID leasingContractId) {
        return jdbcTemplate.query(FIND_BY_LEASING_CONTRACT_ID, rowMapper, leasingContractId);
    }

    @Override
    public <S extends PaymentEntity> S save(S entity) {
        boolean exists = checkIfPaymentExists(
            entity.getPaymentId().getLeasingContractId(),
            entity.getPaymentId().getPaymentNumber()
        );

        if (exists) {
            jdbcTemplate.update(UPDATE_PAYMENT,
                entity.getAmount(),
                entity.getStatus().name(),
                entity.getPaymentId().getLeasingContractId(),
                entity.getPaymentId().getPaymentNumber()
            );
        }
        else {
            jdbcTemplate.update(INSERT_PAYMENT,
                entity.getPaymentId().getLeasingContractId(),
                entity.getPaymentId().getPaymentNumber(),
                entity.getAmount(),
                entity.getStatus().name()
            );
        }

        return entity;
    }

    @Override
    public <S extends PaymentEntity> List<S> saveAll(Iterable<S> entities) {
        List<S> entityList = (List<S>) entities;

        jdbcTemplate.batchUpdate(INSERT_PAYMENT, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                PaymentEntity entity = entityList.get(i);
                ps.setObject(1, entity.getPaymentId().getLeasingContractId());
                ps.setInt(2, entity.getPaymentId().getPaymentNumber());
                ps.setBigDecimal(3, entity.getAmount());
                ps.setString(4, entity.getStatus().name());
            }

            @Override
            public int getBatchSize() {
                return entityList.size();
            }
        });

        return entityList;
    }

    private boolean checkIfPaymentExists(UUID leasingContractId, int paymentNumber) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM payments WHERE leasing_contract_id = ? AND payment_number = ?",
                Integer.class,
                leasingContractId,
                paymentNumber
            );
            return count != null && count > 0;
        }
        catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    private static class PaymentRowMapper implements RowMapper<PaymentEntity> {
        @Override
        public PaymentEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            PaymentId paymentId = new PaymentId(
                (UUID) rs.getObject("leasing_contract_id"),
                rs.getInt("payment_number")
            );

            return PaymentEntity.builder()
                .paymentId(paymentId)
                .amount(rs.getBigDecimal("amount"))
                .status(PaymentStatus.valueOf(rs.getString("status")))
                .build();
        }
    }
}
