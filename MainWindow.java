/**
 * Main Window - GUI for the Autonomous Navigation System
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainWindow extends JFrame {
    private NavigationPanel navPanel;
    private JButton startButton, resetButton, pauseButton;
    private JLabel statusLabel;
    private JComboBox<String> algorithmCombo;
    private JSlider speedSlider;
    
    public MainWindow() {
        setTitle("Low-Cost Safe Autonomous Navigation System Using Swarm Intelligence");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        layoutComponents();
    }
    
    private void initComponents() {
        navPanel = new NavigationPanel();
        
        startButton = new JButton("Start Navigation");
        resetButton = new JButton("Reset");
        pauseButton = new JButton("Pause");
        
        statusLabel = new JLabel("Ready - Click Start to Begin");
        
        algorithmCombo = new JComboBox<>(new String[]{
            "Particle Swarm Optimization (PSO)",
            "Ant Colony Optimization (ACO)",
            "Genetic Algorithm (GA)"
        });
        
        speedSlider = new JSlider(1, 10, 5);
        speedSlider.setMajorTickSpacing(3);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        
        // Button actions
        startButton.addActionListener(e -> startNavigation());
        resetButton.addActionListener(e -> resetNavigation());
        pauseButton.addActionListener(e -> pauseNavigation());
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top control panel
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Algorithm: "));
        topPanel.add(algorithmCombo);
        topPanel.add(startButton);
        topPanel.add(pauseButton);
        topPanel.add(resetButton);
        
        // Speed control
        JPanel speedPanel = new JPanel(new FlowLayout());
        speedPanel.add(new JLabel("Simulation Speed: "));
        speedPanel.add(speedSlider);
        
        // Status bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        
        // Center - Navigation visualization
        add(topPanel, BorderLayout.NORTH);
        add(navPanel, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(speedPanel, BorderLayout.NORTH);
        bottomPanel.add(statusPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void startNavigation() {
        String algorithm = (String) algorithmCombo.getSelectedItem();
        int speed = 11 - speedSlider.getValue(); // Invert so right = faster
        navPanel.startNavigation(algorithm, speed);
        statusLabel.setText("Navigation in progress...");
        startButton.setEnabled(false);
    }
    
    private void resetNavigation() {
        navPanel.reset();
        statusLabel.setText("Ready - Click Start to Begin");
        startButton.setEnabled(true);
    }
    
    private void pauseNavigation() {
        navPanel.togglePause();
        if (navPanel.isPaused()) {
            statusLabel.setText("Paused");
            pauseButton.setText("Resume");
        } else {
            statusLabel.setText("Navigation in progress...");
            pauseButton.setText("Pause");
        }
    }
}

