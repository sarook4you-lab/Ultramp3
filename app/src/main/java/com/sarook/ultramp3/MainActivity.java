package com.sarook.ultramp3;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.net.Uri;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int[] skins = {0,1,2};
    private int skin=0, current=0;
    private final ArrayList<Uri> songs = new ArrayList<>();
    private final ArrayList<String> names = new ArrayList<>();
    private MediaPlayer player;
    private Equalizer equalizer;
    private TextView title, status, time, skinName;
    private SeekBar seek;
    private LinearLayout root, playlist;
    private final Handler handler = new Handler();
    private boolean dragging=false;
    private final int[][] palettes = {
        {Color.rgb(8,8,10), Color.rgb(35,35,39), Color.rgb(255,65,20), Color.rgb(174,255,0), Color.WHITE},
        {Color.rgb(5,18,28), Color.rgb(20,52,68), Color.rgb(0,190,255), Color.rgb(0,255,170), Color.WHITE},
        {Color.rgb(25,8,10), Color.rgb(65,20,25), Color.rgb(255,190,30), Color.rgb(255,225,70), Color.WHITE}
    };

    @Override public void onCreate(Bundle b){ super.onCreate(b); build(); handler.post(tick); }
    private GradientDrawable bg(int color,int stroke){ GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{color,Color.BLACK}); d.setCornerRadius(12); d.setStroke(2,stroke); return d; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setGravity(Gravity.CENTER_VERTICAL); return t; }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(12); b.setAllCaps(false); b.setBackground(bg(0xff202024,0xff777777)); return b; }
    private void build(){
        int[] p=palettes[skin]; root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(10,8,10,8); root.setBackgroundColor(p[0]);
        TextView header=text("♫  UltraMP3  •  Symbian Edition",23,p[2],true); header.setGravity(Gravity.CENTER); header.setPadding(4,10,4,10); header.setBackground(bg(p[1],p[2])); root.addView(header,new LinearLayout.LayoutParams(-1,58));
        LinearLayout info=new LinearLayout(this); info.setPadding(12,12,12,12); info.setGravity(Gravity.CENTER_VERTICAL); info.setBackground(bg(p[1],p[2]));
        TextView disc=text("♫",58,p[3],true); disc.setGravity(Gravity.CENTER); info.addView(disc,new LinearLayout.LayoutParams(90,100));
        LinearLayout meta=new LinearLayout(this); meta.setOrientation(LinearLayout.VERTICAL); title=text("No song selected",18,p[4],true); meta.addView(title); status=text("Open a music file to start",12,p[3],false); meta.addView(status); time=text("00:00 / 00:00",14,p[4],true); meta.addView(time); info.addView(meta,new LinearLayout.LayoutParams(0,100,1)); root.addView(info,space(12));
        seek=new SeekBar(this); seek.setMax(1000); root.addView(seek); seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){dragging=true;} public void onStopTrackingTouch(SeekBar s){dragging=false;if(player!=null)player.seekTo((int)(player.getDuration()*s.getProgress()/1000f));} public void onProgressChanged(SeekBar s,int v,boolean u){}});
        LinearLayout controls=new LinearLayout(this); controls.setGravity(Gravity.CENTER); controls.setBackground(bg(p[1],p[2])); String[] labels={"|◀","▶ / ❚❚","▶|","■","↻"}; for(int i=0;i<labels.length;i++){final int n=i; Button b=button(labels[i]); controls.addView(b,new LinearLayout.LayoutParams(0,62,1)); b.setOnClickListener(v->{if(n==0)playIndex(Math.max(0,current-1));else if(n==1)toggle();else if(n==2)playIndex(Math.min(songs.size()-1,current+1));else if(n==3)stop();else if(player!=null){player.seekTo(0);}});} root.addView(controls,space(10));
        TextView eqHead=text("EQUALIZER   •   BASS / TREBLE",15,p[2],true); eqHead.setPadding(8,8,8,4); root.addView(eqHead);
        LinearLayout eq=new LinearLayout(this); eq.setGravity(Gravity.CENTER); eq.setBackground(bg(p[1],p[2])); String[] bands={"60","170","310","600","1K","3K","6K","12K"}; for(String band:bands){LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);col.setGravity(Gravity.CENTER);SeekBar bar=new SeekBar(this);bar.setMax(100);bar.setProgress(65);bar.setRotation(-90);col.addView(bar,new LinearLayout.LayoutParams(70,48));TextView lab=text(band,10,p[4],true);lab.setGravity(Gravity.CENTER);col.addView(lab);eq.addView(col,new LinearLayout.LayoutParams(0,85,1));} root.addView(eq,space(8));
        LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); TextView pl=text("PLAYLIST",16,p[2],true); row.addView(pl,new LinearLayout.LayoutParams(0,42,1)); Button add=button("+ ADD MP3"); row.addView(add); add.setOnClickListener(v->pick()); root.addView(row);
        ScrollView scroll=new ScrollView(this); playlist=new LinearLayout(this); playlist.setOrientation(LinearLayout.VERTICAL); playlist.setPadding(4,4,4,4); playlist.setBackground(bg(p[1],p[2])); scroll.addView(playlist); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=new LinearLayout(this); Button skinsBtn=button("SKINS"); skinName=text("Skin: Classic",12,p[4],true); skinName.setGravity(Gravity.CENTER); Button exit=button("EXIT"); bottom.addView(skinsBtn,new LinearLayout.LayoutParams(0,48,1));bottom.addView(skinName,new LinearLayout.LayoutParams(0,48,1));bottom.addView(exit,new LinearLayout.LayoutParams(0,48,1)); skinsBtn.setOnClickListener(v->{skin=(skin+1)%3;build();});exit.setOnClickListener(v->finish());root.addView(bottom); setContentView(root); refreshList();
    }
    private LinearLayout.LayoutParams space(int top){LinearLayout.LayoutParams x=new LinearLayout.LayoutParams(-1,-2);x.topMargin=top;return x;}
    private void pick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,11);}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==11&&c==RESULT_OK&&d!=null&&d.getData()!=null){Uri u=d.getData();getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);songs.add(u);String n=u.getLastPathSegment();if(n==null)n="Audio track";int slash=n.lastIndexOf('/');if(slash>=0)n=n.substring(slash+1);names.add(n);refreshList();if(songs.size()==1)playIndex(0);}}
    private void refreshList(){if(playlist==null)return;playlist.removeAllViews();if(names.isEmpty()){TextView empty=text("No tracks yet. Tap + ADD MP3",14,Color.LTGRAY,false);empty.setPadding(12,18,12,18);playlist.addView(empty);return;}for(int i=0;i<names.size();i++){final int ix=i;TextView item=text(String.format(Locale.getDefault(),"%02d   %s",i+1,names.get(i)),14,Color.WHITE,false);item.setPadding(10,10,10,10);if(i==current)item.setTextColor(palettes[skin][3]);playlist.addView(item);item.setOnClickListener(v->playIndex(ix));}}
    private void playIndex(int i){if(i<0||i>=songs.size())return;try{if(player!=null){player.release();player=null;}if(equalizer!=null){equalizer.release();equalizer=null;}current=i;player=new MediaPlayer();player.setDataSource(this,songs.get(i));player.setOnPreparedListener(mp->{mp.start();title.setText(names.get(current));status.setText("Playing  •  MP3 / Local audio");try{equalizer=new Equalizer(0,mp.getAudioSessionId());equalizer.setEnabled(true);}catch(Exception ignored){}refreshList();});player.setOnCompletionListener(mp->playIndex((current+1)%songs.size()));player.prepareAsync();}catch(Exception e){status.setText("Cannot play this audio file");}}
    private void toggle(){if(player==null){if(!songs.isEmpty())playIndex(current);return;}if(player.isPlaying()){player.pause();status.setText("Paused");}else{player.start();status.setText("Playing");}}
    private void stop(){if(player!=null){player.pause();player.seekTo(0);status.setText("Stopped");}}
    private final Runnable tick=new Runnable(){public void run(){if(player!=null&&player.isPlaying()){int pos=player.getCurrentPosition(),dur=player.getDuration();if(!dragging){seek.setProgress(dur>0?(int)(1000f*pos/dur):0);}time.setText(fmt(pos)+" / "+fmt(dur));}handler.postDelayed(this,500);}};
    private String fmt(int ms){int s=ms/1000;return String.format(Locale.getDefault(),"%02d:%02d",s/60,s%60);}
    @Override protected void onDestroy(){handler.removeCallbacks(tick);if(player!=null)player.release();if(equalizer!=null)equalizer.release();super.onDestroy();}
}
