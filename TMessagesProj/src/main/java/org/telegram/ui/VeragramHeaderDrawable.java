package org.telegram.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

/** Animated vector artwork for the Full HD Veragram main-screen header. */
public final class VeragramHeaderDrawable extends Drawable implements Runnable {
    public static final int STYLE_CRIMSON_MOON=0, STYLE_MONO_SAKURA=1, STYLE_VIOLET_NIGHT=2, STYLE_AURORA=3, STYLE_HOWLING_WOLF=4;
    private static final float W=1536f,H=512f;
    private final int style;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG), glow=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final long start=SystemClock.uptimeMillis();
    private boolean scheduled;
    public VeragramHeaderDrawable(int style){this.style=Math.max(0,Math.min(4,style));}
    @Override public void draw(Canvas c){
        Rect b=getBounds(); if(b.width()<=0||b.height()<=0)return;
        float s=Math.max(b.width()/W,b.height()/H); int save=c.save();
        c.translate(b.left+(b.width()-W*s)/2f,b.top+(b.height()-H*s)/2f); c.scale(s,s);
        float t=(SystemClock.uptimeMillis()-start)/1000f;
        switch(style){case 1:sakura(c,t);break;case 2:violet(c,t);break;case 3:aurora(c,t);break;case 4:wolf(c,t);break;default:crimson(c,t);}
        c.restoreToCount(save);
        if(!scheduled){scheduled=true;scheduleSelf(this,SystemClock.uptimeMillis()+33);}
    }
    @Override public void run(){scheduled=false;invalidateSelf();}
    private void bg(Canvas c,int a,int b){p.setShader(new LinearGradient(0,0,0,H,a,b,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);}
    private void crimson(Canvas c,float t){
        bg(c,0xFF190817,0xFF08030D);
        glow.setShader(new RadialGradient(920,155,250,new int[]{0x99FF2855,0x33D30D45,0},null,Shader.TileMode.CLAMP));c.drawRect(600,0,1280,420,glow);glow.setShader(null);
        p.setColor(0xFFFFE7C4);c.drawCircle(950,166,92,p);p.setColor(0xFF2D0B27);c.drawCircle(1000,190,78,p);
        for(int l=0;l<4;l++){p.setColor(l==0?0xFFE91E4D:l==1?0xFF9C174C:l==2?0xFF681641:0xFF240A28);float cell=52,drift=(t*(7+l*3))%cell;
            for(int i=-2;i<31;i++){float x=i*cell-drift,y=90+l*73+(float)Math.sin(i*1.8+l*2+t*.17)*27;c.drawRect(x,y,x+cell+7,y+39+l*5,p);if((i+l)%3==0)c.drawRect(x+12,y-21,x+44,y+13,p);}}
        p.setColor(0xFF05040A);path.reset();path.moveTo(0,435);path.cubicTo(300,370,370,460,640,408);path.cubicTo(900,360,1130,460,1536,395);path.lineTo(1536,H);path.lineTo(0,H);path.close();c.drawPath(path,p);
        p.setColor(0xFF78153F);c.drawRect(0,455,W,460,p);p.setColor(0xFFEF174B);c.drawRect(770,455,1320,458,p);
    }
    private void sakura(Canvas c,float t){
        bg(c,0xFF090A0D,0xFF000000);p.setColor(0xFF24262B);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(19);
        path.reset();path.moveTo(-40,360);path.cubicTo(290,250,320,80,690,70);path.cubicTo(990,55,1080,220,1580,18);c.drawPath(path,p);
        p.setStrokeWidth(9);path.reset();path.moveTo(260,280);path.cubicTo(400,145,380,45,540,-30);path.moveTo(690,75);path.cubicTo(820,5,850,-45,930,-80);path.moveTo(1030,170);path.cubicTo(1200,95,1210,35,1340,-20);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
        for(int i=0;i<58;i++){float x=(i*131f+(float)Math.sin(i*2.7)*72)%1580-20;float y=30+(i*67f)%350+(float)Math.sin(i+t*.5f)*8;blossom(c,x,y,5+(i%4)*2,i%3==0?0xFFF0F0F0:0xFFBFC1C6);}
        p.setColor(0xFFE8E8EC);for(int i=0;i<25;i++){float x=(i*179f+t*(9+i%4)*5)%1580;float y=(i*81f+t*(8+i%3)*4)%480;c.drawOval(x,y,x+7,y+12,p);}
    }
    private void blossom(Canvas c,float x,float y,float r,int color){p.setColor(color);for(int i=0;i<5;i++){c.save();c.rotate(i*72,x,y);c.drawOval(x-r*.45f,y-r*1.1f,x+r*.45f,y+r*.3f,p);c.restore();}p.setColor(0xFF66676D);c.drawCircle(x,y,Math.max(1.5f,r*.18f),p);}
    private void violet(Canvas c,float t){
        bg(c,0xFF020923,0xFF08011D);p.setColor(0xFF10145D);c.drawRect(0,100,W,390,p);
        p.setColor(0xFF25DFFF);c.drawCircle(430,135,65,p);p.setColor(0xFF071039);c.drawCircle(464,108,61,p);
        for(int i=0;i<12;i++){p.setColor(0xFF6727FF);p.setAlpha(95+(i%3)*45);float y=185+i*16+(float)Math.sin(t*.65+i)*4;c.drawRect(490-i*15,y,1140+i*15,y+4,p);}p.setAlpha(255);
        for(int i=0;i<6;i++){float x=(i*300f+120+(t*(8+i*2))%150)%1600-80;float y=260+(i%2)*48;p.setColor(i%2==0?0xFF4E13A9:0xFF2C0B83);c.drawOval(x-190,y-33,x+190,y+42,p);}
        p.setColor(0xFF09051A);path.reset();path.moveTo(0,390);path.cubicTo(230,320,285,455,480,390);path.cubicTo(710,340,840,450,1030,385);path.cubicTo(1240,310,1380,450,W,365);path.lineTo(W,H);path.lineTo(0,H);path.close();c.drawPath(path,p);
        p.setColor(0xFF26E9FF);for(int i=0;i<28;i++)c.drawCircle((i*173f+37)%1500,(i*59f+21)%300,i%4==0?3.2f:1.7f,p);
    }
    private void aurora(Canvas c,float t){
        bg(c,0xFF031021,0xFF040A22);p.setColor(0xFFBFEFFF);for(int i=0;i<65;i++)c.drawCircle((i*223f+61)%1536,(i*73f+18)%310,i%7==0?2.5f:1.2f,p);
        for(int band=0;band<5;band++){float d=(float)Math.sin(t*.24f+band)*48;path.reset();path.moveTo(-100+d,115+band*18);path.cubicTo(250+d,10+band*24,430+d,245,730+d,115+band*17);path.cubicTo(1020+d,0+band*28,1260+d,35,1650+d,90+band*18);path.lineTo(1650,230+band*20);path.cubicTo(1270,155+band*19,1070,200+band*13,740,246+band*11);path.cubicTo(400,300+band*9,230,175+band*24,-100,240+band*17);path.close();p.setShader(new LinearGradient(0,55,0,320,band%2==0?0x7731F0D0:0x77428CFF,band%2==0?0xCC25C9FF:0xAA6635E8,Shader.TileMode.CLAMP));c.drawPath(path,p);p.setShader(null);}
        p.setColor(0xFF071426);path.reset();path.moveTo(0,385);path.lineTo(190,280);path.lineTo(340,370);path.lineTo(480,255);path.lineTo(650,370);path.lineTo(820,270);path.lineTo(1010,370);path.lineTo(1200,270);path.lineTo(1390,360);path.lineTo(W,285);path.lineTo(W,H);path.lineTo(0,H);path.close();c.drawPath(path,p);p.setColor(0xFF020A15);c.drawRect(0,435,W,H,p);
    }
    private void wolf(Canvas c,float t){
        bg(c,0xFF06162F,0xFF020816);glow.setShader(new RadialGradient(1110,160,300,new int[]{0x886E9FFF,0x22345EAA,0},null,Shader.TileMode.CLAMP));c.drawRect(750,0,W,450,glow);glow.setShader(null);
        p.setColor(0xFFE7F0FF);c.drawCircle(1110,168,145,p);p.setColor(0xFFB7CCE9);c.drawCircle(1065,124,21,p);c.drawCircle(1174,208,27,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(25);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xFF283E62);for(int i=0;i<4;i++){float y=58+i*42;path.reset();path.moveTo(700+(float)Math.sin(t*.2+i)*35,y);path.cubicTo(890,y-32,1010,y+28,1180,y-5);path.cubicTo(1320,y-25,1420,y+20,1590,y-18);c.drawPath(path,p);}p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF142947);path.reset();path.moveTo(0,405);path.lineTo(180,285);path.lineTo(350,400);path.lineTo(535,275);path.lineTo(730,415);path.lineTo(935,290);path.lineTo(1150,405);path.lineTo(1370,300);path.lineTo(W,390);path.lineTo(W,H);path.lineTo(0,H);path.close();c.drawPath(path,p);
        p.setColor(0xFF030914);path.reset();path.moveTo(760,470);path.lineTo(900,430);path.lineTo(1040,444);path.lineTo(1190,408);path.lineTo(1340,446);path.lineTo(W,420);path.lineTo(W,H);path.lineTo(730,H);path.close();c.drawPath(path,p);
        p.setColor(0xFF02050D);path.reset();path.moveTo(860,414);path.cubicTo(835,382,850,342,900,326);path.cubicTo(958,306,1005,327,1040,350);path.cubicTo(1084,372,1120,352,1142,322);path.cubicTo(1155,300,1164,270,1171,239);path.lineTo(1185,210);path.lineTo(1200,238);path.lineTo(1225,182);path.lineTo(1242,245);path.cubicTo(1280,260,1306,285,1318,313);path.cubicTo(1328,348,1292,378,1250,388);path.cubicTo(1190,403,1132,390,1086,412);path.lineTo(1065,469);path.lineTo(1036,469);path.lineTo(1040,410);path.lineTo(988,414);path.lineTo(966,472);path.lineTo(934,472);path.lineTo(947,406);path.cubicTo(915,415,892,421,860,414);path.close();c.drawPath(path,p);
        path.reset();path.moveTo(1168,272);path.cubicTo(1143,231,1134,190,1148,145);path.lineTo(1178,166);path.lineTo(1195,118);path.lineTo(1218,172);path.cubicTo(1245,192,1265,221,1260,250);path.lineTo(1225,279);path.close();c.drawPath(path,p);
        p.setColor(0xFF8BA5CE);p.setStrokeWidth(4);p.setStyle(Paint.Style.STROKE);path.reset();path.moveTo(1188,220);path.cubicTo(1196,197,1209,183,1224,177);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFD9E9FF);for(int i=0;i<22;i++)c.drawCircle((i*181f+75)%1536,(i*61f+23)%270,i%5==0?2.6f:1.2f,p);
    }
    @Override public void setAlpha(int a){p.setAlpha(a);glow.setAlpha(a);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);glow.setColorFilter(f);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}