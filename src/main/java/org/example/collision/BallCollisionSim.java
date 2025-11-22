package org.example.collision;

import org.example.object.Ball;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import static java.lang.Math.floor;

public class BallCollisionSim extends JPanel implements ActionListener {

    public static final double DAMP = -0.9;
    private static final int CELL_SIZE = 150;

    private int nextBallId = 0;
    private final ArrayList<Ball> balls = new ArrayList<>();
    private final HashMap<Long, ArrayList<Ball>> grid = new HashMap<>();

    private long lastFpsTime = System.nanoTime();
    private int frameCount = 0;
    private double currentFps = 0;

    private Timer timer;
    private Random rand = new Random();
    private JFrame frame;
    private JSlider gravitySlider;

    public BallCollisionSim(JFrame frame) {
        this.frame = frame;
        createSliders();
        setBackground(Color.BLACK);

        // Mouse: spawn 100 balls
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (int i = 0; i < 100; i++) {
                    addNewBallInRandomPlace();
                }
                requestFocusInWindow();
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (Character.toLowerCase(e.getKeyChar()) == 'w') {
                    addNewBallInRandomPlace();
                }
            }
        });

        setFocusable(true);

        timer = new Timer(16, this);
        timer.start();

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void spawnBalls() {
        if (notStarted()) return;

        balls.clear();
        for (int i = 0; i < 10; i++) {
            addNewBallInRandomPlace();
        }
    }

    private boolean notStarted() {
        return getWidth() < 100 || getHeight() < 100;
    }

    private void addNewBallInRandomPlace() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        for (int attempt = 0; attempt < 50; attempt++) {
            double r = 10 + rand.nextDouble() * 20;
            double x = r + rand.nextDouble() * (w - 2 * r);
            double y = r + rand.nextDouble() * (h - 2 * r);

            if (!overlapsExistingBall(x, y, r + 1)) {
                addNewBall(x, y, r);
                return;
            }
        }
    }

    private void addNewBall(double x, double y, double radius) {
        Ball b = new Ball(
                x, y,
                (rand.nextDouble() - 0.5) * 200,
                (rand.nextDouble() - 0.5) * 200,
                10,
                new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255)),
                radius
        );
        b.id = nextBallId++;
        balls.add(b);
    }

    private boolean overlapsExistingBall(double x, double y, double radius) {
        for (Ball b : balls) {
            double dx = b.x - x;
            double dy = b.y - y;
            double distSq = dx * dx + dy * dy;
            double minDist = radius + b.radius;
            if (distSq < minDist * minDist)
                return true;
        }
        return false;
    }

    private void createSliders() {
        gravitySlider = new JSlider(0, 300, 80);
        gravitySlider.setMajorTickSpacing(50);
        gravitySlider.setPaintTicks(true);
        gravitySlider.setPaintLabels(true);

        JButton clearButton = new JButton("Clear");
        clearButton.setFocusable(false);
        clearButton.addActionListener(e -> {
            balls.clear();
            nextBallId = 0;
            requestFocusInWindow();
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(gravitySlider, BorderLayout.CENTER);
        bottom.add(clearButton, BorderLayout.EAST);

        frame.setLayout(new BorderLayout());
        frame.add(this, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (balls.isEmpty()) spawnBalls();

        for (Ball b : balls) {
            g.setColor(b.color);
            g.fillOval(
                    (int) (b.x - b.radius),
                    (int) (b.y - b.radius),
                    (int) (2 * b.radius),
                    (int) (2 * b.radius)
            );
        }

        g.setColor(Color.GREEN);
        g.drawString("FPS: " + (int) currentFps + "  Balls: " + balls.size(), 10, 20);
    }


    /* -----------------------------------
     * UPDATE LOOP
     * ----------------------------------- */

    @Override
    public void actionPerformed(ActionEvent e) {
        // FPS counter
        frameCount++;
        long now = System.nanoTime();
        if (now - lastFpsTime >= 1_000_000_000L) {
            currentFps = frameCount;
            frameCount = 0;
            lastFpsTime = now;
        }

        double dt = 0.016;
        double gravity = gravitySlider.getValue() / 10.0;
        int w = getWidth(), h = getHeight();

        rebuildGrid();

        for (Ball b : balls) {
            wallCollision(b, w, h);
            eachBallCollision(b);

            if (!b.isAsleep) {

                // Apply gravity
                b.yVelocity += gravity;

                // Move
                b.x += b.xVelocity * dt;
                b.y += b.yVelocity * dt;

                // Collisions

            }

            // Check sleep
            double speed = Math.sqrt(b.xVelocity * b.xVelocity + b.yVelocity * b.yVelocity);

            if (speed < 0.5) {
                b.sleepCounter++;
                if (b.sleepCounter > 3) {
                    b.isAsleep = true;
                    b.xVelocity = 0;
                    b.yVelocity = 0;
                }
            } else {
                b.isAsleep = false;
                b.sleepCounter = 0;
            }
        }

        repaint();
    }

    /* -----------------------------------
     * GRID
     * ----------------------------------- */

    private long hash(int cx, int cy) {
        return (((long) cx) << 32) | (cy & 0xffffffffL);
    }

    private void rebuildGrid() {
        grid.clear();
        for (Ball b : balls) {
            int cx = (int) floor(b.x / CELL_SIZE);
            int cy = (int) floor(b.y / CELL_SIZE);
            grid.computeIfAbsent(hash(cx, cy), k -> new ArrayList<>()).add(b);
        }
    }

    private void eachBallCollision(Ball a) {
        int cx = (int) floor(a.x / CELL_SIZE);
        int cy = (int) floor(a.y / CELL_SIZE);

        int[] o = {-1, 0, 1};
        for (int ox : o) {
            for (int oy : o) {

                ArrayList<Ball> list = grid.get(hash(cx + ox, cy + oy));
                if (list == null) continue;

                for (Ball b : list) {
                    if (b == a) continue;
                    if (b.id <= a.id) continue;

                    double dx = b.x - a.x;
                    double dy = b.y - a.y;
                    double distSq = dx * dx + dy * dy;
                    double minDist = a.radius + b.radius;

                    if (distSq <= minDist * minDist) {
                        resolveCollision(a, b);
                    }
                }
            }
        }
    }


    private void resolveCollision(Ball a, Ball b) {

        a.isAsleep = false;
        b.isAsleep = false;

        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < 0.0001) dist = 0.0001;

        double nx = dx / dist;
        double ny = dy / dist;

        double tx = -ny;
        double ty = nx;

        double v1n = a.xVelocity * nx + a.yVelocity * ny;
        double v1t = a.xVelocity * tx + a.yVelocity * ty;

        double v2n = b.xVelocity * nx + b.yVelocity * ny;
        double v2t = b.xVelocity * tx + b.yVelocity * ty;

        double restitution = 0.8;

        double v1nAfter = v2n * restitution;
        double v2nAfter = v1n * restitution;

        a.xVelocity = v1nAfter * nx + v1t * tx;
        a.yVelocity = v1nAfter * ny + v1t * ty;

        b.xVelocity = v2nAfter * nx + v2t * tx;
        b.yVelocity = v2nAfter * ny + v2t * ty;

        // ===== NO JITTER FIX: strong & accurate separation =====
        double overlap = (a.radius + b.radius) - dist;
        if (overlap > 0) {

            double correction = overlap / 2.0;

            a.x -= correction * nx;
            a.y -= correction * ny;

            b.x += correction * nx;
            b.y += correction * ny;

            // kill micro-velocity that causes jitter
            if (overlap < 0.5) {
                a.xVelocity *= 0.5;
                a.yVelocity *= 0.5;
                b.xVelocity *= 0.5;
                b.yVelocity *= 0.5;
            }
        }
    }

       private void wallCollision(Ball b, int width, int height) {
        if (b.x - b.radius < 0) {
            b.x = b.radius;
            b.xVelocity *= DAMP;
        }
        if (b.x + b.radius > width) {
            b.x = width - b.radius;
            b.xVelocity *= DAMP;
        }
        if (b.y - b.radius < 0) {
            b.y = b.radius;
            b.yVelocity *= DAMP;
        }
        if (b.y + b.radius > height) {
            b.y = height - b.radius;
            b.yVelocity *= DAMP;
        }
    }
}
