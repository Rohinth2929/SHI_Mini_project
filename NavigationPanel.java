/**
 * NavigationPanel - Visual representation of the autonomous navigation system
 * Displays the environment, obstacles, robot, and swarm particles
 */

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class NavigationPanel extends JPanel {
    private static final int GRID_SIZE = 20;
    private static final int CELL_SIZE = 25;
    
    private int[][] environment;
    private int startX, startY, endX, endY;
    private List<Particle> particles;
    private Robot robot;
    private boolean running = false;
    private boolean paused = false;
    private int simulationSpeed = 5;
    private String currentAlgorithm = "";
    
    // Constants
    private static final int EMPTY = 0;
    private static final int OBSTACLE = 1;
    private static final int START = 2;
    private static final int END = 3;
    private static final int PATH = 4;
    
    public NavigationPanel() {
        setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE, GRID_SIZE * CELL_SIZE));
        setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        setBackground(Color.WHITE);
        initializeEnvironment();
    }
    
    private void initializeEnvironment() {
        environment = new int[GRID_SIZE][GRID_SIZE];
        
        // Initialize with empty cells
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                environment[i][j] = EMPTY;
            }
        }
        
        // Set start and end points
        startX = 1;
        startY = 1;
        endX = GRID_SIZE - 2;
        endY = GRID_SIZE - 2;
        environment[startX][startY] = START;
        environment[endX][endY] = END;
        
        // Create some obstacles
        createObstacles();
        
        // Initialize robot at start
        robot = new Robot(startX, startY);
        
        // Initialize particles for swarm
        particles = new ArrayList<>();
    }
    
    private void createObstacles() {
        // Wall obstacles
        for (int i = 5; i < 10; i++) {
            environment[i][5] = OBSTACLE;
            environment[5][i] = OBSTACLE;
        }
        
        // Random obstacles in middle area
        Random rand = new Random(42); // Fixed seed for reproducibility
        for (int i = 0; i < 15; i++) {
            int x = rand.nextInt(GRID_SIZE - 2) + 1;
            int y = rand.nextInt(GRID_SIZE - 2) + 1;
            if (x != startX || y != startY) {
                if (x != endX || y != endY) {
                    environment[x][y] = OBSTACLE;
                }
            }
        }
        
        // Ensure path exists - clear a path from start to end
        int x = startX;
        int y = startY;
        while (x < endX) {
            environment[x][y] = EMPTY;
            x++;
        }
        while (y < endY) {
            environment[x][y] = EMPTY;
            y++;
        }
    }
    
    public void startNavigation(String algorithm, int speed) {
        currentAlgorithm = algorithm;
        simulationSpeed = speed;
        running = true;
        paused = false;
        
        // Initialize particles based on algorithm
        particles.clear();
        
        if (algorithm.contains("PSO")) {
            initializePSO();
        } else if (algorithm.contains("ACO")) {
            initializeACO();
        } else {
            initializeGA();
        }
        
        // Start simulation thread
        new Thread(() -> runSimulation()).start();
    }
    
    private void initializePSO() {
        // Initialize 30 particles
        for (int i = 0; i < 30; i++) {
            particles.add(new Particle(
                startX + Math.random() * 5,
                startY + Math.random() * 5
            ));
        }
    }
    
    private void initializeACO() {
        // Initialize ant particles
        for (int i = 0; i < 20; i++) {
            particles.add(new Particle(startX, startY));
        }
    }
    
    private void initializeGA() {
        // Initialize genetic algorithm particles
        for (int i = 0; i < 25; i++) {
            particles.add(new Particle(
                Math.random() * GRID_SIZE,
                Math.random() * GRID_SIZE
            ));
        }
    }
    
    private void runSimulation() {
        int iterations = 0;
        int maxIterations = 500;
        
        while (running && iterations < maxIterations && !isPathFound()) {
            if (paused) {
                try {
                    Thread.sleep(100);
                    continue;
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            // Update particles based on algorithm
            if (currentAlgorithm.contains("PSO")) {
                updatePSO();
            } else if (currentAlgorithm.contains("ACO")) {
                updateACO();
            } else {
                updateGA();
            }
            
            // Update robot position towards best particle
            updateRobot();
            
            iterations++;
            repaint();
            
            try {
                Thread.sleep(simulationSpeed * 50);
            } catch (InterruptedException e) {
                break;
            }
        }
        
        if (isPathFound()) {
            System.out.println("Path found in " + iterations + " iterations!");
        }
    }
    
    private void updatePSO() {
        double[] globalBest = getGlobalBest();
        
        for (Particle p : particles) {
            // Update velocity
            double vx = p.vx + 
                0.5 * Math.random() * (p.personalBestX - p.x) +
                0.5 * Math.random() * (globalBest[0] - p.x);
            double vy = p.vy + 
                0.5 * Math.random() * (p.personalBestY - p.y) +
                0.5 * Math.random() * (globalBest[1] - p.y);
            
            p.vx = vx;
            p.vy = vy;
            
            // Update position
            double newX = p.x + p.vx;
            double newY = p.y + p.vy;
            
            // Keep within bounds and avoid obstacles
            newX = Math.max(0, Math.min(GRID_SIZE - 1, newX));
            newY = Math.max(0, Math.min(GRID_SIZE - 1, newY));
            
            int ix = (int) newX;
            int iy = (int) newY;
            
            if (!isObstacle(ix, iy)) {
                p.x = newX;
                p.y = newY;
                
                // Update personal best
                double dist = distance(p.x, p.y, endX, endY);
                double pBestDist = distance(p.personalBestX, p.personalBestY, endX, endY);
                if (dist < pBestDist) {
                    p.personalBestX = newX;
                    p.personalBestY = newY;
                }
            }
        }
    }
    
    private void updateACO() {
        // Simplified Ant Colony Optimization
        for (Particle p : particles) {
            // Move towards goal with some randomness
            double dx = endX - p.x;
            double dy = endY - p.y;
            
            // Normalize and add randomness
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len > 0) {
                dx = dx / len + (Math.random() - 0.5) * 0.5;
                dy = dy / len + (Math.random() - 0.5) * 0.5;
            }
            
            double newX = p.x + dx * 0.5;
            double newY = p.y + dy * 0.5;
            
            newX = Math.max(0, Math.min(GRID_SIZE - 1, newX));
            newY = Math.max(0, Math.min(GRID_SIZE - 1, newY));
            
            int ix = (int) newX;
            int iy = (int) newY;
            
            if (!isObstacle(ix, iy)) {
                p.x = newX;
                p.y = newY;
            }
        }
    }
    
    private void updateGA() {
        // Simplified Genetic Algorithm
        for (Particle p : particles) {
            // Mutation
            double mutation = (Math.random() - 0.5) * 0.5;
            double newX = p.x + mutation;
            double newY = p.y + mutation;
            
            newX = Math.max(0, Math.min(GRID_SIZE - 1, newX));
            newY = Math.max(0, Math.min(GRID_SIZE - 1, newY));
            
            int ix = (int) newX;
            int iy = (int) newY;
            
            if (!isObstacle(ix, iy)) {
                p.x = newX;
                p.y = newY;
            }
            
            // Update best position
            double dist = distance(p.x, p.y, endX, endY);
            double pBestDist = distance(p.personalBestX, p.personalBestY, endX, endY);
            if (dist < pBestDist) {
                p.personalBestX = newX;
                p.personalBestY = newY;
            }
        }
    }
    
    private double[] getGlobalBest() {
        double bestX = startX;
        double bestY = startY;
        double bestDist = Double.MAX_VALUE;
        
        for (Particle p : particles) {
            double dist = distance(p.x, p.y, endX, endY);
            if (dist < bestDist) {
                bestDist = dist;
                bestX = p.x;
                bestY = p.y;
            }
        }
        
        return new double[]{bestX, bestY};
    }
    
    private void updateRobot() {
        double[] target = getGlobalBest();
        
        // Move robot towards target
        double dx = target[0] - robot.x;
        double dy = target[1] - robot.y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        
        if (dist > 0.5) {
            robot.x += dx / dist * 0.3;
            robot.y += dy / dist * 0.3;
        } else {
            // Robot reached target, move towards end
            dx = endX - robot.x;
            dy = endY - robot.y;
            dist = Math.sqrt(dx * dx + dy * dy);
            
            if (dist > 0.5) {
                robot.x += dx / dist * 0.3;
                robot.y += dy / dist * 0.3;
            }
        }
        
        // Mark path
        int ix = (int) robot.x;
        int iy = (int) robot.y;
        if (ix >= 0 && ix < GRID_SIZE && iy >= 0 && iy < GRID_SIZE) {
            if (environment[ix][iy] != START && environment[ix][iy] != END) {
                environment[ix][iy] = PATH;
            }
        }
    }
    
    private boolean isPathFound() {
        return distance(robot.x, robot.y, endX, endY) < 1.5;
    }
    
    private boolean isObstacle(int x, int y) {
        if (x < 0 || x >= GRID_SIZE || y < 0 || y >= GRID_SIZE) return true;
        return environment[x][y] == OBSTACLE;
    }
    
    private double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }
    
    public void reset() {
        running = false;
        paused = false;
        initializeEnvironment();
        repaint();
    }
    
    public void togglePause() {
        paused = !paused;
    }
    
    public boolean isPaused() {
        return paused;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw grid
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int x = i * CELL_SIZE;
                int y = j * CELL_SIZE;
                
                // Draw cell background
                switch (environment[i][j]) {
                    case OBSTACLE:
                        g2d.setColor(new Color(80, 80, 80));
                        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                        break;
                    case START:
                        g2d.setColor(new Color(100, 200, 100));
                        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                        break;
                    case END:
                        g2d.setColor(new Color(200, 100, 100));
                        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                        break;
                    case PATH:
                        g2d.setColor(new Color(200, 230, 255));
                        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                        break;
                }
                
                // Draw grid lines
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }
        
        // Draw particles (swarm)
        for (Particle p : particles) {
            int px = (int) (p.x * CELL_SIZE + CELL_SIZE / 2);
            int py = (int) (p.y * CELL_SIZE + CELL_SIZE / 2);
            
            // Color based on distance to goal
            double dist = distance(p.x, p.y, endX, endY);
            int green = Math.min(255, (int) (255 - dist * 20));
            g2d.setColor(new Color(255, green, 0, 180));
            g2d.fillOval(px - 6, py - 6, 12, 12);
        }
        
        // Draw robot
        int rx = (int) (robot.x * CELL_SIZE + CELL_SIZE / 2);
        int ry = (int) (robot.y * CELL_SIZE + CELL_SIZE / 2);
        
        // Robot body
        g2d.setColor(new Color(50, 100, 200));
        g2d.fillOval(rx - 10, ry - 10, 20, 20);
        
        // Robot border
        g2d.setColor(new Color(20, 50, 150));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(rx - 10, ry - 10, 20, 20);
        
        // Draw labels
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.setColor(Color.BLACK);
        
        // Start label
        g2d.drawString("S", startX * CELL_SIZE + 9, startY * CELL_SIZE + 16);
        // End label
        g2d.drawString("E", endX * CELL_SIZE + 9, endY * CELL_SIZE + 16);
    }
    
    // Inner classes
    private class Robot {
        double x, y;
        
        public Robot(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
    
    private class Particle {
        double x, y;
        double vx, vy;
        double personalBestX, personalBestY;
        
        public Particle(double x, double y) {
            this.x = x;
            this.y = y;
            this.vx = Math.random() - 0.5;
            this.vy = Math.random() - 0.5;
            this.personalBestX = x;
            this.personalBestY = y;
        }
    }
}

