package com.ctms.repository;

import com.ctms.db.DataSourceFactory;
import com.ctms.model.Trial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TrialRepository {

    private final DataSourceFactory dataSource;

    public TrialRepository(DataSourceFactory dataSource) {
        this.dataSource = dataSource;
    }

    public long insert(Trial trial) throws SQLException {
        String sql = """
                INSERT INTO trial (protocol_number, title, phase, status, start_date, end_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, trial.protocolNumber());
            ps.setString(2, trial.title());
            ps.setString(3, trial.phase());
            ps.setString(4, trial.status());
            ps.setObject(5, trial.startDate());
            ps.setObject(6, trial.endDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated key for trial insert");
    }

    public List<Trial> findAll() throws SQLException {
        String sql = "SELECT id, protocol_number, title, phase, status, start_date, end_date FROM trial ORDER BY id";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Trial> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public Optional<Trial> findById(long id) throws SQLException {
        String sql = "SELECT id, protocol_number, title, phase, status, start_date, end_date FROM trial WHERE id = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int updateStatus(long id, String status) throws SQLException {
        String sql = "UPDATE trial SET status = ? WHERE id = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate();
        }
    }

    private static Trial map(ResultSet rs) throws SQLException {
        LocalDate start = rs.getObject("start_date", LocalDate.class);
        LocalDate end = rs.getObject("end_date", LocalDate.class);
        return new Trial(
                rs.getLong("id"),
                rs.getString("protocol_number"),
                rs.getString("title"),
                rs.getString("phase"),
                rs.getString("status"),
                start,
                end
        );
    }
}
