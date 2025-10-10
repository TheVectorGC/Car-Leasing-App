package ru.bell.carleasing.repository.jdbc;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.bell.carleasing.model.entity.ClientEntity;
import ru.bell.carleasing.repository.ClientRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
@RequiredArgsConstructor
public class JdbcClientRepository implements ClientRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String FIND_BY_CLIENT_ID = "SELECT client_id, full_name, passport_number, phone_number FROM clients WHERE client_id = ?";
    private static final String FIND_BY_FULL_NAME = "SELECT client_id, full_name, passport_number, phone_number FROM clients WHERE full_name = ?";
    private static final String FIND_BY_PASSPORT_NUMBER = "SELECT client_id, full_name, passport_number, phone_number FROM clients WHERE passport_number = ?";
    private static final String FIND_BY_FULL_NAME_AND_PASSPORT_NUMBER = "SELECT client_id, full_name, passport_number, phone_number FROM clients WHERE full_name = ? AND passport_number = ?";
    private static final String EXISTS_BY_PASSPORT_NUMBER = "SELECT COUNT(*) FROM clients WHERE passport_number = ?";
    private static final String EXISTS_BY_PHONE_NUMBER = "SELECT COUNT(*) FROM clients WHERE phone_number = ?";
    private static final String FIND_ALL = "SELECT client_id, full_name, passport_number, phone_number FROM clients";
    private static final String INSERT_CLIENT = "INSERT INTO clients (client_id, full_name, passport_number, phone_number) VALUES (?, ?, ?, ?)";

    private final ClientRowMapper rowMapper = new ClientRowMapper();

    @Override
    public Optional<ClientEntity> findByClientId(UUID clientId) {
        try {
            ClientEntity client = jdbcTemplate.queryForObject(FIND_BY_CLIENT_ID, rowMapper, clientId);
            return Optional.of(client);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<ClientEntity> findByFullName(String fullName) {
        return jdbcTemplate.query(FIND_BY_FULL_NAME, rowMapper, fullName);
    }

    @Override
    public Optional<ClientEntity> findByPassportNumber(String passportNumber) {
        try {
            ClientEntity client = jdbcTemplate.queryForObject(FIND_BY_PASSPORT_NUMBER, rowMapper, passportNumber);
            return Optional.of(client);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ClientEntity> findByFullNameAndPassportNumber(String fullName, String passportNumber) {
        try {
            ClientEntity client = jdbcTemplate.queryForObject(FIND_BY_FULL_NAME_AND_PASSPORT_NUMBER, rowMapper, fullName, passportNumber);
            return Optional.of(client);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByPassportNumber(String passportNumber) {
        Integer count = jdbcTemplate.queryForObject(EXISTS_BY_PASSPORT_NUMBER, Integer.class, passportNumber);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        Integer count = jdbcTemplate.queryForObject(EXISTS_BY_PHONE_NUMBER, Integer.class, phoneNumber);
        return count != null && count > 0;
    }

    @Override
    public List<ClientEntity> findAll() {
        return jdbcTemplate.query(FIND_ALL, rowMapper);
    }

    @Override
    public <S extends ClientEntity> S save(S entity) {
        if (entity.getClientId() == null) {
            entity.setClientId(UUID.randomUUID());
        }

        jdbcTemplate.update(INSERT_CLIENT,
            entity.getClientId(),
            entity.getFullName(),
            entity.getPassportNumber(),
            entity.getPhoneNumber()
        );
        return entity;
    }

    private static class ClientRowMapper implements RowMapper<ClientEntity> {
        @Override
        public ClientEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            return ClientEntity.builder()
                .clientId((UUID) rs.getObject("client_id"))
                .fullName(rs.getString("full_name"))
                .passportNumber(rs.getString("passport_number"))
                .phoneNumber(rs.getString("phone_number"))
                .build();
        }
    }
}