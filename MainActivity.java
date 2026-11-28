package com.swin.blockblast;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.Context;
import java.util.*;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(16, 14, 48));
        getWindow().setNavigationBarColor(Color.rgb(16, 14, 48));
        setContentView(new GameView(this));
    }

    static class Shape {
        int[][] cells; int color; boolean used;
        Shape(int[][] c, int col) { cells=c; color=col; }
    }

    static class GameView extends View {
        final int N=8;
        final int[][] board=new int[N][N];
        final int[] colors={0xff1976f3,0xfff13b42,0xff20c943,0xff9b43ed,0xff10bfe8,0xffff861d};
        final int[][][] forms={
            {{0,0}}, {{0,0},{0,1}}, {{0,0},{1,0}}, {{0,0},{0,1},{0,2}},
            {{0,0},{1,0},{2,0}}, {{0,0},{0,1},{1,0},{1,1}},
            {{0,0},{0,1},{0,2},{1,1}}, {{0,0},{1,0},{2,0},{2,1}},
            {{0,0},{0,1},{0,2},{0,3}}, {{0,0},{1,0},{2,0},{3,0}},
            {{0,0},{1,0},{1,1}}, {{0,1},{1,0},{1,1},{1,2}}
        };
        Shape[] pieces=new Shape[3];
        Paint p=new Paint(3);
        float cell, left, top, gridSize, trayTop;
        int score=0, best=0;
        boolean gameOver=false, dragging=false;
        int dragIndex=-1, dragRow=-1, dragCol=-1;
        float dragX,dragY;
        Random random=new Random();

        GameView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null); newGame(); }
        void newGame() {
            for(int[] r:board) Arrays.fill(r,0);
            score=0; gameOver=false; dragging=false;
            refill(); invalidate();
        }
        void refill() {
            for(int i=0;i<3;i++) pieces[i]=new Shape(forms[random.nextInt(forms.length)],colors[random.nextInt(colors.length)]);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            c.drawColor(0xff100e30);
            p.setColor(0xff211d58); p.setStyle(Paint.Style.FILL);
            c.drawRoundRect(18,18,w-18,h-18,36,36,p);

            p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.LEFT); p.setTextSize(25); p.setTypeface(Typeface.create("sans-serif-bold",1));
            c.drawText("BLOCK BLAST",28,58,p);
            p.setTextSize(17); p.setColor(0xffffd54f);
            c.drawText("РЕКОРД  "+best,28,91,p);
            p.setTextAlign(Paint.Align.RIGHT); p.setColor(Color.WHITE); p.setTextSize(34);
            c.drawText(""+score,w-28,82,p);

            gridSize=Math.min(w-34,h*0.53f);
            cell=gridSize/N; left=(w-gridSize)/2; top=Math.max(125,h*0.16f);
            p.setShadowLayer(12,0,0,0xffffc400); p.setColor(0xffffc928);
            c.drawRoundRect(left-5,top-5,left+gridSize+5,top+gridSize+5,17,17,p); p.clearShadowLayer();
            for(int r=0;r<N;r++) for(int col=0;col<N;col++) {
                float x=left+col*cell,y=top+r*cell;
                p.setColor(board[r][col]==0?0xffffdf45:board[r][col]);
                p.setStyle(Paint.Style.FILL);
                c.drawRoundRect(x+2,y+2,x+cell-2,y+cell-2,Math.max(4,cell*.13f),Math.max(4,cell*.13f),p);
                if(board[r][col]!=0) {
                    p.setColor(0x44ffffff);
                    c.drawRoundRect(x+5,y+5,x+cell-5,y+cell*.25f,5,5,p);
                }
            }

            p.setTextAlign(Paint.Align.CENTER); p.setColor(Color.WHITE); p.setTextSize(21);
            float labelY=top+gridSize+52;
            c.drawText("ВЫБЕРИ ФИГУРУ",w/2,labelY,p);
            trayTop=labelY+25;
            float slotW=(w-54)/3f;
            for(int i=0;i<3;i++) {
                float sx=18+i*(slotW+9);
                p.setColor(0xff302b70); c.drawRoundRect(sx,trayTop,sx+slotW,trayTop+Math.min(130,h-trayTop-25),18,18,p);
                if(pieces[i]!=null && !pieces[i].used) drawPiece(c,pieces[i],sx+slotW/2,trayTop+60,Math.min(22,slotW/5));
            }
            if(gameOver) {
                p.setColor(0xdd090820); c.drawRoundRect(25,h/2-95,w-25,h/2+95,24,24,p);
                p.setColor(Color.WHITE); p.setTextSize(30); p.setTextAlign(Paint.Align.CENTER);
                c.drawText("ИГРА ОКОНЧЕНА",w/2,h/2-25,p);
                p.setTextSize(19); c.drawText("Нажми, чтобы начать заново",w/2,h/2+20,p);
            }
            if(dragging && dragIndex>=0 && pieces[dragIndex]!=null) {
                drawPiece(c,pieces[dragIndex],dragX,dragY-35,cell*.75f);
            }
        }
        void drawPiece(Canvas c,Shape s,float cx,float cy,float unit) {
            int maxR=0,maxC=0;
            for(int[] a:s.cells){maxR=Math.max(maxR,a[0]);maxC=Math.max(maxC,a[1]);}
            float ox=cx-(maxC+1)*unit/2, oy=cy-(maxR+1)*unit/2;
            for(int[] a:s.cells) {
                float x=ox+a[1]*unit,y=oy+a[0]*unit;
                p.setColor(s.color); c.drawRoundRect(x+1,y+1,x+unit-1,y+unit-1,unit*.16f,unit*.16f,p);
                p.setColor(0x55ffffff); c.drawRoundRect(x+4,y+4,x+unit-4,y+unit*.22f,4,4,p);
            }
        }
        boolean canPlace(Shape s,int r,int col) {
            for(int[] a:s.cells) {
                int rr=r+a[0],cc=col+a[1];
                if(rr<0||rr>=N||cc<0||cc>=N||board[rr][cc]!=0)return false;
            }
            return true;
        }
        void place(Shape s,int r,int col) {
            for(int[] a:s.cells) board[r+a[0]][col+a[1]]=s.color;
            score+=s.cells.length*10;
            boolean[] rows=new boolean[N],cols=new boolean[N];
            for(int y=0;y<N;y++){rows[y]=true;cols[y]=true;for(int x=0;x<N;x++){if(board[y][x]==0)rows[y]=false;if(board[x][y]==0)cols[y]=false;}}
            int cleared=0;
            for(int y=0;y<N;y++)if(rows[y]){Arrays.fill(board[y],0);cleared++;}
            for(int x=0;x<N;x++)if(cols[x]){for(int y=0;y<N;y++)board[y][x]=0;cleared++;}
            score+=cleared*100; best=Math.max(best,score);
            boolean all=true; for(Shape q:pieces)if(q!=null&&!q.used)all=false;
            if(all)refill();
            checkOver();
        }
        void checkOver() {
            for(Shape s:pieces) if(s!=null&&!s.used)
                for(int r=0;r<N;r++)for(int col=0;col<N;col++)if(canPlace(s,r,col))return;
            gameOver=true;
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            float x=e.getX(),y=e.getY();
            if(e.getAction()==MotionEvent.ACTION_DOWN) {
                if(gameOver){newGame();return true;}
                if(y>trayTop && y<trayTop+145) {
                    float slotW=(getWidth()-54)/3f;
                    int i=(int)((x-18)/(slotW+9));
                    if(i>=0&&i<3&&pieces[i]!=null&&!pieces[i].used){dragging=true;dragIndex=i;dragX=x;dragY=y;invalidate();}
                }
                return true;
            }
            if(e.getAction()==MotionEvent.ACTION_MOVE && dragging){dragX=x;dragY=y;invalidate();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP && dragging) {
                int col=(int)((x-left)/cell),row=(int)((y-top)/cell);
                Shape s=pieces[dragIndex];
                int minR=99,minC=99;for(int[] a:s.cells){minR=Math.min(minR,a[0]);minC=Math.min(minC,a[1]);}
                row-=minR;col-=minC;
                if(y>=top-10&&y<=top+gridSize+10&&canPlace(s,row,col)){s.used=true;place(s,row,col);}
                dragging=false;dragIndex=-1;checkOver();invalidate();return true;
            }
            return true;
        }
    }
}
