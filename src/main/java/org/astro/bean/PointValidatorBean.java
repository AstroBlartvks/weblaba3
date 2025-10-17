package org.astro.bean;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.astro.model.Point;

import java.io.Serializable;

@Named
@ViewScoped
public class PointValidatorBean implements Serializable {
    @Inject
    private PointCheckBean pointCheckBean;

    private double x;
    private double y;
    private double r = 1.0;

    public void checkPoint() {
        System.out.println("checkPoint called with X=" + x + ", Y=" + y + ", R=" + r);
        boolean hit = isPointInArea(x, y, r);
        System.out.println("Point hit result: " + hit);
        Point point = new Point(x, y, r, hit, null, null);
        pointCheckBean.addPoint(point);
    }


    public boolean isPointInArea(double x, double y, double r) {
        if (x <= 0 && y >= 0) {
            return x * x + y * y <= (r * r);
        }

        if (x >= 0 && y <= 0) {
            return x <= r && y >= -r;
        }

        if (x <= 0 && y <= 0) {
            return x >= -r && y >= -x/2 + -r/2;
        }

        return false;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getR() {
        return r;
    }

    public void setR(double r) {
        this.r = r;
    }
}
