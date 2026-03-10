/**
 * Low-Cost Safe Autonomous Navigation System Using Swarm Intelligence
 * Main Application Entry Point
 * 
 * A 3rd year engineering college project demonstrating autonomous robot
 * navigation using Particle Swarm Optimization (PSO) algorithm
 * 
 * @author Student Name
 * @version 1.0
 * @date 2024
 */

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Set look and feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Run application on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}

