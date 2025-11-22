package org.example.object;

import java.awt.*;

public class Ball {

    public double x;
    public double y;
    public double xVelocity;
    public double yVelocity;
    public double radius;

    public double mass; // in kg
    public Color color;
    public int id;
    public boolean isAsleep;
    public int sleepCounter=0;

    public Ball(double x, double y, double xVelocity, double yVelocity, double radius, Color color,double mass) {
        this.x = x;
        this.y = y;
        this.xVelocity = xVelocity;
        this.yVelocity = yVelocity;

        this.radius = radius;
        this.color = color;
    }
}