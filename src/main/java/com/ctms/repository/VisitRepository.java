package com.ctms.repository;

import com.ctms.db.DataSourceFactory;
import com.ctms.model.VisitSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VisitRepository {

    private final DataSourceFactory dataSource;

    public VisitRepository(DataSourceFactory dataSource) {
        this.dataSource = dataSource;
    }

    public long insert(VisitSchedule v) throws SQLException {
        String sql = """
                INSERT INTO visit_schedule (participant_id, visit_label, scheduled_date, completed_date, notes)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, v.participantId());
            ps.setString(2, v.visitLabel());
            ps.setObject(3, v.scheduledDate());
            ps.setObject(4, v.completedDate());
            ps.setString(5, v.notes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("No generated key for visit insert");
    }

    public List<VisitSchedule> findByParticipantId(long participantId) throws SQLException {
        String sql = """
                SELECT id, participant_id, visit_label, scheduled_date, completed_date, notes
                FROM visit_schedule WHERE participant_id = ? ORDER BY scheduled_date, id
                """;
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, participantId);
            try (ResultSet rs = ps.executeQuery()) {
                List<VisitSchedule> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public int markCompleted(long visitId, LocalDate completedDate) throws SQLException {
        String sql = "UPDATE visit_schedule SET completed_date = ? WHERE id = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, completedDate);
            ps.setLong(2, visitId);
            return ps.executeUpdate();
        }
    }

    private static VisitSchedule map(ResultSet rs) throws SQLException {
        return new VisitSchedule(
                rs.getLong("id"),
                rs.getLong("participant_id"),
                rs.getString("visit_label"),
                rs.getObject("scheduled_date", LocalDate.class),
                rs.getObject("completed_date", LocalDate.class),
                rs.getString("notes")
        );
    }
}
