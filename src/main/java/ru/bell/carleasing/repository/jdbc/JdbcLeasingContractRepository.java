package ru.bell.carleasing.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.CarEntity;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.model.entity.LeasingContractEntity;
import ru.bell.carleasing.model.enumeration.CarStatus;
import ru.bell.carleasing.model.enumeration.LeasingContractStatus;
import ru.bell.carleasing.repository.LeasingContractRepository;

@Repository
@RequiredArgsConstructor
public class JdbcLeasingContractRepository implements LeasingContractRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT =
        "SELECT lc.leasing_contract_id, lc.term_months, lc.initial_payment, lc.interest_rate, lc.status as contract_status, " +
            "c.client_id, c.full_name, c.passport_number, c.phone_number, " +
            "car.vin, car.brand, car.model, car.release_year, car.price, car.status as car_status " +
            "FROM leasing_contracts lc " +
            "JOIN clients c ON lc.client_id = c.client_id " +
            "JOIN cars car ON lc.car_vin = car.vin ";

    private static final String FIND_BY_LEASING_CONTRACT_ID = BASE_SELECT + "WHERE lc.leasing_contract_id = ?";
    private static final String FIND_BY_CLIENT_ID = BASE_SELECT + "WHERE lc.client_id = ?";
    private static final String FIND_BY_STATUS = BASE_SELECT + "WHERE lc.status = ?";
    private static final String INSERT_LEASING_CONTRACT =
        "INSERT INTO leasing_contracts (leasing_contract_id, client_id, car_vin, term_months, initial_payment, interest_rate, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_LEASING_CONTRACT =
        "UPDATE leasing_contracts SET client_id = ?, car_vin = ?, term_months = ?, initial_payment = ?, interest_rate = ?, status = ? " +
            "WHERE leasing_contract_id = ?";

    private final LeasingContractRowMapper rowMapper = new LeasingContractRowMapper();

    @Override
    public Optional<LeasingContractEntity> findByLeasingContractId(UUID leasingContractId) {
        try {
            LeasingContractEntity contract = jdbcTemplate.queryForObject(
                FIND_BY_LEASING_CONTRACT_ID, rowMapper, leasingContractId);
            return Optional.of(contract);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<LeasingContractEntity> findByClientClientId(UUID clientId) {
        return jdbcTemplate.query(FIND_BY_CLIENT_ID, rowMapper, clientId);
    }

    @Override
    public List<LeasingContractEntity> findByStatus(LeasingContractStatus leasingContractStatus) {
        return jdbcTemplate.query(FIND_BY_STATUS, rowMapper, leasingContractStatus.name());
    }

    @Override
    public <S extends LeasingContractEntity> S save(S entity) {
        if (entity.getLeasingContractId() == null) {
            entity.setLeasingContractId(UUID.randomUUID());
        }

        boolean exists = checkIfContractExists(entity.getLeasingContractId());

        if (exists) {
            jdbcTemplate.update(UPDATE_LEASING_CONTRACT,
                entity.getClient().getClientId(),
                entity.getCar().getVin(),
                entity.getTermMonths(),
                entity.getInitialPayment(),
                entity.getInterestRate(),
                entity.getStatus().name(),
                entity.getLeasingContractId()
            );
        }
        else {
            jdbcTemplate.update(INSERT_LEASING_CONTRACT,
                entity.getLeasingContractId(),
                entity.getClient().getClientId(),
                entity.getCar().getVin(),
                entity.getTermMonths(),
                entity.getInitialPayment(),
                entity.getInterestRate(),
                entity.getStatus().name()
            );
        }

        return entity;
    }

    private boolean checkIfContractExists(UUID leasingContractId) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM leasing_contracts WHERE leasing_contract_id = ?",
                Integer.class,
                leasingContractId
            );
            return count != null && count > 0;
        }
        catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    private static class LeasingContractRowMapper implements RowMapper<LeasingContractEntity> {
        @Override
        public LeasingContractEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            ClientEntity client = ClientEntity.builder()
                .clientId((UUID) rs.getObject("client_id"))
                .fullName(rs.getString("full_name"))
                .passportNumber(rs.getString("passport_number"))
                .phoneNumber(rs.getString("phone_number"))
                .build();

            CarEntity car = CarEntity.builder()
                .vin(rs.getString("vin"))
                .brand(rs.getString("brand"))
                .model(rs.getString("model"))
                .releaseYear(rs.getInt("release_year"))
                .price(rs.getBigDecimal("price"))
                .status(CarStatus.valueOf(rs.getString("car_status")))
                .build();

            return LeasingContractEntity.builder()
                .leasingContractId((UUID) rs.getObject("leasing_contract_id"))
                .client(client)
                .car(car)
                .termMonths(rs.getInt("term_months"))
                .initialPayment(rs.getBigDecimal("initial_payment"))
                .interestRate(rs.getDouble("interest_rate"))
                .status(LeasingContractStatus.valueOf(rs.getString("contract_status")))
                .build();
        }
    }
}
