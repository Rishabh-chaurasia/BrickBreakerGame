package BrickBakerGame;

import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class BrickBreakerGame extends JFrame {
    private String username;
    private int highScore;
    private Connection con;

    public BrickBreakerGame(String username, int highScore, Connection con) {
        this.username = username;
        this.highScore = highScore;
        this.con = con;

        setTitle("Brick Breaker - Player: " + username);
        setBounds(100, 100, 700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GamePlay gamePlay = new GamePlay();
        add(gamePlay);
        setVisible(true);
        gamePlay.requestFocusInWindow();
    }

    class GamePlay extends JPanel implements KeyListener, ActionListener {
        private boolean play = false;
        private boolean paused = false;
        private int score = 0;
        private int totalBricks;
        private int level = 1;

        private javax.swing.Timer timer;  // FIXED: Fully qualified name
        private int delay = 8;

        private int playerX = 310;

        private List<Ball> balls = new ArrayList<>();
        private List<PowerUp> powerUps = new ArrayList<>();

        private MapGenerator map;

        public GamePlay() {
            startLevel(level);
            addKeyListener(this);
            setFocusable(true);
            setFocusTraversalKeysEnabled(false);
            timer = new javax.swing.Timer(delay, this); // FIXED
            timer.start();
        }

        private void startLevel(int level) {
            map = new MapGenerator(level + 2, 7);
            totalBricks = (level + 2) * 7;
            balls.clear();
            balls.add(new Ball(120, 350, -1, -2));
            powerUps.clear();
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);

            g.setColor(Color.black);
            g.fillRect(1, 1, 692, 592);

            map.draw((Graphics2D) g);

            g.setColor(Color.white);
            g.fillRect(0, 0, 3, 592);
            g.fillRect(0, 0, 692, 3);
            g.fillRect(691, 0, 3, 592);

            g.setColor(Color.white);
            g.setFont(new Font("serif", Font.BOLD, 20));
            g.drawString("Score: " + score, 500, 30);
            g.drawString("High Score: " + highScore, 500, 55);
            g.drawString("Level: " + level, 50, 30);

            g.setColor(Color.green);
            g.fillRect(playerX, 550, 100, 8);

            for (Ball ball : balls) {
                g.setColor(Color.yellow);
                g.fillOval(ball.x, ball.y, 20, 20);
            }

            for (PowerUp p : powerUps) {
                g.setColor(Color.cyan);
                g.fillRect(p.x, p.y, 20, 20);
            }

            if (!play) {
                g.setColor(Color.red);
                g.setFont(new Font("serif", Font.BOLD, 30));
                g.drawString("Game Over! Score: " + score, 190, 300);
                g.setFont(new Font("serif", Font.BOLD, 20));
                g.drawString("Press Enter to Restart", 230, 350);
            }

            if (paused) {
                g.setColor(Color.orange);
                g.setFont(new Font("serif", Font.BOLD, 30));
                g.drawString("PAUSED", 270, 250);
            }

            g.dispose();
        }

        private void saveHighScore() {
            try {
                PreparedStatement ps = con.prepareStatement("UPDATE users SET highscore=? WHERE username=?");
                ps.setInt(1, highScore);
                ps.setString(2, username);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("Failed to save high score: " + e.getMessage());
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (play && !paused) {
                Iterator<PowerUp> powerUpIterator = powerUps.iterator();
                while (powerUpIterator.hasNext()) {
                    PowerUp p = powerUpIterator.next();
                    p.y += 2;
                    if (new Rectangle(p.x, p.y, 20, 20).intersects(new Rectangle(playerX, 550, 100, 8))) {
                        balls.add(new Ball(p.x, p.y, -2, -2));
                        powerUpIterator.remove();
                    }
                }

                Iterator<Ball> ballIterator = balls.iterator();
                while (ballIterator.hasNext()) {
                    Ball ball = ballIterator.next();
                    if (ball.y > 570) {
                        ballIterator.remove();
                        continue;
                    }
                    if (new Rectangle(ball.x, ball.y, 20, 20).intersects(new Rectangle(playerX, 550, 100, 8))) {
                        ball.dy = -ball.dy;
                    }

                    outer:
                    for (int i = 0; i < map.map.length; i++) {
                        for (int j = 0; j < map.map[0].length; j++) {
                            if (map.map[i][j] > 0) {
                                int brickX = j * map.brickWidth + 80;
                                int brickY = i * map.brickHeight + 50;
                                int brickWidth = map.brickWidth;
                                int brickHeight = map.brickHeight;

                                Rectangle brickRect = new Rectangle(brickX, brickY, brickWidth, brickHeight);
                                Rectangle ballRect = new Rectangle(ball.x, ball.y, 20, 20);

                                if (ballRect.intersects(brickRect)) {
                                    map.setBrickValue(0, i, j);
                                    totalBricks--;
                                    score += 5;
                                    if (new Random().nextInt(5) == 0) {
                                        powerUps.add(new PowerUp(brickX + brickWidth / 2, brickY));
                                    }
                                    if (ball.x + 19 <= brickRect.x || ball.x + 1 >= brickRect.x + brickRect.width) {
                                        ball.dx = -ball.dx;
                                    } else {
                                        ball.dy = -ball.dy;
                                    }
                                    break outer;
                                }
                            }
                        }
                    }

                    ball.x += ball.dx;
                    ball.y += ball.dy;

                    if (ball.x < 0 || ball.x > 670) ball.dx = -ball.dx;
                    if (ball.y < 0) ball.dy = -ball.dy;
                }

                if (totalBricks == 0) {
                    level++;
                    startLevel(level);
                }

                if (balls.isEmpty()) {
                    play = false;
                    if (score > highScore) {
                        highScore = score;
                        saveHighScore();
                    }
                }

                repaint();
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                playerX = Math.min(playerX + 20, 600);
                play = true;
            }

            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                playerX = Math.max(playerX - 20, 10);
                play = true;
            }

            if (e.getKeyCode() == KeyEvent.VK_ENTER && !play) {
                level = 1;
                score = 0;
                playerX = 310;
                startLevel(level);
                play = true;
            }

            if (e.getKeyCode() == KeyEvent.VK_P) {
                paused = !paused;
            }
        }

        @Override public void keyTyped(KeyEvent e) {}
        @Override public void keyReleased(KeyEvent e) {}
    }

    static class Ball {
        int x, y, dx, dy;
        public Ball(int x, int y, int dx, int dy) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
        }
    }

    static class PowerUp {
        int x, y;
        public PowerUp(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    static class MapGenerator {
        public int[][] map;
        public int brickWidth;
        public int brickHeight;

        public MapGenerator(int row, int col) {
            map = new int[row][col];
            for (int[] rowArr : map) {
                Arrays.fill(rowArr, 1);
            }
            brickWidth = 540 / col;
            brickHeight = 150 / row;
        }

        public void draw(Graphics2D g) {
            for (int i = 0; i < map.length; i++) {
                for (int j = 0; j < map[0].length; j++) {
                    if (map[i][j] > 0) {
                        g.setColor(Color.red);
                        g.fillRect(j * brickWidth + 80, i * brickHeight + 50, brickWidth, brickHeight);

                        g.setStroke(new BasicStroke(2));
                        g.setColor(Color.black);
                        g.drawRect(j * brickWidth + 80, i * brickHeight + 50, brickWidth, brickHeight);
                    }
                }
            }
        }

        public void setBrickValue(int value, int row, int col) {
            map[row][col] = value;
        }
    }
}
