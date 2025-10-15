
# Snake Game (Java Swing)

Author: Saurav (Fresher Graduate)

## About This Project

This is my  complete Java GUI project after graduation! I built a classic Snake game using Java and Swing to learn about graphics, event handling, and game logic. The project is structured for easy building and testing with Maven, and includes a simple JUnit test.

### Features
- Modern UI: gradient background, rounded snake, smooth movement
- Controls: Arrow keys to move, Enter to start, R to restart
- High score saved to your home folder
- Start and Game Over overlays
- Double-buffered rendering for smooth visuals
- Simple JUnit test for food placement and collision

### How to Run

**Requirements:** Java 17+ and Maven

1. Open a terminal in the project folder.
2. Build and run tests:
	```powershell
	mvn test
	```
3. Build the jar:
	```powershell
	mvn package
	```
4. Run the game:
	```powershell
	java -cp target/snake-game-1.0.0.jar App
	```

**Controls:**
- Arrow keys: Move the snake
- Enter: Start the game
- R: Restart after game over

**Notes:**
- Your high score is saved in a file called `.snake_highscore` in your home folder.
- If you don't use Maven, you can compile and run with:
	```powershell
	javac -d bin -sourcepath src src\main\java\App.java src\main\java\SnakeGame.java
	java -cp bin App
	```

## What I Learned
- Java Swing graphics and event handling
- Game loop and double buffering
- Key bindings for smooth input
- File I/O for saving high scores
- Writing and running JUnit tests
- Maven project structure

## Contact
If you have feedback or want to collaborate, reach out to me on GitHub!
## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).
