package org.example;

import org.example.object.Ball;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

public class BallCollisionSim extends JPanel implements ActionListener {
    static

    ArrayList<Ball> balls = new ArrayList<>();
    Timer timer;
    Random rand = new Random();


    public void createSliders(){
        JSlider speedSlider = new JSlider(0, 300, 150);
        speedSlider.setMajorTickSpacing(50);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        speedSlider.setForeground(Color.WHITE);

        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        frame.setLayout(new BorderLayout());
        frame.add(this, BorderLayout.CENTER);
        frame.add(speedSlider, BorderLayout.SOUTH);
    }

    public BallCollisionSim() {
        setBackground(Color.BLACK);

        // Create 10 random balls
        for (int i = 0; i < 10; i++) {
            double r = 15 + rand.nextDouble() * 20;
            balls.add(new Ball(
                r + rand.nextDouble() * (800 - 2*r),
                r + rand.nextDouble() * (600 - 2*r),
                (rand.nextDouble() - 0.5) * 300,
                (rand.nextDouble() - 0.5) * 300,
                r,
                new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256))
            ));
        }
        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Ball b : balls) {
            g.setColor(b.color);
            g.fillOval((int)(b.x - b.radius), (int)(b.y - b.radius),
                       (int)(2*b.radius), (int)(2*b.radius));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        double dt = 0.016;
        int w = getWidth(), h = getHeight();

        for (Ball b : balls) {
            b.x += b.xVelocity * dt;
            b.y += b.yVelocity * dt;

            // Wall collisions
            if (b.x - b.radius < 0 || b.x + b.radius > w) {
                b.xVelocity = -b.xVelocity;
                b.x = Math.max(b.radius, Math.min(w - b.radius, b.x));
            }
            if (b.y - b.radius < 0 || b.y + b.radius > h) {
                b.yVelocity = -b.yVelocity;
                b.y = Math.max(b.radius, Math.min(h - b.radius, b.y));
            }
        }

        // Ball-ball collisions (elastic)
        for (int i = 0; i < balls.size(); i++) {
            for (int j = i+1; j < balls.size(); j++) {
                Ball a = balls.get(i);
                Ball b = balls.get(j);
                double dx = b.x - a.x;
                double dy = b.y - a.y;
                double dist = Math.hypot(dx, dy);
                double minDist = a.radius + b.radius;

                if (dist < minDist) {
                    double nx = dx / dist;
                    double ny = dy / dist;

                    // Relative velocity along normal
                    double dvx = b.xVelocity - a.xVelocity;
                    double dvy = b.yVelocity - a.yVelocity;
                    double dvn = dvx * nx + dvy * ny;

                    // No collision if moving apart
                    if (dvn > 0) continue;

                    // Impulse (equal mass, elastic)
                    double impulse = 2 * dvn / 2; // divided by (1/m1 + 1/m2), masses = 1

                    a.xVelocity += impulse * nx;
                    a.yVelocity += impulse * ny;
                    b.xVelocity -= impulse * nx;
                    b.yVelocity -= impulse * ny;

                    // Separate overlapping balls
                    double overlap = minDist - dist;
                    a.x -= overlap * nx * 0.5;
                    a.y -= overlap * ny * 0.5;
                    b.x += overlap * nx * 0.5;
                    b.y += overlap * ny * 0.5;
                }
            }
        }
        repaint();
    }
    public static void main(String[] args) {
        JFrame frame = new JFrame("Ball Collision Simulation");
        BallCollisionSim sim = new BallCollisionSim();
        frame.add(sim);
        frame.setSize(1920, 1080);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

}