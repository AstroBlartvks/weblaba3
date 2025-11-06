package org.astro.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.astro.validator.*;

import java.io.Serializable;
import java.util.Date;

@ValidPointArea(groups = {FormValidation.class, CanvasValidation.class})  // ✅ Валидация данных
@PointInArea(groups = {FormValidation.class, CanvasValidation.class})     // ✅ Бизнес-логика попадания
public class Point implements Serializable {
    private Long id;

    @NotNull(message = "Координата X обязательна")
    @ValidX(groups = FormValidation.class)
    @DecimalMin(value = "-5.0", message = "X должен быть >= -5", groups = CanvasValidation.class)
    @DecimalMax(value = "5.0", message = "X должен быть <= 5", groups = CanvasValidation.class)
    private Double x;

    @NotNull(message = "Координата Y обязательна")
    @DecimalMin(value = "-5.0", message = "Y должен быть >= -5")
    @DecimalMax(value = "5.0", message = "Y должен быть <= 5")
    private Double y;

    @NotNull(message = "Радиус R обязателен")
    @DecimalMin(value = "1.0", message = "R должен быть >= 1")
    @DecimalMax(value = "4.0", message = "R должен быть <= 4")
    private Double r;

    private boolean hit;
    private Date checkTime;
    private String sessionId;

    public Point() {
    }

    public Point(Double x, Double y, Double r, boolean hit, Date checkTime, String sessionId) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.checkTime = checkTime;
        this.sessionId = sessionId;
    }

    public boolean isHit() {
        if (x != null && y != null && r != null) {
            return PointInAreaValidator.isPointInArea(x, y, r);
        }
        return false;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
