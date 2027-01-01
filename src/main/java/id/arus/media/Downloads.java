package id.arus.media;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.*;
import java.io.*;
import java.util.concurrent.*;
import org.json.*;

public class Downloads extends Service {
    static final String KEY="history";
    static JSONArray read(Context c){
        try{return new JSONArray(c.getSharedPreferences(KEY,0).getString(KEY,"[]"));}
        catch(Exception e){return new JSONArray();}
    }
    static void save(Context c,JSONArray a){
        c.getSharedPreferences(KEY,0).edit().putString(KEY,a.toString()).apply();
    }
    static void cancel(Transfer task){
        task.cancel(id->YoutubeDL.getInstance().destroyProcessById(id));
    }
    static void cancelAll(){
        if(active)for(Transfer t:batch)cancel(t);
    }
    static Transfer[] batch=new Transfer[0];
    static int first,done;
    static boolean active;
    final ExecutorService pool=Executors.newFixedThreadPool(3);
    final Handler ui=new Handler(Looper.getMainLooper());
    JSONArray history;

    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent intent,int flags,int id){
        if(active)return START_NOT_STICKY;
        active=true;
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("queue","Unduhan",2));
        startForeground(1,new Notification.Builder(this,"queue")
            .setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle("Arus sedang mengunduh")
            .setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE)).build());
        history=read(this);
        String[] links=intent.getStringArrayExtra("links");
        first=history.length();
        done=0;
        batch=new Transfer[links.length];
        String folder=intent.getStringExtra("folder"), quality=intent.getStringExtra("quality");
        for(int n=0;n<links.length;n++){
            int index=first+n;
            String url=links[n], name=String.format(java.util.Locale.US,"%02d",n+1);
            Transfer task=batch[n]=new Transfer();
            record(index,url,folder,quality,"Menunggu","","");
            pool.execute(()->{
                task.stage("Menyiapkan");
                File dir=new File(getCacheDir(),folder+"-"+name);
                String uri="",state="Selesai",title="";
                try{
                    task.check();
                    if(!dir.mkdirs())throw new IOException("Folder sementara gagal dibuat");
                    File file=download(url,name,quality,dir,task);
                    title=file.getName();
                    task.stage("Menyimpan");
                    uri=publish(folder,file,task);
                }catch(Exception e){
                    String msg=String.valueOf(e.getMessage()).trim();
                    state="Gagal · "+msg.substring(Math.max(0,msg.length()-180));
                }finally{
                    task.finish();
                    File[] files=dir.listFiles();
                    if(files!=null)for(File f:files)f.delete();
                    dir.delete();
                }
                String result=task.cancelled()?"Dibatalkan":state,path=uri,filename=uri.isEmpty()?"":title;
                ui.post(()->{
                    if(history!=null){
                        record(index,url,folder,quality,result,path,filename);
                        if(++done==links.length){active=false;stopForeground(STOP_FOREGROUND_REMOVE);stopSelf(id);}
                        save(this,history);
                    }
                });
            });
        }
        save(this,history);
        return START_NOT_STICKY;
    }
    void record(int i,String url,String folder,String quality,String status,String uri,String filename){
        try{
            history.put(i,new JSONObject().put("url",url).put("folder",folder).put("name",filename)
                .put("quality",quality).put("status",status).put("uri",uri));
        }catch(JSONException e){throw new IllegalStateException(e);}
    }
    File download(String url,String number,String q,File dir,Transfer task)throws Exception{
        Instagram ig=Instagram.parse(url);
        Facebook fb=Facebook.parse(url);
        if(ig!=null){
            ig=ig.resolve(task);
            url=ig.link;
        }else if(fb!=null)url=fb.resolve(task);
        task.check();
        YoutubeDL engine=YoutubeDL.getInstance();
        engine.init(this);
        FFmpeg.INSTANCE.init(this);
        boolean audio=q.endsWith("kbps");
        YoutubeDLRequest r=new YoutubeDLRequest(url);
        if(ig!=null||fb!=null)r.addOption("--playlist-items",ig!=null?ig.index:"1");
        r.addOption("--no-playlist");
        r.addOption("--newline");
        r.addOption("--socket-timeout","25");
        r.addOption("--restrict-filenames");
        r.addOption("-o",dir.getAbsolutePath()+"/"+number+"-%(title).80s-%(id).30s.%(ext)s");
        if(audio){
            r.addOption("-f","ba/b");
            r.addOption("-x");
            r.addOption("--audio-format","mp3");
            r.addOption("--audio-quality",q.split(" ")[0]+"K");
        }else{
            if(!q.equals("Terbaik"))r.addOption("-S","res:"+q.replace("p",""));
            String filter="[ext=mp4][format_note!*=?watermark]";
            r.addOption("-f","bv"+filter+"+ba[ext=m4a]/b"+filter);
            r.addOption("--merge-output-format","mp4");
        }
        task.beginProcess();
        try{
            engine.execute(r,task.id,(percent,eta,line)->{
                task.update(percent,line);
                return kotlin.Unit.INSTANCE;
            });
        }finally{task.endProcess();}
        task.check();
        String ext=audio?".mp3":".mp4";
        File[] files=dir.listFiles(f->f.isFile()&&f.getName().endsWith(ext)&&f.length()>0);
        if(files==null||files.length!=1)throw new IOException("Format tidak tersedia");
        return files[0];
    }
    String publish(String folder,File file,Transfer task)throws IOException{
        task.check();
        ContentResolver cr=getContentResolver();
        ContentValues v=new ContentValues();
        v.put("_display_name",file.getName());
        v.put("mime_type",file.getName().endsWith(".mp3")?"audio/mpeg":"video/mp4");
        v.put("relative_path","Download/Arus/"+folder);
        v.put("is_pending",1);
        Uri uri=cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
        if(uri==null)throw new IOException("Tidak bisa menyimpan file");
        try{
            try(InputStream in=new FileInputStream(file);OutputStream out=cr.openOutputStream(uri)){
                byte[] buf=new byte[65536];
                int count;
                while((count=in.read(buf))!=-1){
                    task.check();
                    out.write(buf,0,count);
                }
            }
            task.beginPublish();
            v.clear();v.put("is_pending",0);
            if(cr.update(uri,v,null,null)!=1)throw new IOException("Gagal menyelesaikan penyimpanan");
            return uri.toString();
        }catch(Exception e){cr.delete(uri,null,null);throw e;}
    }
    public void onDestroy(){cancelAll();active=false;history=null;pool.shutdownNow();super.onDestroy();}
}
