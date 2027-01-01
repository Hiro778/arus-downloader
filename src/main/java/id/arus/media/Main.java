package id.arus.media;

import android.animation.ValueAnimator;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.text.*;
import android.content.ClipboardManager;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
import org.json.*;
import static android.view.ViewGroup.LayoutParams.*;

public class Main extends GlassScreen {
    static final String[] VIDEO={"Terbaik","2160p","1440p","1080p","720p","480p","360p"};
    static final String[] AUDIO={"320 kbps","256 kbps","192 kbps","128 kbps","96 kbps"};
    int videoIndex=0,audioIndex=2;
    final String spotifyGuide="Unduh di aplikasi Spotify. Album dan playlist perlu Premium. Untuk satu lagu, masukkan ke playlist dulu. Podcast bisa diunduh gratis.";
    Segments source,format;
    Switch parallel;
    EditText input;
    TextView count,quality,go,clear,error,cancelBatch,offline;
    LinearLayout multi,options;
    LinearLayout list,action;
    ProgressBar busy;
    final ArrayList<LiveRow> live=new ArrayList<>();
    final SharedPreferences.OnSharedPreferenceChangeListener changed=(p,k)->render();
    String selected(){return format.index==1?AUDIO[audioIndex]:VIDEO[videoIndex];}
    boolean spotify(){return source.index==2;}
    boolean instagram(){return source.index==3;}
    boolean facebook(){return source.index==4;}
    String platform(){return SOURCES[source.index];}

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        screen();
        LinearLayout header=row(page,0);
        ImageView mark=put(header,new ImageView(this),46,46,0,0);
        mark.setImageResource(R.drawable.logo);
        TextView brand=label(header,"Arus",34,INK);
        brand.setPadding(dp(12),0,0,0);brand.setTypeface(bold);
        ImageButton info=tool(header,R.drawable.info,"Tentang Arus",v->about());
        surface(info,24,0xacffffff);

