package org.astro.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.astro.db.DatabaseConnection;
import org.astro.model.Point;

import java.io.Serializable;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Named
@SessionScoped
public class PointCheckBean implements Serializable {
    @Inject
    private DatabaseConnection dbConnection;

    private List<Point> pointHistory;
    private String sessionId;

    @PostConstruct
    public void init() {
        pointHistory = new ArrayList<>();
        sessionId = FacesContext.getCurrentInstance().getExternalContext().getSession(false).toString();
        try {
            loadPointsFromDatabase();
        } catch (Exception e) {
            System.err.println("Database not available, starting with empty history: " + e.getMessage());
        }
    }

    private void loadPointsFromDatabase() {
        String sql = "SELECT id, x, y, r, hit, check_time FROM point_checks WHERE session_id = ? ORDER BY check_time DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sessionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Point point = new Point();
                point.setId(rs.getLong("id"));
                point.setX(rs.getDouble("x"));
                point.setY(rs.getDouble("y"));
                point.setR(rs.getDouble("r"));
                point.setHit(rs.getBoolean("hit"));
                point.setCheckTime(new Date(rs.getTimestamp("check_time").getTime()));
                point.setSessionId(sessionId);
                pointHistory.add(point);
            }
        } catch (SQLException e) {
            System.err.println("Error loading points from database: " + e.getMessage());
        }
    }

    public void addPoint(Point point) {
        point.setSessionId(sessionId);
        point.setCheckTime(new Date());

        String sql = "INSERT INTO point_checks (x, y, r, hit, check_time, session_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setDouble(1, point.getX());
            stmt.setDouble(2, point.getY());
            stmt.setDouble(3, point.getR());
            stmt.setBoolean(4, point.isHit());
            stmt.setTimestamp(5, new Timestamp(point.getCheckTime().getTime()));
            stmt.setString(6, point.getSessionId());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                point.setId(rs.getLong(1));
            }

            pointHistory.add(0, point);

        } catch (SQLException e) {
            System.err.println("Error saving point to database: " + e.getMessage());
        }
    }

    public List<Point> getPointHistory() {
        return pointHistory;
    }

    public void clearHistory() {
        String sql = "DELETE FROM point_checks WHERE session_id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sessionId);
            stmt.executeUpdate();
            pointHistory.clear();

        } catch (SQLException e) {
            System.err.println("Error clearing history: " + e.getMessage());
        }
    }
}
