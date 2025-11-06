package org.astro.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.astro.db.DatabaseConnection;
import org.astro.model.Point;
import org.astro.validator.CanvasValidation;
import org.astro.validator.FormValidation;
import org.astro.validator.PointInArea;

import java.io.Serializable;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Named
@SessionScoped
public class PointBean implements Serializable {
    @Inject
    private DatabaseConnection dbConnection;

    @Inject
    private Validator validator;

    @Valid
    private Point currentPoint;

    private List<Point> pointHistory;
    private String sessionId;
    private Double canvasX;
    private Double canvasY;

    @PostConstruct
    public void init() {
        currentPoint = new Point();
        currentPoint.setR(1.0);
        pointHistory = new ArrayList<>();
        sessionId = FacesContext.getCurrentInstance().getExternalContext().getSessionId(false);
        loadPointsFromDatabase();
    }

    private void loadPointsFromDatabase() {
        pointHistory.clear();

        String sql = "SELECT id, x, y, r, hit, check_time, session_id FROM point_checks WHERE session_id = ? ORDER BY check_time DESC";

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
                point.setCheckTime(rs.getTimestamp("check_time"));
                point.setSessionId(rs.getString("session_id"));

                pointHistory.add(point);
            }

            System.out.println("Loaded " + pointHistory.size() + " points from database for session: " + sessionId);

        } catch (SQLException e) {
            System.err.println("Error loading points from database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void checkPoint() {
        System.out.println("checkPoint called with X=" + currentPoint.getX() +
                ", Y=" + currentPoint.getY() +
                ", R=" + currentPoint.getR());

        Set<ConstraintViolation<Point>> dataViolations = validator.validate(currentPoint, Default.class, FormValidation.class);
        if (!dataViolations.isEmpty()) {
            System.err.println("Data validation failed:");
            for (ConstraintViolation<Point> violation : dataViolations) {
                System.err.println("  - " + violation.getPropertyPath() + ": " + violation.getMessage());
            }
            return;
        }

        Set<ConstraintViolation<Point>> businessViolations = validator.validate(currentPoint, PointInArea.class);
        boolean hit = businessViolations.isEmpty();

        System.out.println("Point hit result: " + hit);
        currentPoint.setHit(hit);

        currentPoint.setSessionId(sessionId);
        currentPoint.setCheckTime(new Date());

        savePointToDatabase(currentPoint);

        Double savedR = currentPoint.getR();
        currentPoint = new Point();
        currentPoint.setR(savedR);
    }

    public void checkPointFromCanvas() {
        System.out.println("checkPointFromCanvas called with canvasX=" + canvasX +
                ", canvasY=" + canvasY +
                ", R=" + currentPoint.getR());

        if (canvasX == null || canvasY == null || currentPoint.getR() == null) {
            System.err.println("ERROR: Cannot check point from canvas - some values are null!");
            return;
        }

        Point point = new Point();
        point.setX(canvasX);
        point.setY(canvasY);
        point.setR(currentPoint.getR());

        Set<ConstraintViolation<Point>> dataViolations = validator.validate(point, Default.class, CanvasValidation.class);
        if (!dataViolations.isEmpty()) {
            System.err.println("Canvas data validation failed:");
            for (ConstraintViolation<Point> violation : dataViolations) {
                System.err.println("  - " + violation.getPropertyPath() + ": " + violation.getMessage());
            }
            return;
        }

        Set<ConstraintViolation<Point>> businessViolations = validator.validate(point, PointInArea.class);
        boolean hit = businessViolations.isEmpty();

        System.out.println("Canvas point hit result: " + hit);
        point.setHit(hit);

        point.setSessionId(sessionId);
        point.setCheckTime(new Date());

        savePointToDatabase(point);

        canvasX = null;
        canvasY = null;
    }

    private void savePointToDatabase(Point point) {
        String sql = "INSERT INTO point_checks (x, y, r, hit, check_time, session_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, point.getX());
            stmt.setDouble(2, point.getY());
            stmt.setDouble(3, point.getR());
            stmt.setBoolean(4, point.isHit());  // Используем геттер, который вычисляет hit
            stmt.setTimestamp(5, new Timestamp(point.getCheckTime().getTime()));
            stmt.setString(6, point.getSessionId());

            stmt.executeUpdate();
            loadPointsFromDatabase();
        } catch (SQLException e) {
            System.err.println("Error saving point: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void clearHistory() {
        String sql = "DELETE FROM point_checks WHERE session_id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sessionId);
            int deletedRows = stmt.executeUpdate();
            System.out.println("Deleted " + deletedRows + " rows from history");

            pointHistory.clear();
        } catch (SQLException e) {
            System.err.println("Error clearing history: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Point getCurrentPoint() {
        return currentPoint;
    }

    public void setCurrentPoint(Point currentPoint) {
        this.currentPoint = currentPoint;
    }

    public List<Point> getPointHistory() {
        return pointHistory;
    }

    public Double getCanvasX() {
        return canvasX;
    }

    public void setCanvasX(Double canvasX) {
        this.canvasX = canvasX;
    }

    public Double getCanvasY() {
        return canvasY;
    }

    public void setCanvasY(Double canvasY) {
        this.canvasY = canvasY;
    }
}