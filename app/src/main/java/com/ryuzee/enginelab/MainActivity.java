package com.ryuzee.enginelab;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import android.media.AudioTrack;
import android.media.AudioFormat;
import android.media.AudioManager;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(7,12,19), CARD=Color.rgb(15,25,37), CARD2=Color.rgb(21,35,51);
    private static final int BORDER=Color.rgb(39,57,76), CYAN=Color.rgb(49,211,225), MUTED=Color.rgb(139,158,179);
    private TextView rpmValue, speedValue, rpmSmall, gearSmall, gasSmall, engineState, speedHero;
    private TextView brakeButton, clutchButton, startButton, soundButton;
    private LinearLayout gearGrid, vehiclePicker;
    private ThrottleControl throttleControl;
    private final Handler handler=new Handler();
    private final AudioEngine audio=new AudioEngine();
    private String vehicle="MOTOR", gear="N";
    private boolean running=false, brake=false, clutch=false, sound=true;
    private double rpm=0, speed=0, throttle=0;
    private final Runnable ticker=new Runnable(){@Override public void run(){simulate();handler.postDelayed(this,40);}};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
        handler.post(ticker);
    }

    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke); return d;
    }
    private TextView label(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
    private LinearLayout.LayoutParams weight(){return new LinearLayout.LayoutParams(0,-2,1);}
    private void sectionTitle(LinearLayout root,String title){
        TextView t=label(title,12,MUTED,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(22);p.bottomMargin=dp(9);root.addView(t,p);
    }
    private TextView action(String title,int color,int height){
        TextView t=label(title,15,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(8),dp(10),dp(8),dp(10));
        t.setBackground(shape(color,BORDER,17));t.setMinHeight(dp(height));return t;
    }

    private void buildScreen(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);
        LinearLayout page=vertical();page.setPadding(dp(18),dp(12),dp(18),dp(24));page.setBackgroundColor(BG);
        scroll.addView(page);setContentView(scroll);

        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleBox=vertical();
        titleBox.addView(label("RYUZEE",20,Color.WHITE,true));
        TextView subtitle=label("ENGINE LAB  /  SIMULATOR",10,CYAN,true);
        titleBox.addView(subtitle);header.addView(titleBox,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout stateBox=horizontal();stateBox.setGravity(Gravity.CENTER_VERTICAL);
        View dot=new View(this);dot.setBackground(shape(Color.rgb(95,105,118),0,20));
        stateBox.addView(dot,new LinearLayout.LayoutParams(dp(7),dp(7)));
        engineState=label("  ENGINE OFF",10,MUTED,true);stateBox.addView(engineState);
        header.addView(stateBox);page.addView(header);

        LinearLayout stats=horizontal();LinearLayout.LayoutParams statsP=new LinearLayout.LayoutParams(-1,-2);statsP.topMargin=dp(18);page.addView(stats,statsP);
        addStat(stats,"SPEED","0","km/h");addStat(stats,"ENGINE","0","RPM");addStat(stats,"GEAR","N","");addStat(stats,"THROTTLE","0","%");
        speedValue=(TextView)stats.getChildAt(0).findViewWithTag("value");
        rpmSmall=(TextView)stats.getChildAt(1).findViewWithTag("value");
        gearSmall=(TextView)stats.getChildAt(2).findViewWithTag("value");
        gasSmall=(TextView)stats.getChildAt(3).findViewWithTag("value");

        LinearLayout tach=vertical();tach.setPadding(dp(18),dp(16),dp(18),dp(17));tach.setBackground(shape(CARD,BORDER,22));
        LinearLayout.LayoutParams tachP=new LinearLayout.LayoutParams(-1,-2);tachP.topMargin=dp(18);page.addView(tach,tachP);
        LinearLayout tachHead=horizontal();tachHead.setGravity(Gravity.CENTER_VERTICAL);
        tachHead.addView(label("TACHOMETER",11,MUTED,true),new LinearLayout.LayoutParams(0,-2,1));
        tachHead.addView(label("MAX 11,000 RPM",10,MUTED,true));tach.addView(tachHead);
        rpmValue=label("0",48,Color.WHITE,true);LinearLayout.LayoutParams rpmP=new LinearLayout.LayoutParams(-1,-2);rpmP.topMargin=dp(8);tach.addView(rpmValue,rpmP);
        TextView unit=label("REVOLUTIONS PER MINUTE",9,MUTED,true);tach.addView(unit);
        ProgressBar rpmBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);rpmBar.setMax(11000);rpmBar.setProgressTintList(ColorStateList.valueOf(CYAN));rpmBar.setProgressBackgroundTintList(ColorStateList.valueOf(BORDER));
        LinearLayout.LayoutParams barP=new LinearLayout.LayoutParams(-1,dp(5));barP.topMargin=dp(15);tach.addView(rpmBar);tach.setTag(rpmBar);

        sectionTitle(page,"PILIH KENDARAAN");
        vehiclePicker=horizontal();page.addView(vehiclePicker);buildVehiclePicker();

        sectionTitle(page,"THROTTLE");
        LinearLayout gasCard=vertical();gasCard.setPadding(dp(14),dp(13),dp(14),dp(13));gasCard.setBackground(shape(CARD,BORDER,20));page.addView(gasCard);
        LinearLayout gasHead=horizontal();gasHead.addView(label("ACCELERATOR",11,MUTED,true),new LinearLayout.LayoutParams(0,-2,1));
        gasHead.addView(label("PRESS & HOLD",10,CYAN,true));gasCard.addView(gasHead);
        throttleControl=new ThrottleControl();LinearLayout.LayoutParams tcP=new LinearLayout.LayoutParams(-1,dp(112));tcP.topMargin=dp(10);gasCard.addView(throttleControl,tcP);
        TextView gasHelp=label("Tahan untuk menambah gas • Lepas untuk kembali ke 0%",9,MUTED,false);gasHelp.setGravity(Gravity.CENTER);LinearLayout.LayoutParams ghP=new LinearLayout.LayoutParams(-1,-2);ghP.topMargin=dp(7);gasCard.addView(gasHelp);

        sectionTitle(page,"KONTROL KENDARAAN");
        LinearLayout pedals=horizontal();page.addView(pedals);
        brakeButton=action("TAP & HOLD\nREM",Color.rgb(91,35,49),78);pedals.addView(brakeButton,weight());bindPedal(brakeButton,true);
        clutchButton=action("TAP & HOLD\nKOPLING",Color.rgb(28,65,94),78);
        LinearLayout.LayoutParams clutchP=weight();clutchP.leftMargin=dp(10);pedals.addView(clutchButton,clutchP);bindPedal(clutchButton,false);

        sectionTitle(page,"TRANSMISI");
        LinearLayout gearPanel=vertical();gearPanel.setPadding(dp(10),dp(8),dp(10),dp(8));gearPanel.setBackground(shape(CARD,BORDER,18));page.addView(gearPanel);
        gearGrid=gearPanel;buildGears();

        LinearLayout mainActions=horizontal();LinearLayout.LayoutParams mainP=new LinearLayout.LayoutParams(-1,-2);mainP.topMargin=dp(14);page.addView(mainActions,mainP);
        startButton=action("▶   START ENGINE",Color.rgb(13,105,78),58);mainActions.addView(startButton,weight());
        startButton.setOnClickListener(v->{if(!running){running=true;rpm=Math.max(950,rpm);engineState.setText("  ENGINE ON");engineState.setTextColor(CYAN);startButton.setText("■   STOP ENGINE");}else if(speed<1){running=false;rpm=0;engineState.setText("  ENGINE OFF");engineState.setTextColor(MUTED);startButton.setText("▶   START ENGINE");}});
        TextView reset=action("RESET",Color.rgb(48,59,73),58);LinearLayout.LayoutParams resetP=weight();resetP.leftMargin=dp(10);mainActions.addView(reset,resetP);
        reset.setOnClickListener(v->{running=false;rpm=0;speed=0;throttle=0;gear="N";throttle=0;if(throttleControl!=null)throttleControl.invalidate();engineState.setText("  ENGINE OFF");engineState.setTextColor(MUTED);startButton.setText("▶   START ENGINE");buildGears();});

        soundButton=action("♫   ENGINE SOUND  •  ON",Color.rgb(20,48,64),52);LinearLayout.LayoutParams soundP=new LinearLayout.LayoutParams(-1,-2);soundP.topMargin=dp(14);page.addView(soundButton,soundP);
        soundButton.setOnClickListener(v->{sound=!sound;soundButton.setText(sound?"♫   ENGINE SOUND  •  ON":"♫   ENGINE SOUND  •  OFF");});

        TextView hint=label("Tahan rem atau kopling untuk mengaktifkan. Untuk pindah gigi, tarik kopling terlebih dahulu. Suara saat ini masih berupa sintesis; rekaman mesin asli akan dipasang setelah paket audio berlisensi siap.",10,MUTED,false);
        hint.setLineSpacing(dp(3),1f);LinearLayout.LayoutParams hintP=new LinearLayout.LayoutParams(-1,-2);hintP.topMargin=dp(14);page.addView(hint);
    }

    private void addStat(LinearLayout row,String title,String value,String unit){
        LinearLayout box=vertical();box.setPadding(dp(9),dp(11),dp(7),dp(10));box.setBackground(shape(CARD,BORDER,15));
        TextView cap=label(title,9,MUTED,true);box.addView(cap);
        LinearLayout val=horizontal();val.setGravity(Gravity.BOTTOM);TextView number=label(value,18,Color.WHITE,true);number.setTag("value");val.addView(number);
        if(!unit.isEmpty()){TextView u=label(" "+unit,8,MUTED,true);val.addView(u);}
        LinearLayout.LayoutParams vP=new LinearLayout.LayoutParams(-1,-2);vP.topMargin=dp(5);box.addView(val);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);row.addView(box,p);
    }
    private void buildVehiclePicker(){
        vehiclePicker.removeAllViews();String[] names={"MOTOR","MOBIL","TRUK"};
        for(String name:names){boolean selected=(name.equals("MOTOR")&&vehicle.equals("MOTOR"))||(name.equals("MOBIL")&&vehicle.equals("MOBIL BENSIN"))||(name.equals("TRUK")&&vehicle.equals("TRUK DIESEL"));
            TextView b=action(name,selected?Color.rgb(13,91,111):CARD2,43);b.setTextSize(11);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);vehiclePicker.addView(b,p);
            b.setOnClickListener(v->{vehicle=name.equals("MOTOR")?"MOTOR":name.equals("MOBIL")?"MOBIL BENSIN":"TRUK DIESEL";gear="N";buildVehiclePicker();buildGears();});
        }
    }
    private void bindPedal(TextView button,boolean isBrake){
        button.setOnTouchListener((v,e)->{int a=e.getActionMasked();
            if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){if(isBrake)brake=true;else clutch=true;button.setBackground(shape(isBrake?Color.rgb(145,43,59):Color.rgb(24,100,130),CYAN,17));return true;}
            if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_POINTER_UP){if(isBrake)brake=false;else clutch=false;button.setBackground(shape(isBrake?Color.rgb(91,35,49):Color.rgb(28,65,94),BORDER,17));return true;}
            return true;
        });
    }
    private void buildGears(){
        if(gearGrid==null)return;gearGrid.removeAllViews();
        String[] values=vehicle.equals("MOTOR")?new String[]{"1","N","2","3","4","5","6"}:vehicle.equals("MOBIL BENSIN")?new String[]{"R","N","1","2","3","4","5","6"}:new String[]{"R","N","1","2","3","4","5","6"};
        int columns=4;
        for(int i=0;i<values.length;i+=columns){LinearLayout line=horizontal();gearGrid.addView(line);
            for(int j=i;j<Math.min(i+columns,values.length);j++){String value=values[j];TextView b=action(value,value.equals(gear)?Color.rgb(13,96,119):CARD2,49);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),dp(3),dp(3),dp(3));line.addView(b,p);
                b.setOnClickListener(v->{if(!value.equals("N")&&!clutch){Toast.makeText(this,"Tarik kopling dulu",Toast.LENGTH_SHORT).show();return;}gear=value;buildGears();});
            }
        }
    }
    private void simulate(){
        double dt=.04;if(!throttleControl.isPressedGas())throttle=Math.max(0,throttle-2.8*dt);double ratio=gear.equals("N")?0:gear.equals("R")?3.0:gear.equals("1")?3.0:gear.equals("2")?2.05:gear.equals("3")?1.55:gear.equals("4")?1.25:gear.equals("5")?1.05:.9;
        if(running){
            double target=850+throttle*9000;
            if(ratio>0&&!clutch&&speed>2)target=target*.3+Math.max(850,speed*ratio*45)*.7;
            if(ratio>0&&!clutch&&speed<1&&throttle<.1){rpm=Math.max(0,rpm-220*dt);if(rpm<450){running=false;rpm=0;engineState.setText("  ENGINE STALLED");engineState.setTextColor(Color.rgb(255,155,110));startButton.setText("▶   START ENGINE");}}
            else rpm+=(target-rpm)*(target>rpm?.085:.14);
            rpm=Math.max(0,Math.min(11000,rpm));
            if(ratio>0&&!clutch){double direction=gear.equals("R")?-1:1;double acceleration=(throttle*1.15-(brake?2.8:0)-.08)/(1+ratio*.12);speed+=direction*acceleration*dt*8;if(gear.equals("R")&&speed>0)speed=0;if(!gear.equals("R")&&speed<0)speed=0;}
            else speed=Math.max(0,speed-(brake?3.2:0)*dt);
        }else{rpm=Math.max(0,rpm-250*dt);speed=Math.max(0,speed-1.8*dt);}
        if(throttleControl!=null)throttleControl.invalidate();\n        rpmValue.setText(String.format(Locale.US,"%,.0f",rpm));
        speedValue.setText(String.format(Locale.US,"%.0f",Math.abs(speed)));
        rpmSmall.setText(String.format(Locale.US,"%.0f",rpm));
        gearSmall.setText(gear);
        gasSmall.setText(String.format(Locale.US,"%.0f",throttle*100));
        ProgressBar bar=(ProgressBar)((LinearLayout)rpmValue.getParent()).getTag();
        if(bar!=null)bar.setProgress((int)rpm);
        if(sound)audio.update(rpm,running,vehicle);else audio.update(0,false,vehicle);
    }
    private class ThrottleControl extends View {
        private final Paint p=new Paint(3);private final RectF track=new RectF();private boolean pressed=false;private float downY;
        ThrottleControl(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setBackground(shape(CARD2,BORDER,17));setContentDescription("Gas, tekan dan tahan untuk menambah akselerasi. Lepaskan untuk kembali otomatis.");}
        boolean isPressedGas(){return pressed;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();float left=dp(16),right=w-dp(16),top=dp(12),bottom=h-dp(12);
            p.setColor(Color.rgb(31,48,65));p.setStyle(Paint.Style.FILL);c.drawRoundRect(left,top,right,bottom,dp(13),dp(13),p);
            float fill=(float)throttle;p.setColor(CYAN);c.drawRoundRect(left,top,right,top+(bottom-top)*fill,dp(13),dp(13),p);
            p.setColor(Color.WHITE);p.setTextSize(dp(15));p.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);
            String txt=String.format(Locale.US,"%.0f%%",throttle*100);c.drawText(txt,w/2,h/2+dp(5),p);
            p.setTextSize(dp(9));p.setColor(Color.rgb(205,220,232));c.drawText(pressed?"GAS DITAHAN":"SENTUH & TAHAN",w/2,bottom-dp(7),p);
        }
        private void updateFrom(float y){float usable=Math.max(1,getHeight()-dp(24));throttle=Math.max(0,Math.min(1,(getHeight()-dp(12)-y)/usable));invalidate();}
        @Override public boolean onTouchEvent(MotionEvent e){switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN: pressed=true;updateFrom(e.getY());return true;
            case MotionEvent.ACTION_MOVE:updateFrom(e.getY());return true;
            case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:pressed=false;performClick();invalidate();return true;
            default:return true;}}
        @Override public boolean performClick(){super.performClick();return true;}
    }

    @Override protected void onDestroy(){handler.removeCallbacks(ticker);audio.close();super.onDestroy();}

    private class AudioEngine{
        private AudioTrack track;private Thread worker;private volatile boolean active=true;private volatile double frequency=0,volume=0;private final int sampleRate=22050;
        AudioEngine(){
            try{int min=AudioTrack.getMinBufferSize(sampleRate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
                track=new AudioTrack(AudioManager.STREAM_MUSIC,sampleRate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096),AudioTrack.MODE_STREAM);track.play();
                worker=new Thread(()->{short[] data=new short[512];double phase=0;while(active){double f=frequency,v=volume;for(int i=0;i<data.length;i++){phase+=2*Math.PI*f/sampleRate;if(phase>2*Math.PI)phase-=2*Math.PI;double fundamental=Math.sin(phase);double harmonics=.28*Math.sin(phase*2)+.12*Math.sin(phase*3);data[i]=(short)(Math.max(-1,Math.min(1,(fundamental+harmonics)*v))*9000);}if(track!=null)track.write(data,0,data.length);}},"EngineLab-Audio");
                worker.setDaemon(true);worker.start();
            }catch(Exception ignored){}
        }
        void update(double value,boolean on,String type){frequency=on?Math.max(25,value/60*(type.equals("MOTOR")?1.0:type.equals("MOBIL BENSIN")?1.7:1.25)):0;volume=on?.08+(value/11000)*.22:0;}
        void close(){active=false;try{if(worker!=null)worker.join(250);if(track!=null){track.pause();track.flush();track.release();}}catch(Exception ignored){}}
    }
}
