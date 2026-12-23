package vn.nguyentansi.carovotans;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root;
    private String name1="Bạn", name2="Máy";
    private boolean vsAI=true, paused=false, gameOver=false, xTurn=true;
    private int aiLevel=2, boardSize=15;
    private int[][] board=new int[15][15];
    private BoardView boardView;
    private TextView turnLabel, timerLabel;
    private Handler handler=new Handler();
    private int secondsLeft=30;
    private Runnable ticker;
    private final int PAPER=Color.rgb(247,241,224);
    private final int INK=Color.rgb(68,57,43);
    private final int BLUE=Color.rgb(36,104,180);
    private final int RED=Color.rgb(211,77,67);
    private final int GRID=Color.rgb(190,174,143);
    private final Random random=new Random();

    @Override public void onCreate(Bundle state){super.onCreate(state); showHome();}
    @Override protected void onDestroy(){stopTimer(); super.onDestroy();}

    private TextView label(String s,int size){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(INK); t.setGravity(Gravity.CENTER); t.setPadding(8,8,8,8);
        return t;
    }
    private Button btn(String s,Runnable action){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextColor(INK); b.setOnClickListener(v->action.run()); return b;
    }
    private void base(){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(14,12,14,10); root.setBackgroundColor(PAPER);
        setContentView(root);
    }
    private void showHome(){
        stopTimer(); base();
        TextView title=label("CARO VÔ TẬN",30); title.setTypeface(null,Typeface.BOLD);
        root.addView(title);
        root.addView(label("CHUYÊN VIÊN THỰC HIỆN\nNGUYỄN TẤN SĨ  •  2026",13));
        View line=new View(this); line.setBackgroundColor(GRID);
        root.addView(line,new LinearLayout.LayoutParams(-1,2));
        root.addView(label("Chọn chế độ chơi",18));
        root.addView(btn("Hai người chơi trên một điện thoại",()->nameDialog(false)));
        root.addView(btn("Đấu với máy – AI thông minh",()->aiDialog()));
        root.addView(btn("Thông tin & hướng dẫn",()->showInfo()));
        root.addView(label("Bản nâng cấp giao diện giấy vở",12));
    }
    private void aiDialog(){
        String[] levels={"Dễ","Trung bình","Khó"};
        new AlertDialog.Builder(this).setTitle("Chọn độ khó AI")
          .setSingleChoiceItems(levels,aiLevel-1,(d,w)->{aiLevel=w+1; d.dismiss(); nameDialog(true);})
          .setNegativeButton("Hủy",null).show();
    }
    private void nameDialog(boolean ai){
        vsAI=ai;
        LinearLayout box=new LinearLayout(this); box.setPadding(12,4,12,4);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText a=new EditText(this); a.setSingleLine(); a.setHint("Tên của bạn"); box.addView(a);
        EditText b=null;
        if(!ai){b=new EditText(this); b.setSingleLine(); b.setHint("Tên người chơi 2"); box.addView(b);}
        final EditText second=b;
        new AlertDialog.Builder(this).setTitle("Thông tin người chơi").setView(box)
          .setPositiveButton("Bắt đầu",(d,w)->{
            name1=a.getText().toString().trim(); if(name1.isEmpty())name1="Người chơi 1";
            name2=ai?"Máy ("+levelsName()+")":second.getText().toString().trim();
            if(name2.isEmpty())name2="Người chơi 2"; startGame();
          }).setNegativeButton("Hủy",null).show();
    }
    private String levelsName(){return aiLevel==1?"Dễ":aiLevel==2?"Trung bình":"Khó";}
    private void showInfo(){
        base(); root.addView(label("THÔNG TIN",25));
        root.addView(label("CARO VÔ TẬN\n\nHai bên lần lượt đánh X và O. Bên nào có ít nhất 5 quân liên tiếp theo hàng ngang, dọc hoặc chéo sẽ thắng.\n\nNgười sáng tạo: Nguyễn Tấn Sĩ\nNăm sáng tạo: 2026",17));
        root.addView(btn("Quay lại",()->showHome()));
    }
    private void startGame(){
        stopTimer(); boardSize=15; board=new int[boardSize][boardSize];
        xTurn=true; paused=false; gameOver=false; secondsLeft=30; base();
        LinearLayout header=new LinearLayout(this); header.setOrientation(LinearLayout.HORIZONTAL);
        TextView left=label(name1,15); left.setTypeface(null,Typeface.BOLD);
        timerLabel=label("30",19); timerLabel.setTypeface(null,Typeface.BOLD);
        TextView right=label(name2,15); right.setTypeface(null,Typeface.BOLD);
        header.addView(left,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(timerLabel,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(right,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(header);
        turnLabel=label("Đến lượt "+name1,16); root.addView(turnLabel);
        boardView=new BoardView();
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1);
        bp.topMargin=4; bp.bottomMargin=4; root.addView(boardView,bp);
        LinearLayout controls=new LinearLayout(this); controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.addView(smallButton("Âm thanh",()->new AlertDialog.Builder(this).setMessage("Âm thanh sẽ được bổ sung ở bản tiếp theo.").setPositiveButton("Đóng",null).show()));
        controls.addView(smallButton("Tạm dừng",()->togglePause()));
        controls.addView(smallButton("Thoát",()->confirmHome()));
        controls.addView(smallButton("Trợ giúp",()->showHelp()));
        root.addView(controls);
        startTimer();
        if(vsAI) turnLabel.setText("Đến lượt bạn!");
    }
    private Button smallButton(String s,Runnable r){
        Button b=new Button(this); b.setText(s); b.setTextSize(10); b.setAllCaps(false);
        b.setPadding(1,1,1,1); b.setOnClickListener(v->r.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        b.setLayoutParams(lp); return b;
    }
    private void showHelp(){
        new AlertDialog.Builder(this).setTitle("Hướng dẫn")
          .setMessage("Đánh lần lượt vào giao điểm của bàn cờ. Mỗi lượt có 30 giây. Có 5 quân liên tiếp là thắng.")
          .setPositiveButton("Đã hiểu",null).show();
    }
    private void confirmHome(){
        new AlertDialog.Builder(this).setMessage("Thoát ván và về trang chủ?")
          .setNegativeButton("Ở lại",null).setPositiveButton("Thoát",(d,w)->showHome()).show();
    }
    private void togglePause(){
        if(gameOver)return; paused=!paused;
        if(paused){stopTimer(); turnLabel.setText("ĐÃ TẠM DỪNG");}
        else {turnLabel.setText("Đến lượt "+(xTurn?name1:name2)); startTimer();}
        boardView.invalidate();
    }
    private void startTimer(){
        stopTimer(); if(gameOver||paused)return;
        secondsLeft=30; updateTimer();
        ticker=new Runnable(){public void run(){
            if(gameOver||paused)return;
            secondsLeft--; updateTimer();
            if(secondsLeft<=0){gameOver=true;stopTimer();
                new AlertDialog.Builder(MainActivity.this).setTitle("HẾT GIỜ")
                  .setMessage("Hết 30 giây. Ván chơi bị hủy.")
                  .setPositiveButton("Về trang chủ",(d,w)->showHome()).setCancelable(false).show();
            } else handler.postDelayed(this,1000);
        }};
        handler.postDelayed(ticker,1000);
    }
    private void stopTimer(){if(ticker!=null)handler.removeCallbacks(ticker);ticker=null;}
    private void updateTimer(){if(timerLabel!=null)timerLabel.setText(secondsLeft+"s");}

    private class BoardView extends View{
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float cell,left,top,side;
        BoardView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        protected void onDraw(Canvas c){
            super.onDraw(c);
            float pad=12;
            side=Math.min(getWidth()-pad*2,getHeight()-pad*2);
            if(side<=0)return;
            left=(getWidth()-side)/2f; top=(getHeight()-side)/2f;
            cell=side/(boardSize-1);
            paint.setColor(Color.rgb(239,229,204)); paint.setStyle(Paint.Style.FILL);
            c.drawRoundRect(left-7,top-7,left+side+7,top+side+7,8,8,paint);
            paint.setColor(GRID); paint.setStrokeWidth(1.25f); paint.setStyle(Paint.Style.STROKE);
            for(int i=0;i<boardSize;i++){
                float q=left+i*cell, r=top+i*cell;
                c.drawLine(left,r,left+side,r,paint);
                c.drawLine(q,top,q,top+side,paint);
            }
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND);
            for(int y=0;y<boardSize;y++)for(int x=0;x<boardSize;x++){
                float cx=left+x*cell, cy=top+y*cell, rad=cell*.29f;
                if(board[y][x]==1){
                    paint.setColor(BLUE);paint.setStrokeWidth(Math.max(3,cell*.09f));
                    c.drawLine(cx-rad,cy-rad,cx+rad,cy+rad,paint);
                    c.drawLine(cx-rad,cy+rad,cx+rad,cy-rad,paint);
                }else if(board[y][x]==2){
                    paint.setColor(RED);paint.setStrokeWidth(Math.max(3,cell*.09f));
                    c.drawCircle(cx,cy,rad,paint);
                }
            }
            if(paused){paint.setStyle(Paint.Style.FILL);paint.setColor(0x99000000);c.drawRect(left,top,left+side,top+side,paint);}
        }
        public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()!=MotionEvent.ACTION_DOWN||gameOver||paused|| (vsAI&&!xTurn))return true;
            float px=e.getX(),py=e.getY();
            int x=Math.round((px-left)/cell),y=Math.round((py-top)/cell);
            if(x<0||y<0||x>=boardSize||y>=boardSize)return true;
            float dx=px-(left+x*cell),dy=py-(top+y*cell);
            if(Math.sqrt(dx*dx+dy*dy)>cell*.48f||board[y][x]!=0)return true;
            makeMove(x,y,1);
            return true;
        }
    }
    private void makeMove(int x,int y,int who){
        if(board[y][x]!=0||gameOver)return;
        board[y][x]=who; boardView.invalidate();
        if(checkWin(x,y,who)){finish(who);return;}
        if(isFull()){gameOver=true;stopTimer();new AlertDialog.Builder(this).setTitle("HÒA").setMessage("Bàn cờ đã kín.").setPositiveButton("Chơi lại",(d,w)->startGame()).setNegativeButton("Trang chủ",(d,w)->showHome()).show();return;}
        xTurn=who==2; turnLabel.setText("Đến lượt "+(xTurn?name1:name2));
        startTimer();
        if(vsAI&&!xTurn){
            turnLabel.setText("Máy đang suy nghĩ…");
            handler.postDelayed(()->{if(!gameOver&&!paused){int[] m=chooseAiMove();if(m!=null)makeMove(m[0],m[1],2);}},250);
        }
    }
    private void finish(int who){
        gameOver=true;stopTimer();boardView.invalidate();
        String winner=who==1?name1:name2;
        String msg=winner+" chiến thắng!";
        if(vsAI&&who==1)msg+="\nMáy đã thua ván này.";
        if(vsAI&&who==2)msg+="\nLêu lêu! Gà quá, thua rồi nha!";
        new AlertDialog.Builder(this).setTitle("CHIẾN THẮNG").setMessage(msg)
          .setPositiveButton("Chơi lại",(d,w)->startGame())
          .setNegativeButton("Trang chủ",(d,w)->showHome()).setCancelable(false).show();
    }
    private boolean isFull(){for(int[] row:board)for(int v:row)if(v==0)return false;return true;}
    private boolean checkWin(int x,int y,int who){
        int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};
        for(int[] d:dirs){int n=1;
            for(int s:new int[]{-1,1}){int a=x+s*d[0],b=y+s*d[1];
                while(a>=0&&b>=0&&a<boardSize&&b<boardSize&&board[b][a]==who){n++;a+=s*d[0];b+=s*d[1];}
            } if(n>=5)return true;
        }return false;
    }

    // AI: immediate win/block, pattern scoring, candidate search and shallow minimax on Hard.
    private int[] chooseAiMove(){
        ArrayList<int[]> cand=candidates();
        if(cand.isEmpty())return null;
        int[] win=findImmediate(cand,2); if(win!=null)return win;
        int[] block=findImmediate(cand,1); if(block!=null)return block;
        int bestScore=Integer.MIN_VALUE; int[] best=cand.get(0);
        for(int[] m:cand){
            board[m[1]][m[0]]=2;
            int attack=evaluatePoint(m[0],m[1],2);
            int defend=evaluateBestFor(1);
            int score=attack+(int)(defend*.92);
            if(aiLevel>=2)score+=positional(m[0],m[1]);
            if(aiLevel==3){
                int reply=0;
                ArrayList<int[]> replies=candidates();
                int checked=0;
                for(int[] r:replies){
                    board[r[1]][r[0]]=1;
                    reply=Math.max(reply,evaluatePoint(r[0],r[1],1));
                    board[r[1]][r[0]]=0;
                    if(++checked>=18)break;
                }
                score-=reply/2;
            }
            board[m[1]][m[0]]=0;
            if(score>bestScore){bestScore=score;best=m;}
        }
        return best;
    }
    private int[] findImmediate(ArrayList<int[]> moves,int who){
        for(int[] m:moves){board[m[1]][m[0]]=who;boolean w=checkWin(m[0],m[1],who);board[m[1]][m[0]]=0;if(w)return m;}
        return null;
    }
    private ArrayList<int[]> candidates(){
        ArrayList<int[]> out=new ArrayList<>(); boolean[][] seen=new boolean[boardSize][boardSize];
        boolean any=false;
        for(int y=0;y<boardSize;y++)for(int x=0;x<boardSize;x++)if(board[y][x]!=0){
            any=true;for(int dy=-2;dy<=2;dy++)for(int dx=-2;dx<=2;dx++){
                int a=x+dx,b=y+dy;if(a>=0&&b>=0&&a<boardSize&&b<boardSize&&board[b][a]==0&&!seen[b][a]){
                    seen[b][a]=true;out.add(new int[]{a,b});
                }
            }
        }
        if(!any)out.add(new int[]{boardSize/2,boardSize/2});
        return out;
    }
    private int evaluateBestFor(int who){
        int best=0;ArrayList<int[]> ms=candidates();
        for(int[] m:ms){board[m[1]][m[0]]=who;best=Math.max(best,evaluatePoint(m[0],m[1],who));board[m[1]][m[0]]=0;}
        return best;
    }
    private int positional(int x,int y){return 20-(Math.abs(x-boardSize/2)+Math.abs(y-boardSize/2));}
    private int evaluatePoint(int x,int y,int who){
        int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};int total=0;
        for(int[] d:dirs){
            int count=1,open=0;
            for(int s:new int[]{-1,1}){
                int a=x+s*d[0],b=y+s*d[1];
                while(a>=0&&b>=0&&a<boardSize&&b<boardSize&&board[b][a]==who){count++;a+=s*d[0];b+=s*d[1];}
                if(a>=0&&b>=0&&a<boardSize&&b<boardSize&&board[b][a]==0)open++;
            }
            if(count>=5)total+=1000000;
            else if(count==4&&open==2)total+=100000;
            else if(count==4&&open==1)total+=12000;
            else if(count==3&&open==2)total+=2500;
            else if(count==3&&open==1)total+=350;
            else if(count==2&&open==2)total+=100;
            else if(count==2&&open==1)total+=20;
        }
        return total;
    }
}
