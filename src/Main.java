import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.animation.AnimationTimer;
import java.util.ArrayList;
import java.util.Iterator;

public class Main extends Application {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;

    // Game objects
    private Rectangle paddle;
    private Rectangle ball;

    private double ballDX = 3;
    private double ballDY = -3;

    private ArrayList<Rectangle> bricks = new ArrayList<>();

    private Text scoreText;
    private Text livesText;
    private Text messageText;

    private int score = 0;
    private int lives = 3;

    private boolean gameStarted = false;
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean win = false;

    @Override
    public void start(Stage stage) {

        Pane root = new Pane();

        // SIMPLE BACKGROUND
        root.setStyle("-fx-background-color: #f0f0f0;");

        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // Paddle
        paddle = new Rectangle(100, 10, Color.web("#222831"));
        paddle.setX(WIDTH / 2 - 50);
        paddle.setY(HEIGHT - 40);

        // Ball
        ball = new Rectangle(12, 12, Color.web("#ff2e63"));
        ball.setX(WIDTH / 2);
        ball.setY(HEIGHT / 2);

        // UI
        scoreText = new Text("Score: 0");
        scoreText.setFont(Font.font(20));
        scoreText.setFill(Color.BLACK);
        scoreText.setX(10);
        scoreText.setY(20);

        livesText = new Text("Lives: 3");
        livesText.setFont(Font.font(20));
        livesText.setFill(Color.BLACK);
        livesText.setX(WIDTH - 120);
        livesText.setY(20);

        messageText = new Text("PRESS ENTER TO PLAY");
        messageText.setFont(Font.font(32));
        messageText.setFill(Color.DARKBLUE);
        messageText.setX(WIDTH / 2 - 180);
        messageText.setY(HEIGHT / 2);

        root.getChildren().addAll(paddle, ball, scoreText, livesText, messageText);

        // Create bricks
        createBricks(root);

        // Paddle movement
        scene.setOnMouseMoved(e -> {
            if (gameStarted && !paused)
                paddle.setX(e.getX() - paddle.getWidth() / 2);
        });

        // Key controls
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {

                case ENTER:
                    if (!gameStarted) {
                        gameStarted = true;
                        messageText.setText("");
                    }
                    break;

                case P:
                    if (gameStarted && !gameOver && !win) {
                        paused = !paused;
                        messageText.setFill(Color.BLACK);
                        messageText.setText(paused ? "PAUSED\nPRESS P TO RESUME" : "");
                    }
                    break;

                case R:
                    if (gameOver || win)
                        restartGame(root);
                    break;

                default:
                    break;
            }
        });

        // Game Loop
        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!gameStarted || paused) return;

                if (!gameOver && !win) {
                    updateBall();
                    checkPaddleCollision();
                    checkBrickCollision(root);
                }
            }
        };
        loop.start();

        stage.setScene(scene);
        stage.setTitle("Brick Breaker");
        stage.show();
    }

    private void createBricks(Pane root) {
        bricks.clear();

        int rows = 5;
        int cols = 8;
        int bw = 60, bh = 20;
        int gap = 5;
        int offsetX = 30;
        int offsetY = 50;

        Color[] colors = {
            Color.web("#ff9a00"),
            Color.web("#ff6363"),
            Color.web("#48cae4"),
            Color.web("#9772fb"),
            Color.web("#06d6a0")
        };

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {

                Rectangle brick = new Rectangle(bw, bh, colors[r % colors.length]);
                brick.setX(offsetX + c * (bw + gap));
                brick.setY(offsetY + r * (bh + gap));

                bricks.add(brick);
                root.getChildren().add(brick);
            }
        }
    }

    private void updateBall() {
        ball.setX(ball.getX() + ballDX);
        ball.setY(ball.getY() + ballDY);

        if (ball.getX() <= 0 || ball.getX() >= WIDTH - ball.getWidth()) ballDX *= -1;
        if (ball.getY() <= 0) ballDY *= -1;

        if (ball.getY() > HEIGHT) {
            lives--;
            livesText.setText("Lives: " + lives);

            if (lives <= 0) {
                gameOver = true;
                showMessage("GAME OVER\nPRESS R TO RESTART", Color.DARKRED);
                return;
            }

            ball.setX(WIDTH / 2);
            ball.setY(HEIGHT / 2);
            ballDY = -3;
        }
    }

    private void checkPaddleCollision() {
        if (ball.getBoundsInParent().intersects(paddle.getBoundsInParent())) {

            double paddleCenter = paddle.getX() + paddle.getWidth() / 2;
            double ballCenter = ball.getX() + ball.getWidth() / 2;

            double offset = (ballCenter - paddleCenter) / (paddle.getWidth() / 2);

            ballDX = offset * 4;
            ballDY = -Math.abs(ballDY);
        }
    }

    private void checkBrickCollision(Pane root) {
        Iterator<Rectangle> it = bricks.iterator();

        while (it.hasNext()) {
            Rectangle brick = it.next();

            if (ball.getBoundsInParent().intersects(brick.getBoundsInParent())) {

                ballDY *= -1;

                root.getChildren().remove(brick);
                it.remove();

                score += 10;
                scoreText.setText("Score: " + score);

                if (bricks.isEmpty()) {
                    win = true;
                    showMessage("YOU WIN!\nPRESS R TO PLAY AGAIN", Color.GREEN);
                }
                break;
            }
        }
    }

    private void restartGame(Pane root) {
        score = 0;
        lives = 3;
        ballDX = 3;
        ballDY = -3;

        ball.setX(WIDTH / 2);
        ball.setY(HEIGHT / 2);
        paddle.setX(WIDTH / 2 - 50);

        scoreText.setText("Score: 0");
        livesText.setText("Lives: 3");
        messageText.setText("");

        win = false;
        gameOver = false;

        for (Rectangle b : bricks) root.getChildren().remove(b);

        createBricks(root);
    }

    private void showMessage(String msg, Color color) {
        messageText.setFill(color);
        messageText.setText(msg);
        messageText.setX(WIDTH / 2 - 180);
        messageText.setY(HEIGHT / 2);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
