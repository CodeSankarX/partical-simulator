package org.example;

import org.example.collision.BallCollisionSim;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Ball Collision Simulation");
        BallCollisionSim sim = new BallCollisionSim(frame);
        frame.add(sim);
        frame.setSize(720, 1080);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}