        Glass links=new Glass(24);
        source=add(links,new Segments(true,v->mode()),0);
        LinearLayout entry=add(links,new LinearLayout(this),16);
        entry.setOrientation(LinearLayout.VERTICAL);
        entry.setBackground(shape(20,0xbfffffff,0xe6ffffff));
        pad(entry,12,6);
        LinearLayout field=row(entry,0);
        field.setGravity(Gravity.TOP);
        ImageView link=put(field,new ImageView(this),24,48,0,0);
        link.setImageDrawable(icon(R.drawable.link,22,SUB));
        link.setScaleType(ImageView.ScaleType.CENTER);
        input=put(field,new EditText(this),0,WRAP_CONTENT,1,0);
        input.setGravity(Gravity.TOP);input.setTextSize(16);
        input.setTextColor(INK);input.setHintTextColor(0xff506184);
        input.setBackground(null);
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);input.setMaxLines(5);
        input.setPadding(dp(10),dp(13),0,dp(6));
        input.setOnFocusChangeListener((v,focus)->entry.setBackground(shape(20,0xbfffffff,focus?0xee467dff:0xe6ffffff)));
        LinearLayout tools=row(entry,2);
        TextView paste=put(tools,text("Tempel",15,BLUE,medium),WRAP_CONTENT,48,0,0);
        paste.setGravity(Gravity.CENTER);pad(paste,8,0);
        leading(paste,R.drawable.paste,18,BLUE);
        tap(paste,20,v->paste());
        count=label(tools,"",13,SUB);count.setGravity(Gravity.END);
        ImageButton reset=tool(tools,R.drawable.close,"Kosongkan link",v->input.setText(""));
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){
                String value=s.toString().trim();
                reset.setVisibility(value.isEmpty()?View.GONE:View.VISIBLE);
                count.setText(value.isEmpty()?"":value.split("\\s+").length+" link");
                error.setVisibility(View.GONE);
            }
        });
        error=add(links,text("",14,0xff951334,medium),0);
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        pad(error,4,6);
        multi=row(links,12);
        multi.setMinimumHeight(dp(52));
        LinearLayout caption=put(multi,new LinearLayout(this),0,WRAP_CONTENT,1,0);
        caption.setOrientation(LinearLayout.VERTICAL);pad(caption,4,0);
        add(caption,text("Mode paralel",16,INK,medium),0);
        add(caption,text("3 link sekaligus, satu folder",13,SUB,null),3);
        parallel=put(multi,new Switch(this),WRAP_CONTENT,48,0,0);
        parallel.setContentDescription("Mode paralel");
        parallel.setThumbTintList(ColorStateList.valueOf(WHITE));
        parallel.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{0xff235be6,0xff8399bf}));
        parallel.setSwitchMinWidth(dp(49));
        parallel.setOnCheckedChangeListener((v,on)->hint());
        tap(caption,12,v->parallel.toggle());

        offline=add(links,text(spotifyGuide,14,SUB,null),12);
        offline.setLineSpacing(dp(3),1);
        pad(offline,5,4);
        options=new Glass(16);
        options.setPadding(dp(20),dp(14),dp(16),dp(8));
        LinearLayout choose=row(options,0);
        label(choose,"Format",16,INK);
        int width=getResources().getConfiguration().screenWidthDp;
        format=put(choose,new Segments(false,v->{
            quality.setText(selected());
            quality.setAlpha(.35f);quality.animate().alpha(1).setDuration(160);
        }),Math.min(224,Math.max(150,width-166)),WRAP_CONTENT,0,0);
        divider(options,12);
        LinearLayout pick=row(options,4);
        pick.setMinimumHeight(dp(52));
        label(pick,"Kualitas",16,INK);
        quality=put(pick,text(selected(),16,BLUE,medium),WRAP_CONTENT,WRAP_CONTENT,0,0);
        quality.setCompoundDrawables(null,null,icon(R.drawable.down,19,BLUE),null);
        quality.setCompoundDrawablePadding(dp(7));
        tap(pick,12,v->qualities());

        action=row(page,20);
        action.setGravity(Gravity.CENTER);action.setMinimumHeight(dp(60));pad(action,16,10);
        GradientDrawable fill=shape(30,BLUE,0x99ffffff);
        fill.setColors(new int[]{0xff276cfa,0xff1644d9});fill.setOrientation(GradientDrawable.Orientation.TL_BR);
        action.setBackground(fill);action.setElevation(dp(7));action.setOutlineSpotShadowColor(0xff103bd6);
        busy=put(action,new ProgressBar(this,null,android.R.attr.progressBarStyleSmall),24,24,0,0);
        busy.setIndeterminateTintList(ColorStateList.valueOf(WHITE));
        go=put(action,text("Unduh sekarang",18,WHITE,medium),WRAP_CONTENT,WRAP_CONTENT,0,0);
        go.setGravity(Gravity.CENTER);
        tap(action,30,v->start());

        cancelBatch=add(page,text("",16,0xffa01632,medium),10);
        cancelBatch.setGravity(Gravity.CENTER);
        cancelBatch.setMinimumHeight(dp(48));
        surface(cancelBatch,24,0xfafbfaff);
        tap(cancelBatch,24,v->{
            if(!Downloads.active)return;
            Transfer[] current=Downloads.batch;
            if(current.length==1){Downloads.cancel(current[0]);return;}
            new AlertDialog.Builder(this).setTitle("Batalkan semua unduhan?")
                .setMessage("Semua link yang sedang diproses dan menunggu akan dibatalkan. File yang sudah selesai tetap tersimpan.")
                .setPositiveButton("Batalkan semua",(d,i)->{
                    if(Downloads.batch==current)Downloads.cancelAll();
                }).setNegativeButton("Lanjutkan",null).show();
        });

        Glass recent=new Glass(24);
        recent.setPadding(dp(20),dp(8),dp(20),dp(12));
        LinearLayout title=row(recent,0);
        title.setMinimumHeight(dp(50));
        TextView history=label(title,"Riwayat",21,INK);
        history.setTypeface(bold);history.setAccessibilityHeading(true);
        clear=put(title,text("Bersihkan",14,BLUE,medium),WRAP_CONTENT,48,0,0);
        clear.setGravity(Gravity.CENTER);
        tap(clear,16,v->new AlertDialog.Builder(this).setTitle("Bersihkan riwayat?")
            .setMessage("File yang sudah diunduh tetap tersimpan.")
            .setNegativeButton("Batal",null).setPositiveButton("Bersihkan",(d,i)->{
                if(!Downloads.active)Downloads.save(this,new JSONArray());
            }).show());
        list=add(recent,new LinearLayout(this),0);list.setOrientation(LinearLayout.VERTICAL);
        if(state!=null){
            source.select(state.getInt("source"));format.select(state.getInt("format"));
            parallel.setChecked(state.getBoolean("parallel"));
            videoIndex=state.getInt("v");audioIndex=state.getInt("a");
            quality.setText(selected());
            scroll.post(()->scroll.scrollTo(0,state.getInt("scroll")));
        }
        input.setText(state==null?"":state.getString("input"));
        mode();
    }
    void mode(){
        multi.setVisibility(spotify()?View.GONE:View.VISIBLE);
        options.setVisibility(spotify()?View.GONE:View.VISIBLE);
        offline.setVisibility(spotify()||instagram()||facebook()?View.VISIBLE:View.GONE);
        if(instagram())offline.setText("Gunakan link Reel atau postingan video publik. Untuk carousel, pilih slide video sebelum menyalin link.");
        if(facebook())offline.setText("Tempel link Reel, Watch, atau postingan video publik Facebook.");
        if(spotify())offline.setText(spotifyGuide);
        hint();
        if(!Downloads.active)idleAction();
    }
    void idleAction(){
        pad(go,0,0);
        leading(go,spotify()?R.drawable.open:R.drawable.download,23,WHITE);
        go.setText(spotify()?"Buka di Spotify":"Unduh sekarang");
    }
    void hint(){
        input.setHint(!spotify()&&parallel.isChecked()?"Satu link "+platform()+" per baris":"Masukkan link "+platform());
        error.setVisibility(View.GONE);
    }
    void divider(LinearLayout parent,int top){
        put(parent,new View(this),MATCH_PARENT,1,0,top).setBackgroundColor(0x1d122b6b);
    }
    void paste(){
        ClipData clip=getSystemService(ClipboardManager.class).getPrimaryClip();
        CharSequence s=clip==null||clip.getItemCount()==0?null:clip.getItemAt(0).getText();
        if(TextUtils.isEmpty(s)){problem("Salin link video dulu.");return;}
        String value=s.toString().trim();
        if(!spotify()&&parallel.isChecked()&&input.length()>0)input.append("\n"+value);
        else input.setText(value);
        input.setSelection(input.length());
        hideKeyboard();
    }
    void hideKeyboard(){
        page.requestFocus();
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(input.getWindowToken(),0);
    }
    void problem(String msg){error.setText(msg);error.setVisibility(View.VISIBLE);}
    void about(){
        new AlertDialog.Builder(this).setTitle("Arus 1.4")
            .setMessage("File YouTube, TikTok, Instagram, dan Facebook disimpan di Download/Arus. Unduhan Spotify dikelola di aplikasi Spotify. Setiap antrean punya folder sendiri.\n\nKualitas mengikuti sumber. Arus memilih video tanpa watermark jika tersedia.\n\nUnduh hanya konten milikmu atau yang diizinkan.")
            .setPositiveButton("Tutup",null).show();
    }
    void qualities(){
        hideKeyboard();
        Dialog sheet=new Dialog(this,android.R.style.Theme_Material_Light_Dialog_NoActionBar);
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);pad(body,22,16);
        surface(body,28,0xf8f1f6ff);
        LinearLayout bar=row(body,0);
        label(bar,format.index==1?"Kualitas audio":"Kualitas video",22,INK).setTypeface(bold);
        tool(bar,R.drawable.close,"Tutup",v->sheet.dismiss());
        add(body,text(format.index==1?"Bitrate MP3 setelah konversi":"Resolusi terdekat yang tersedia",14,SUB,null),0);
        String[] items=format.index==1?AUDIO:VIDEO;
        for(int n=0;n<items.length;n++){
            int index=n;
            boolean current=items[n].equals(selected());
            TextView option=add(body,text(items[n],16,current?BLUE:INK,medium),n==0?14:2);
            option.setGravity(Gravity.CENTER_VERTICAL);option.setMinHeight(dp(48));pad(option,14,8);
            if(current){
                option.setBackground(shape(16,0xffdceaff,0));
                option.setCompoundDrawables(null,null,icon(R.drawable.check,22,BLUE),null);
                option.setSelected(true);
            }
            tap(option,16,v->{
                if(format.index==1)audioIndex=index;else videoIndex=index;
                quality.setText(selected());sheet.dismiss();
            });
        }
        ScrollView wrap=new ScrollView(this);wrap.addView(body);pad(wrap,12,12);
        sheet.setContentView(wrap);
        Window window=sheet.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.setGravity(Gravity.BOTTOM);window.setDimAmount(.24f);
        window.setWindowAnimations(android.R.style.Animation_InputMethod);
        sheet.show();
        window.setLayout(Math.min(dp(560),getResources().getDisplayMetrics().widthPixels),WRAP_CONTENT);
    }
    void openSpotify(String value){
        String link=Spotify.link(value);
        if(link==null){problem("Masukkan satu link lagu, album, playlist, atau podcast Spotify.");return;}
        error.setVisibility(View.GONE);
        Intent view=new Intent(Intent.ACTION_VIEW,Uri.parse(link));
        try{
            startActivity(view.setPackage("com.spotify.music"));
        }catch(ActivityNotFoundException missing){
            try{startActivity(view.setPackage(null));}
            catch(ActivityNotFoundException e){problem("Instal aplikasi Spotify untuk membuka link.");}
        }
    }
    void start(){
        if(Downloads.active)return;
        hideKeyboard();
        String value=input.getText().toString().trim();
        if(value.isEmpty()){problem("Tempel link "+platform()+" dulu.");return;}
        if(spotify()){openSpotify(value);return;}
        String[] links=value.split("\\s+");
        if(!parallel.isChecked()&&links.length>1){problem("Aktifkan mode paralel untuk beberapa link.");return;}
        for(int n=0;n<links.length;n++){
            String s=links[n];
            if(facebook()){
                if(Facebook.parse(s)==null){
                    problem("Link ke-"+(n+1)+" harus berupa Reel atau video publik Facebook.");
                    return;
                }
                continue;
            }
            if(instagram()){
                if(Instagram.parse(s)==null){
                    problem("Link ke-"+(n+1)+" harus berupa Reel atau postingan video Instagram.");
                    return;
                }
                continue;
            }
            Uri u=Uri.parse(s);
            String h="."+String.valueOf(u.getHost()).toLowerCase(Locale.ROOT);
            if(!"https".equals(u.getScheme())||u.getUserInfo()!=null||s.contains("\\")||
                !(source.index==1?h.endsWith(".tiktok.com"):h.endsWith(".youtube.com")||h.equals(".youtu.be"))){
                problem("Link ke-"+(n+1)+" harus berupa link HTTPS "+platform()+".");return;
            }
        }
        error.setVisibility(View.GONE);
        String folder=platform()+(format.index==1?"-MP3-":"-MP4-")+
            new java.text.SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.US).format(new Date());
        action.setEnabled(false);
        try{
            startForegroundService(new Intent(this,Downloads.class).putExtra("links",links)
                .putExtra("folder",folder).putExtra("quality",selected()));
        }catch(RuntimeException e){
            action.setEnabled(true);problem("Unduhan belum bisa dimulai. Coba lagi.");
        }
    }

    class LiveRow {
        final Transfer transfer;
        final TextView status;
        final ProgressBar bar;
        final ImageButton cancel;
        LiveRow(LinearLayout line,LinearLayout parent,Transfer task,int number){
            cancel=tool(line,R.drawable.close,"Batalkan link "+number,v->Downloads.cancel(task));
            transfer=task;
            status=add(parent,text("",14,BLUE,medium),5);
            bar=add(parent,new ProgressBar(Main.this,null,android.R.attr.progressBarStyleHorizontal),3);
            bar.setProgressTintList(ColorStateList.valueOf(BLUE));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(0x251649a0));
            bar.setIndeterminateTintList(ColorStateList.valueOf(BLUE));
        }
        void update(){
            String s=progressText(transfer);
            if(s.contentEquals(status.getText()))return;
            status.setText(s);
            if(transfer.cancelled()){
                cancel.setVisibility(View.INVISIBLE);
                bar.setVisibility(View.GONE);
                return;
            }
            int percent=transfer.percent;
            bar.setVisibility("Menunggu".equals(s)?View.GONE:View.VISIBLE);
            bar.setIndeterminate(percent<0&&ValueAnimator.areAnimatorsEnabled());
            if(percent>=0)bar.setProgress(percent,ValueAnimator.areAnimatorsEnabled());
        }
    }
    String progressText(Transfer t){
        if(t.cancelled())return "Menunggu".equals(t.phase)?"Dibatalkan":"Membatalkan…";
        int n=t.percent;
        return t.phase+(n>=0?"  "+n+"%":"");
    }
    final Runnable tick=new Runnable(){
        public void run(){
            if(!Downloads.active)return;
            int total=Downloads.batch.length;
            String s=total==1?progressText(Downloads.batch[0]):"Diproses  "+Downloads.done+" / "+total;
            if(!s.contentEquals(go.getText()))go.setText(s);
            boolean canCancel=false;
            for(LiveRow r:live){
                r.update();
                if(!r.transfer.cancelled())canCancel=true;
            }
            cancelBatch.setEnabled(canCancel);
            cancelBatch.setText(!canCancel?"Membatalkan…":total==1?"Batalkan unduhan":"Batalkan semua");
            page.postDelayed(this,220);
        }
    };
    void render(){showHistory(Downloads.read(this));}
    void showHistory(JSONArray data){
        page.removeCallbacks(tick);
        boolean running=Downloads.active;
        boolean motion=ValueAnimator.areAnimatorsEnabled();
        action.setEnabled(!running);
        cancelBatch.setVisibility(running?View.VISIBLE:View.GONE);
        busy.setVisibility(running&&motion?View.VISIBLE:View.GONE);
        if(running){
            go.setCompoundDrawables(null,null,null,null);
            pad(go,8,0);
        }else idleAction();
        clear.setVisibility(data.length()>0&&!running?View.VISIBLE:View.GONE);
        list.removeAllViews();live.clear();
        if(data.length()==0){
            ImageView empty=put(list,new ImageView(this),MATCH_PARENT,44,0,4);
            empty.setImageResource(R.drawable.folder);
            TextView t=add(list,text("Belum ada unduhan",15,SUB,medium),6);
            t.setGravity(Gravity.CENTER);t.setPadding(0,0,0,dp(18));
        }
        int previous=running?Downloads.first:data.length();
        if(running)for(int i=previous;i<data.length();i++)historyItem(data.optJSONObject(i),i);
        for(int i=previous-1;i>=0;i--)historyItem(data.optJSONObject(i),i);
        if(running)tick.run();
    }
    static int sourceForFolder(String folder){
        for(int i=0;i<SOURCES.length;i++)if(folder.startsWith(SOURCES[i]+"-"))return i;
        return 0;
    }
    void historyItem(JSONObject item,int index){
        if(item==null)return;
        String folder=item.optString("folder"),url=item.optString("url"),uri=item.optString("uri");
        String state=item.optString("status"),name=item.optString("name");
        boolean pending=Downloads.active&&index>=Downloads.first&&state.equals("Menunggu");
        boolean audio=folder.contains("-MP3-");
        int sourceIndex=sourceForFolder(folder);
        boolean success=!uri.isEmpty();
        if(list.getChildCount()>0)divider(list,1);
        LinearLayout line=row(list,0);
        pad(line,0,12);
        ImageView badge=put(line,new ImageView(this),38,38,0,0);
        badge.setBackground(shape(14,0xbbffffff,0));
        badge.setImageResource(SOURCE_ICONS[sourceIndex]);pad(badge,8,8);
        LinearLayout body=put(line,new LinearLayout(this),0,WRAP_CONTENT,1,0);
        body.setOrientation(LinearLayout.VERTICAL);pad(body,10,0);
        TextView title=add(body,text(name.isEmpty()?url:name.replace('_',' '),15,INK,medium),0);
        title.setSingleLine();title.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        String meta=(audio?"MP3":"MP4")+"  ·  "+item.optString("quality");
        if(!pending)meta+="  ·  "+(success?"Selesai":state.startsWith("Gagal")?"Gagal":state.equals("Dibatalkan")?state:"Terputus");
        add(body,text(meta,13,pending||success?SUB:0xff91213c,null),4);
        if(pending){
            live.add(new LiveRow(line,body,Downloads.batch[index-Downloads.first],index-Downloads.first+1));
        }else{
            ImageView next=put(line,new ImageView(this),22,22,0,0);
            next.setImageDrawable(icon(success?R.drawable.open:R.drawable.retry,22,BLUE));
            next.setContentDescription(success?"Buka file":"Coba lagi");
            tap(line,14,v->{
                if(success){
                    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(uri)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
                    catch(Exception e){Toast.makeText(this,"File tidak bisa dibuka",Toast.LENGTH_SHORT).show();}
                }else{
                    source.select(sourceIndex);format.select(audio?1:0);parallel.setChecked(false);
                    int q=Arrays.asList(audio?AUDIO:VIDEO).indexOf(item.optString("quality"));
                    if(q>=0){if(audio)audioIndex=q;else videoIndex=q;}
                    quality.setText(selected());mode();input.setText(url);
                    if(state.startsWith("Gagal"))problem(state);
                    scroll.smoothScrollTo(0,0);
                }
            });
            line.setOnLongClickListener(v->{
                new AlertDialog.Builder(this).setTitle("Detail unduhan")
                    .setMessage(url+"\n\nDownload/Arus/"+folder+"\n\n"+(success?name:state))
                    .setPositiveButton("Tutup",null).show();return true;
            });
        }
    }
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);
        state.putInt("source",source.index);state.putInt("format",format.index);
        state.putBoolean("parallel",parallel.isChecked());
        state.putInt("a",audioIndex);state.putInt("v",videoIndex);
        state.putString("input",input.getText().toString());state.putInt("scroll",scroll.getScrollY());
    }
    @Override protected void onStart(){
        super.onStart();
        getSharedPreferences(Downloads.KEY,0).registerOnSharedPreferenceChangeListener(changed);
        render();
    }
    @Override protected void onStop(){
        getSharedPreferences(Downloads.KEY,0).unregisterOnSharedPreferenceChangeListener(changed);
        page.removeCallbacks(tick);
        super.onStop();
    }
}
