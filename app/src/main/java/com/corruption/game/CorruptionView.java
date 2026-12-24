package com.corruption.game;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import android.os.Handler;
import java.util.Random;

public class CorruptionView extends View {
    private final Paint p = new Paint(3);
    private final Handler handler = new Handler();
    private final Random rng = new Random();
    private final String[] levels = {"FIRST CONTACT","RED SIGNAL","DEAD GEOMETRY","THE WATCHER","CORROSION","NO ESCAPE","SYSTEM FAILURE"};
    private final String[] scenes = {
        "A SIGNAL HAS ENTERED THE GRID.",
        "THE WALLS ARE LEARNING YOUR SHAPE.",
        "SOMETHING MOVES BETWEEN THE FRAMES.",
        "IT KNOWS WHEN YOU LOOK AWAY.",
        "THE WORLD IS COMING APART.",
        "THE EXIT WAS NEVER REAL.",
        "THE SYSTEM REMEMBERS EVERY FAILURE."
    };
    private int screen = 0;
    private int level = 0, deaths = 0, sceneTick = 0, flash = 0;
    private float playerY = 0, velocityY = 0, scroll = 0;
    private boolean grounded = true;
    private long last = System.nanoTime();
    private float worldSpeed = 0.46f;
    private int score = 0;
    private final float[] hazardX = new float[8];
    private final float[] hazardW = new float[8];
    private final float[] hazardH = new float[8];

