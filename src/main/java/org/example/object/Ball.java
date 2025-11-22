package org.example.object;

import java.awt.*;

public class Ball {
    public double x;
    public double y;
    public double xVelocity;
    public double yVelocity;
    public double radius;
        public Color color;

        public Ball(double x, double y, double xVelocity, double yVelocity, double radius, Color color) {
            this.x = x; this.y = y;
            this.xVelocity = xVelocity; this.yVelocity = yVelocity;
            this.radius = radius;
            this.color = color;
        }
    }