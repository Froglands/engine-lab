package com.ryuzee.enginelab;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.media.AudioTrack;
import android.media.AudioFormat;
import android.media.AudioManager;
import java.util.Locale;

public class MainActivity extends Activity {
    final int BG=Color.rgb(8,13,20), PANEL=Color.rgb(17,27,40), LINE=Color.rgb(38,56,75), CYAN=Color.rgb(55,215,232), MUTED=Color.rgb(141,163,185);
    TextView rpmText,speedText,gearText,throttleText,status;
    SeekBar gas; LinearLayout gears; String vehicle="MOTOR",gear="N"; boolean running=false,clutch=false,brake=false,sound=true;
    double rpm=0,speed=0,throttle=0; Handler handler=new Handler(); AudioEngine audio;
    Runnable loop=new Runnable(){public void run(){step();handler.postDelayed(this,40);}};
    public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);audio=new AudioEngine();buildUI();handler.post(loop);}
    int dp(float x){return (int)(x*getResources().getDisplayMetrics().density);}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    GradientDrawable bg(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(14));d.setStroke(dp(1),stroke);return d;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);return l;}
    TextView button(String s,int color){TextView b=text(s,16,Color.WHITE,true);b.setGravity(17);b.setPadding(dp(8),dp(15),dp(8),dp(15));b.setBackground(bg(color,LINE));return b;}
    void buildUI(){
      ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout page=column();page.setPadding(dp(14),dp(18),dp(14),dp(22));page.setBackgroundColor(BG);scroll.addView(page);setContentView(scroll);
      LinearLayout head=row();TextView brand=text("RYUZEE ENGINE LAB",18,CYAN,true);head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));status=text("ENGINE OFFLINE",11,MUTED,true);head.addView(status);page.addView(head);
      LinearLayout stats=row();addStat(stats,"SPEED","0 km/h");addStat(stats,"RPM","0");addStat(stats,"GEAR","N");addStat(stats,"GAS","0%");page.addView(stats);
      TextView label=text("TACHOMETER",11,MUTED,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(20);page.addView(label,lp);
      rpmText=text("0 RPM",40,Color.WHITE,true);page.addView(rpmText);page.addView(text("RPM ENGINE • LIMIT 11.000",10,MUTED,false));
      TextView typ=text("JENIS KENDARAAN",11,MUTED,true);lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(18);page.addView(typ,lp);
      Spinner spinner=new Spinner(this);String[] opts={"MOTOR","MOBIL BENSIN","TRUK DIESEL"};ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,opts);spinner.setAdapter(ad);page.addView(spinner);spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?>p){} public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){vehicle=opts[pos];gear="N";makeGears();}});
      page.addView(text("GAS / THROTTLE",12,MUTED,true));gas=new SeekBar(this);gas.setMax(100);gas.setProgress(0);page.addView(gas);
      gas.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){throttle=p/100.0;if(throttleText!=null)throttleText.setText(p+"%");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
      LinearLayout controls=row();lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);page.addView(controls,lp);
      TextView br=button("TAHAN REM",Color.rgb(100,35,48));controls.addView(br,new LinearLayout.LayoutParams(0,dp(76),1));bindHold(br,1);
      TextView cl=button("TARIK KOPLING",Color.rgb(31,62,91));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(76),1);cp.leftMargin=dp(8);controls.addView(cl,cp);bindHold(cl,2);
      TextView gearTitle=text("POLA TRANSMISI",12,MUTED,true);lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(18);page.addView(gearTitle,lp);
      gears=column();page.addView(gears);makeGears();
      LinearLayout actions=row();lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);page.addView(actions,lp);
      TextView start=button("START / STOP",Color.rgb(17,91,69));actions.addView(start,new LinearLayout.LayoutParams(0,dp(55),1));start.setOnClickListener(v->{if(!running){running=true;rpm=Math.max(1100,rpm);status.setText("ENGINE RUNNING");}else if(speed<1){running=false;rpm=0;status.setText("ENGINE OFFLINE");}});
      TextView reset=button("RESET",Color.rgb(60,67,78));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(55),1);rp.leftMargin=dp(8);actions.addView(reset,rp);reset.setOnClickListener(v->{running=false;rpm=0;speed=0;throttle=0;gas.setProgress(0);gear="N";status.setText("ENGINE OFFLINE");makeGears();});
      TextView note=text("Multi-touch native: tahan kopling lalu sentuh gigi, atau tahan rem sambil mengatur gas. Suara saat ini berupa engine synthesis; rekaman mesin asli per kendaraan perlu ditambahkan sebagai paket audio.",11,MUTED,false);lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(16);page.addView(note,lp);
      TextView soundBtn=button("SOUND: ON",Color.rgb(25,48,65));lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(10);page.addView(soundBtn,lp);soundBtn.setOnClickListener(v->{sound=!sound;soundBtn.setText("SOUND: "+(sound?"ON":"OFF"));});
      speedText=(TextView)stats.getChildAt(0).findViewWithTag("value");gearText=(TextView)stats.getChildAt(2).findViewWithTag("value");throttleText=(TextView)stats.getChildAt(3).findViewWithTag("value");
    }
    LinearLayout statsRef;
    void addStat(LinearLayout row,String title,String val){LinearLayout c=column();c.setPadding(dp(6),dp(10),dp(6),dp(10));c.setBackground(bg(PANEL,LINE));TextView a=text(title,9,MUTED,true),b=text(val,15,Color.WHITE,true);b.setTag("value");c.addView(a);c.addView(b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),0,dp(2),0);row.addView(c,p);}
    void bindHold(TextView v,int which){v.setOnTouchListener((view,e)->{int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){if(which==1)brake=true;else clutch=true;v.setBackground(bg(which==1?Color.rgb(145,43,58):Color.rgb(26,92,121),CYAN));return true;}if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_POINTER_UP){if(which==1)brake=false;else clutch=false;v.setBackground(bg(which==1?Color.rgb(100,35,48):Color.rgb(31,62,91),LINE));return true;}return true;});}
    void makeGears(){if(gears==null)return;gears.removeAllViews();String[] list=vehicle.equals("MOTOR")?new String[]{"1","N","2","3","4","5","6"}:vehicle.equals("MOBIL BENSIN")?new String[]{"1","3","5","2","4","R"}:new String[]{"R","2","4","1","3","5"};int cols=vehicle.equals("MOTOR")?4:3;for(int i=0;i<list.length;i+=cols){LinearLayout line=row();gears.addView(line);for(int j=i;j<Math.min(i+cols,list.length);j++){String g=list[j];TextView b=button(g,gear.equals(g)?Color.rgb(18,96,120):Color.rgb(26,43,61));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(54),1);p.setMargins(dp(3),dp(4),dp(3),dp(4));line.addView(b,p);b.setOnClickListener(v->{if(!g.equals("N")&&!clutch){status.setText("TARIK KOPLING DULU");return;}gear=g;makeGears();});}}}
    void step(){double dt=.04,ratio=gear.equals("N")?0:gear.equals("R")?3.1:gear.equals("1")?3:gear.equals("2")?2.05:gear.equals("3")?1.55:gear.equals("4")?1.25:gear.equals("5")?1.05:.9;
      if(running){double target=850+throttle*9000;if(ratio>0&&!clutch&&speed>2)target=target*.3+Math.max(850,speed*(gear.equals("1")?190:gear.equals("2")?125:gear.equals("3")?98:gear.equals("4")?80:gear.equals("5")?68:65))*.7;
       if(ratio>0&&!clutch&&speed<2&&throttle<.12){rpm-=190*dt;if(rpm<450){rpm=0;running=false;status.setText("ENGINE STALL");}}else rpm+=(target-rpm)*(target>rpm?.09:.13);
       rpm=Math.max(0,Math.min(11000,rpm));if(ratio>0&&!clutch){double dir=gear.equals("R")?-1:1;speed+=dir*(throttle*.95-(brake?2.4:0)-.07)/(1+ratio*.16)*dt*8.5;if(gear.equals("R")&&speed>0)speed=0;if(!gear.equals("R")&&speed<0)speed=0;}else speed=Math.max(0,speed-(brake?3:0)*dt);
      }else{rpm=Math.max(0,rpm-220*dt);speed=Math.max(0,speed-1.8*dt);}
      rpmText.setText(String.format(Locale.US,"%,.0f RPM",rpm));if(speedText!=null)speedText.setText(String.format(Locale.US,"%.0f km/h",speed));if(gearText!=null)gearText.setText(gear);if(throttleText!=null)throttleText.setText(String.format(Locale.US,"%.0f%%",throttle*100));if(sound)audio.update(rpm,running,vehicle);else audio.update(0,false,vehicle);
    }
    protected void onDestroy(){handler.removeCallbacks(loop);audio.close();super.onDestroy();}
    class AudioEngine{
      AudioTrack track;Thread thread;volatile boolean active=true;volatile double frequency=0,level=0;int rate=22050;
      AudioEngine(){try{int min=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);track=new AudioTrack(AudioManager.STREAM_MUSIC,rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096),AudioTrack.MODE_STREAM);track.play();thread=new Thread(()->{short[] buf=new short[512];double phase=0;while(active){double f=frequency,a=level;for(int i=0;i<buf.length;i++){phase+=2*Math.PI*f/rate;if(phase>2*Math.PI)phase-=2*Math.PI;double saw=2*(phase/(2*Math.PI))-1;double pulse=Math.sin(phase)+.28*Math.sin(phase*2)+.12*Math.sin(phase*3);buf[i]=(short)(Math.max(-1,Math.min(1,(saw*.35+pulse*.65)*a))*5000);}if(track!=null)track.write(buf,0,buf.length);}},"EngineAudio");thread.setDaemon(true);thread.start();}catch(Exception ignored){}}
      void update(double r,boolean on,String v){frequency=on?Math.max(25,r/60*(v.equals("MOTOR")?1:2)):0;level=on?.08+(r/11000)*.18:0;}
      void close(){active=false;try{if(thread!=null)thread.join(200);if(track!=null){track.pause();track.flush();track.release();}}catch(Exception ignored){}}
    }
}