    public CorruptionView(Context c) {
        super(c);
        deaths = c.getSharedPreferences("save",0).getInt("deaths",0);
        level = c.getSharedPreferences("save",0).getInt("level",0);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        initHazards();
        handler.post(frame);
    }
    private void initHazards() {
        for(int i=0;i<hazardX.length;i++){
            hazardX[i]=1.05f+i*0.68f;
            hazardW[i]=0.045f+(i%3)*0.012f;
            hazardH[i]=0.10f+(i%2)*0.045f;
        }
    }
    private final Runnable frame = new Runnable() {
        @Override public void run() { invalidate(); handler.postDelayed(this,16); }
    };
    private int bgColor(){ return Color.rgb(5,6,13); }
    private void paintText(Canvas c,String s,float x,float y,float size,int color,Paint.Align a){
        p.setColor(color); p.setTextSize(size); p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));
        p.setTextAlign(a); p.setStyle(Paint.Style.FILL); c.drawText(s,x,y,p);
    }
    private void rect(Canvas c,float l,float t,float r,float b,int color){
        p.setColor(color); p.setStyle(Paint.Style.FILL); c.drawRect(l,t,r,b,p);
    }
    private void line(Canvas c,float x1,float y1,float x2,float y2,int color,float sw){
        p.setColor(color); p.setStrokeWidth(sw); p.setStyle(Paint.Style.STROKE); c.drawLine(x1,y1,x2,y2,p); p.setStyle(Paint.Style.FILL);
    }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight();
        float dt=Math.min(0.04f,(System.nanoTime()-last)/1e9f); last=System.nanoTime();
        c.drawColor(bgColor());
        drawBackground(c,w,h);
        if(screen==0) drawMenu(c,w,h);
        else if(screen==1) drawScene(c,w,h,dt);
        else if(screen==2) drawGame(c,w,h,dt);
        else if(screen==3) drawDeath(c,w,h);
        else drawEnding(c,w,h);
        if(flash>0){ rect(c,0,0,w,h,0x33ff183e); flash--; }
    }
    private void drawBackground(Canvas c,float w,float h){
        int corruption=Math.min(10,deaths);
        for(int i=0;i<18;i++){
            float x=(i*97+scroll*18)%(w+100);
            line(c,x,0,x-80,h,0x223b526b,1);
        }
        for(int i=0;i<7;i++){
            float y=h*(0.15f+i*0.12f);
            line(c,0,y,w,y,0x182a465e,1);
        }
        if(corruption>0){
            for(int i=0;i<corruption*2;i++){
                float y=(i*53+scroll*37)%(h);
                rect(c,0,y,w*(0.08f+(i%4)*0.08f),2,0x44ff1744);
            }
        }
        scroll+=0.006f;
    }
    private void drawMenu(Canvas c,float w,float h){
        int red=0xfffa3157;
        paintText(c,"CORRUPTION",w/2,h*.30f,Math.min(74,w*.105f),Color.WHITE,Paint.Align.CENTER);
        paintText(c,"THE GEOMETRY IS NOT YOURS ANYMORE",w/2,h*.39f,Math.min(20,w*.026f),red,Paint.Align.CENTER);
        p.setColor(0xffe8edf5); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4);
        Path cube=new Path(); cube.moveTo(w*.465f,h*.48f); cube.lineTo(w*.535f,h*.48f); cube.lineTo(w*.57f,h*.55f); cube.lineTo(w*.535f,h*.62f); cube.lineTo(w*.465f,h*.62f); cube.lineTo(w*.43f,h*.55f); cube.close(); c.drawPath(cube,p);
        p.setStyle(Paint.Style.FILL);
        line(c,w*.5f,h*.48f,w*.485f,h*.62f,red,3);
        paintText(c,"TAP TO ENTER",w/2,h*.76f,24,Color.WHITE,Paint.Align.CENTER);
        paintText(c,"LEVEL "+(level+1)+" / 7     •     DEATHS "+deaths,w/2,h*.87f,16,0xff9aa7bd,Paint.Align.CENTER);
        if(deaths>0) paintText(c,"CORRUPTION INDEX: "+Math.min(99,deaths*7)+"%",w/2,h*.93f,14,red,Paint.Align.CENTER);
    }
    private void drawScene(Canvas c,float w,float h,float dt){
        sceneTick++;
        int idx=Math.min(level,6);
        paintText(c,"// ARCHIVE "+String.format("%02d",idx+1),w*.10f,h*.20f,17,0xfffb3158,Paint.Align.LEFT);
        paintText(c,scenes[idx],w*.10f,h*.47f,Math.min(36,w*.052f),Color.WHITE,Paint.Align.LEFT);
        paintText(c,"TAP TO CONTINUE",w*.10f,h*.80f,18,0xffaeb9ca,Paint.Align.LEFT);
        float gx=w*(.78f+(float)Math.sin(sceneTick*.025)*.018f), gy=h*.48f;
        p.setColor(0x55ff244f); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3);
        c.drawCircle(gx,gy,Math.min(w,h)*(.08f+(float)Math.sin(sceneTick*.04)*.006f),p);
        c.drawCircle(gx,gy,Math.min(w,h)*.045f,p); p.setStyle(Paint.Style.FILL);
        rect(c,gx-2,gy-2,gx+2,gy+2,0xffff3157);
    }
    private void drawGame(Canvas c,float w,float h,float dt){
        worldSpeed=0.46f+level*.045f;
        float floor=h*.80f;
        rect(c,0,floor,w,h,0xff0c1220); line(c,0,floor,w,floor,0xff52647c,2);
        paintText(c,levels[level],28,34,18,0xfff0f3f8,Paint.Align.LEFT);
        paintText(c,"DEATHS "+deaths,w-25,34,15,0xffff4566,Paint.Align.RIGHT);
        rect(c,28,48,w-28,52,0xff253248);
        rect(c,28,48,28+(w-56)*Math.min(1,score/100f),52,0xffff3157);
        velocityY+=1900*dt; playerY+=velocityY*dt;
        if(playerY>0){playerY=0;velocityY=0;grounded=true;}
        float px=w*.22f, size=h*.075f, py=floor-size+playerY;
        p.setColor(0xffedf2fa); p.setStyle(Paint.Style.FILL);
        c.save(); c.rotate(velocityY==0?0:18,px+size/2,py+size/2);
        c.drawRect(px,py,px+size,py+size,p);
        p.setColor(0xffff3157); c.drawRect(px+size*.62f,py+size*.16f,px+size*.82f,py+size*.36f,p);
        c.restore();
        for(int i=0;i<hazardX.length;i++){
            hazardX[i]-=worldSpeed*dt;
            if(hazardX[i]<-.08f){hazardX[i]=1.05f+(float)rng.nextDouble()*.35f; score+=5;}
            float hx=hazardX[i]*w, hw=hazardW[i]*w, hh=hazardH[i]*h;
            Path spike=new Path(); spike.moveTo(hx,floor); spike.lineTo(hx+hw/2,floor-hh); spike.lineTo(hx+hw,floor); spike.close();
            p.setColor(level>3?0xffd12b50:0xff9d294b); c.drawPath(spike,p);
            if(hx<px+size*.82f && hx+hw>px+size*.15f && py+size>floor-hh+hh*.25f){
                die(); return;
            }
        }
        if(deaths>0 && rng.nextFloat()<deaths*.0008f){
            float yy=rng.nextFloat()*floor;
            rect(c,rng.nextFloat()*w,yy, w*.12f,yy+2,0x77ff244e);
        }
        if(score>=100){
            if(level<6){level++;score=0;save();screen=1;sceneTick=0;}
            else screen=4;
        }
        paintText(c,"TAP  •  JUMP",w*.22f,h*.94f,13,0xff8795aa,Paint.Align.CENTER);
    }
    private void die(){
        deaths++; getContext().getSharedPreferences("save",0).edit().putInt("deaths",deaths).apply();
        flash=8; screen=3;
    }
    private void drawDeath(Canvas c,float w,float h){
        paintText(c,"SIGNAL LOST",w/2,h*.36f,Math.min(52,w*.08f),0xffff3157,Paint.Align.CENTER);
        paintText(c,"THE GRID REMEMBERS.",w/2,h*.48f,22,Color.WHITE,Paint.Align.CENTER);
        paintText(c,"DEATHS: "+deaths+"     CORRUPTION: "+Math.min(99,deaths*7)+"%",w/2,h*.60f,17,0xffaab5c7,Paint.Align.CENTER);
        paintText(c,"TAP TO RETRY",w/2,h*.78f,22,Color.WHITE,Paint.Align.CENTER);
    }
    private void drawEnding(Canvas c,float w,float h){
        paintText(c,"SYSTEM FAILURE",w/2,h*.32f,Math.min(58,w*.085f),0xffff3157,Paint.Align.CENTER);
        paintText(c,"YOU REACHED THE END OF THE GRID.",w/2,h*.48f,22,Color.WHITE,Paint.Align.CENTER);
        paintText(c,"BUT SOMETHING FOLLOWED YOU OUT.",w/2,h*.57f,20,0xffb8c2d2,Paint.Align.CENTER);
        paintText(c,"TAP TO RETURN",w/2,h*.78f,18,Color.WHITE,Paint.Align.CENTER);
    }
    private void save(){getContext().getSharedPreferences("save",0).edit().putInt("level",level).putInt("deaths",deaths).apply();}
    @Override public boolean onTouchEvent(MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            if(screen==0){screen=1;sceneTick=0;}
            else if(screen==1){screen=2;score=0;initHazards();}
            else if(screen==2){if(grounded){velocityY=-690;grounded=false;}}
            else if(screen==3){screen=2;score=0;playerY=0;velocityY=0;initHazards();}
            else {level=0;score=0;deaths=0;save();screen=0;}
            return true;
        }
        return true;
    }
}
