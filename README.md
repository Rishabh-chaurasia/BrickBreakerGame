# Brick Breaker Game (Enhanced)

**Brick Breaker Game** is a desktop arcade game built with **Java Swing** and **JDBC**. The game features multiple levels, engaging obstacles, animated graphics, and a secure login/signup system with persistent score tracking. Players can enjoy power-ups, extra lives, and increasing difficulty levels as they progress through the game.

---

## Features

- **Multiple Levels:** Progressive difficulty with unique obstacles.  
- **Power-Ups & Extra Lives:** Enhances gameplay experience.  
- **Animated Graphics:** Smooth animations for a visually appealing interface.  
- **Login/Signup System:** Secure authentication using JDBC.  
- **Leaderboard:** Track high scores and compare with other players.  

---

## Technologies Used

- **Programming Language:** Java  
- **GUI Framework:** Java Swing  
- **Database:** MySQL (via JDBC) for login and leaderboard functionality  

---

## Setup Instructions

1. **Install MySQL** and create a database for storing user accounts and scores.  
2. **Update database credentials** in the code if needed:  
```java
private static final String url = "jdbc:mysql://localhost:3306/brickbreaker";
private static final String user = "root";
private static final String password = "YourPassword";

3. **Compile and run the Java program:
javac BrickBreaker.java
java BrickBreaker

4. **Use the login/signup menu to start playing and track scores on the leaderboard.

Future Improvements
Add more challenging levels and unique brick types.

Implement additional power-ups and special effects.

Enhance GUI using JavaFX or integrate with a web-based frontend.

Author
Rishabh Chaurasia

GitHub: github.com/rishabh-chaurasia

LinkedIn: linkedin.com/in/rishabh-chaursia
