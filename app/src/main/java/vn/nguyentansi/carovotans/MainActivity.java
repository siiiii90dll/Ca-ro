package vn.nguyentansi.carovotans;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.view.View;
import android.view.MotionEvent;
import android.widget.Toast;
import android.app.AlertDialog;
import java.util.Random;

public class MainActivity extends Activity {

    int size = 15;
    int[][] board = new int[size][size];
    boolean gameOver = false;
    boolean aiMode = false;
    boolean playerTurn = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showMenu();
    }

    void showMenu() {
        String[] modes = {
            "Hai người chơi",
            "Đấu với AI",
            "Giới thiệu"
        };

        new AlertDialog.Builder(this)
            .setTitle("CARO VÔ TẬN")
            .setItems(modes, (dialog, which) -> {
                if (which == 0) startGame(false);
                if (which == 1) startGame(true);
                if (which == 2) {
                    Toast.makeText(this,
                        "CHUYÊN VIÊN THỰC HIỆN – NGUYỄN TẤN SĨ",
                        Toast.LENGTH_LONG).show();
                    showMenu();
                }
            })
            .setCancelable(false)
            .show();
    }

    void startGame(boolean ai) {
        aiMode = ai;
        gameOver = false;
        playerTurn = true;
        board = new int[size][size];
        setContentView(new BoardView());
    }

    class BoardView extends View {
        Paint paint = new Paint(3);

        BoardView() {
            super(MainActivity.this);
            setBackgroundColor(Color.rgb(248, 243, 226));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cell = Math.min(
                getWidth() / (float)size,
                getHeight() / (float)size
            );

            paint.setColor(Color.rgb(205, 190, 160));
            paint.setStrokeWidth(1);

            for (int i = 0; i <= size; i++) {
                canvas.drawLine(i * cell, 0, i * cell,
                    size * cell, paint);
                canvas.drawLine(0, i * cell,
                    size * cell, i * cell, paint);
            }

            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    if (board[r][c] != 0) {
                        paint.setColor(board[r][c] == 1
                            ? Color.rgb(36, 104, 180)
                            : Color.rgb(211, 77, 67));
                        paint.setTextSize(cell * 0.75f);
                        paint.setTextAlign(Paint.Align.CENTER);
                        canvas.drawText(
                            board[r][c] == 1 ? "X" : "O",
                            (c + 0.5f) * cell,
                            (r + 0.75f) * cell,
                            paint
                        );
                    }
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() != MotionEvent.ACTION_UP || gameOver)
                return true;

            float cell = Math.min(
                getWidth() / (float)size,
                getHeight() / (float)size
            );

            int c = (int)(event.getX() / cell);
            int r = (int)(event.getY() / cell);

            if (r < 0 || c < 0 || r >= size || c >= size)
                return true;

            if (board[r][c] != 0) return true;

            board[r][c] = playerTurn ? 1 : 2;

            if (checkWin(r, c, board[r][c])) {
                gameOver = true;
                invalidate();
                showResult(board[r][c]);
                return true;
            }

            playerTurn = !playerTurn;
            invalidate();

            if (aiMode && !playerTurn) {
                aiMove();
            }

            return true;
        }
    }

    void aiMove() {
        Random random = new Random();

        for (int i = 0; i < size * size; i++) {
            int r = random.nextInt(size);
            int c = random.nextInt(size);

            if (board[r][c] == 0) {
                board[r][c] = 2;

                if (checkWin(r, c, 2)) {
                    gameOver = true;
                    showResult(2);
                } else {
                    playerTurn = true;
                }

                setContentView(new BoardView());
                return;
            }
        }
    }

    boolean checkWin(int r, int c, int p) {
        int[][] directions = {
            {1, 0}, {0, 1}, {1, 1}, {1, -1}
        };

        for (int[] d : directions) {
            int count = 1;

            for (int sign : new int[]{-1, 1}) {
                int nr = r + d[0] * sign;
                int nc = c + d[1] * sign;

                while (nr >= 0 && nr < size &&
                       nc >= 0 && nc < size &&
                       board[nr][nc] == p) {
                    count++;
                    nr += d[0] * sign;
                    nc += d[1] * sign;
                }
            }

            if (count >= 5) return true;
        }

        return false;
    }

    void showResult(int winner) {
        String message = winner == 1
            ? "X chiến thắng!"
            : "O chiến thắng!";

        new AlertDialog.Builder(this)
            .setTitle("CARO VÔ TẬN")
            .setMessage(message + "\nLêu lêu! Gà quá, thua rồi nha!")
            .setPositiveButton("Chơi lại",
                (d, w) -> startGame(aiMode))
            .setNegativeButton("Menu",
                (d, w) -> showMenu())
            .show();
    }

    @Override
    public void onBackPressed() {
        showMenu();
    }
}
