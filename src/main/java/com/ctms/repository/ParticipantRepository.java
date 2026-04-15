package com.ctms.repository;

import com.ctms.db.DataSourceFactory;
import com.ctms.model.Participant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParticipantRepository {

    private final DataSourceFactory dataSource;

    public ParticipantRepository(DataSourceFactory dataSource) {
        this.dataSource = dataSource;
    }

    public long insert(Participant p) throws SQLException {
        String sql = """
                INSERT INTO participant (trial_id, site_id, subject_code, enrollment_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.trialId());
            ps.setLong(2, p.siteId());
            ps.setString(3, p.subjectCode());
            ps.setObject(4, p.enrollmentDate());
            ps.setString(5, p.status());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated key for participant insert");
    }

    public List<Participant> findByTrialId(long trialId) throws SQLException {
        String sql = """
                SELECT id, trial_id, site_id, subject_code, enrollment_date, status
                FROM participant WHERE trial_id = ? ORDER BY id
                """;
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, trialId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Participant> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public Optional<Participant> findById(long id) throws SQLException {
        String sql = """
                SELECT id, trial_id, site_id, subject_code, enrollment_date, status
                FROM participant WHERE id = ?
                """;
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
        String sql = "UPDATE participant SET status = ? WHERE id = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate();
        }
    }

    private static Participant map(ResultSet rs) throws SQLException {
        LocalDate enrolled = rs.getObject("enrollment_date", LocalDate.class);
        return new Participant(
                rs.getLong("id"),
                rs.getLong("trial_id"),
                rs.getLong("site_id"),
                rs.getString("subject_code"),
                enrolled,
                rs.getString("status")
        );
    }
}
