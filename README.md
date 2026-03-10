# Low-Cost Safe Autonomous Navigation System Using Swarm Intelligence

A professional 3rd year engineering college project demonstrating autonomous robot navigation using Particle Swarm Optimization (PSO), Ant Colony Optimization (ACO), and Genetic Algorithm (GA).

## Project Overview

This application simulates an autonomous robot navigating from a start point to an end point in a grid-based environment with obstacles, using swarm intelligence algorithms to find the optimal path.

## Features

- **Three Swarm Intelligence Algorithms:**
  - Particle Swarm Optimization (PSO)
  - Ant Colony Optimization (ACO)
  - Genetic Algorithm (GA)

- **Visual Simulation:**
  - Real-time animation of robot navigation
  - Visual representation of obstacles (gray)
  - Start point (green - S)
  - End point (red - E)
  - Path traced by robot (light blue)
  - Swarm particles visualization

- **Interactive Controls:**
  - Start/Reset/Pause navigation
  - Algorithm selection
  - Simulation speed control

## Requirements

- Java Development Kit (JDK) 8 or higher

## How to Run

### Option 1: Using the batch file
```
run.bat
```

### Option 2: Using Command Line
```bash
javac Main.java MainWindow.java NavigationPanel.java
java Main
```

## Project Structure

```
SHI_mini_project/
├── Main.java           # Main application entry point
├── MainWindow.java    # GUI window with controls
├── NavigationPanel.java # Simulation and visualization logic
├── README.md          # This file
└── run.bat           # Quick run script
```

## Algorithm Details

### Particle Swarm Optimization (PSO)
PSO is inspired by the social behavior of bird flocking. Each particle represents a potential solution and moves through the search space guided by its own best position and the global best position found by the swarm.

### Ant Colony Optimization (ACO)
ACO is inspired by the foraging behavior of ants. Artificial ants build solutions by moving on the grid and depositing pheromones on paths that lead to the goal.

### Genetic Algorithm (GA)
GA is inspired by natural selection. It uses operations like selection, crossover, and mutation to evolve solutions over generations.

## Technical Specifications

- Grid Size: 20x20 cells
- Cell Size: 25 pixels
- Default Particles: 30 (PSO), 20 (ACO), 25 (GA)
- Max Iterations: 500

## Author

Student Name
3rd Year Engineering Student
Year: 2024

## License

This project is for educational purposes.

