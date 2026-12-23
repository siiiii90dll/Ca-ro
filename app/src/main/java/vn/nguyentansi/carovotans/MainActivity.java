
package vn.nguyentansi.carovotans;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root;
    String player1 = "Người chơi 1";
    String player2 = "Người chơi 2";
    boolean vsAI = false;
    boolean gameStarted = false;
    boolean xTurn = true;
    int size = 15;
    int[][] board = new int[size][size];
    BoardView boardView;
    TextView status;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }

    void setup() {
        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(20,20,20,20);
        root.setBackgroundColor(Color.rgb(248,242,226));
        setContentView(root);
    }

    TextView text(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Color.rgb(55,45,35));
        t.setGravity(Gravity.CENTER);
        t.setPadding(8,12,8,12);
        return t;
    }

    Button button(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setOnClickListener(v -> r.run());
        root.addView(b);
        return b;
    }

    void showHome() {
        setup();
        root.addView(text("CARO VÔ TẬN",30));
        root.addView(text("CHUYÊN VIÊN THỰC HIỆN\nNGUYỄN TẤN SĨ",15));
        button("HAI NGƯỜI CHƠI", () -> nameDialog(false));
        button("ĐẤU VỚI MÁY", () -> nameDialog(true));
        button("THÔNG TIN", () -> showInfo());
    }

    void nameDialog(boolean ai) {
        vsAI = ai;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        EditText a = new EditText(this);
        a.setHint("Tên người chơi 1");
        box.addView(a);
        EditText b = new EditText(this);
        if (!ai) {
            b.setHint("Tên người chơi 2");
            box.addView(b);
        }

        new AlertDialog.Builder(this)
            .setTitle("Tên người chơi")
            .setView(box)
            .setPositiveButton("Bắt đầu", (d,w) -> {
                player1 = a.getText().toString().trim();
                if (player1.isEmpty()) player1 = "Người chơi 1";
                player2 = ai ? "Máy" : b.getText().toString().trim();
                if (player2.isEmpty()) player2 = "Người chơi 2";
                startGame();
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    void startGame() {
        board = new int[15][15];
        size = 15;
        xTurn = true;
        gameStarted = true;
        setup();

        root.addView(text(player1 + "       VS       " + player2,18));
        status = text("Đến lượt " + player1,18);
        root.addView(status);

        boardView = new BoardView();
        root.addView(boardView,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            ));

        button("Chơi lại", () -> startGame());
        button("Trang chủ", () -> showHome());
    }

    class BoardView extends View {
        Paint p = new Paint(3);
        float cell;

        BoardView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float side = Math.min(getWidth(), getHeight());
            float left = (getWidth()-side)/2;
            float top = (getHeight()-side)/2;
            cell = side/(size-1);

            p.setColor(Color.rgb(225,210,177));
            c.drawRect(left,top,left+side,top+side,p);

            p.setColor(Color.rgb(145,125,95));
            p.setStrokeWidth(1);
            for(int i=0;i<size;i++) {
                c.drawLine(left,top+i*cell,left+side,top+i*cell,p);
                c.drawLine(left+i*cell,top,left+i*cell,top+side,p);
            }

            for(int y=0;y<size;y++)
                for(int x=0;x<size;x++)
                    if(board[y][x]!=0) {
                        p.setColor(board[y][x]==1 ?
                            Color.rgb(36,104,180) :
                            Color.rgb(211,77,67));
                        p.setTextSize(cell*0.75f);
                        p.setTypeface(Typeface.DEFAULT_BOLD);
                        c.drawText(board[y][x]==1?"X":"O",
                            left+x*cell-cell*0.3f,
                            top+y*cell+cell*0.3f,p);
                    }
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) {
            if(e.getAction()!=MotionEvent.ACTION_DOWN ||
                !gameStarted) return true;

            float side=Math.min(getWidth(),getHeight());
            float left=(getWidth()-side)/2;
            float top=(getHeight()-side)/2;

            int x=Math.round((e.getX()-left)/(side/(size-1)));
            int y=Math.round((e.getY()-top)/(side/(size-1)));

            if(x<0||y<0||x>=size||y>=size) return true;
            if(board[y][x]!=0) return true;

            board[y][x]=xTurn?1:2;
            if(checkWin(x,y)) {
                gameStarted=false;
                invalidate();
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("CHIẾN THẮNG!")
                    .setMessage((xTurn?player1:player2)+" đã chiến thắng!")
                    .setPositiveButton("Chơi lại",(d,w)->startGame())
                    .setNegativeButton("Trang chủ",(d,w)->showHome())
                    .show();
                return true;
            }

            xTurn=!xTurn;
            status.setText("Đến lượt "+(xTurn?player1:player2));
            invalidate();

            if(vsAI && !xTurn) {
                postDelayed(() -> aiMove(),350);
            }
            return true;
        }
    }

    void aiMove() {
        if(!gameStarted) return;
        ArrayList<int[]> moves=new ArrayList<>();
        for(int y=0;y<size;y++)
            for(int x=0;x<size;x++)
                if(board[y][x]==0) moves.add(new int[]{x,y});

        if(moves.isEmpty()) return;
        int[] m=moves.get(new Random().nextInt(moves.size()));
        board[m[1]][m[0]]=2;

        if(checkWin(m[0],m[1])) {
            gameStarted=false;
            boardView.invalidate();
            new AlertDialog.Builder(this)
                .setTitle("MÁY CHIẾN THẮNG")
                .setMessage("Lêu lêu! Gà quá, thua rồi nha!")
                .setPositiveButton("Chơi lại",(d,w)->startGame())
                .setNegativeButton("Trang chủ",(d,w)->showHome())
                .show();
            return;
        }

        xTurn=true;
        status.setText("Đến lượt "+player1);
        boardView.invalidate();
    }

    boolean checkWin(int x,int y) {
        int who=board[y][x];
        int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};
        for(int[] d:dirs) {
            int count=1;
            for(int sign:new int[]{-1,1}) {
                int a=x+sign*d[0],b=y+sign*d[1];
                while(a>=0&&b>=0&&a<size&&b<size&&board[b][a]==who) {
                    count++;
                    a+=sign*d[0];
                    b+=sign*d[1];
                }
            }
            if(count>=5) return true;
        }
        return false;
    }

    void showInfo() {
        setup();
        root.addView(text("THÔNG TIN",26));
        root.addView(text(
            "CARO VÔ TẬN\n\n"+
            "Hướng dẫn: Hai người lần lượt đánh X và O. "+
            "Ai có 5 quân liên tiếp trước sẽ thắng.\n\n"+
            "Người sáng tạo: Nguyễn Tấn Sĩ\n"+
            "Năm sáng tạo: 2026",18));
        button("Quay lại",()->showHome());
    }
}
