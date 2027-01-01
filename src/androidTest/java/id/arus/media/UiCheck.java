package id.arus.media;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import java.io.*;
import org.json.*;

// Render only Arus views. No external downloads or modifications to saved history.
public class UiCheck extends Instrumentation {
    Main m;
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            m=(Main)startActivitySync(new Intent(getTargetContext(),Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            runOnMainSync(()->{
                m.showHistory(new JSONArray());
                m.start();
                require(m.error.getVisibility()==View.VISIBLE,"empty link");
                m.input.setText("");
            });
            shot("home");
            runOnMainSync(()->{
                m.source.tabs[2].performClick();
                require(m.spotify()&&m.options.getVisibility()==View.GONE&&
                        m.go.getText().toString().equals("Buka di Spotify"),"Spotify handoff");
                m.input.setText("https://open.spotify.com.fake.example/track/invalid");
                m.start();
                require(m.error.getVisibility()==View.VISIBLE,"Spotify validation");
                m.source.tabs[3].performClick();
                require(m.platform().equals("Instagram")&&m.options.getVisibility()==View.VISIBLE
                        &&m.multi.getVisibility()==View.VISIBLE,"Instagram controls");
                m.input.setText("https://www.instagram.com/akun/");
                m.start();
                require(m.error.getVisibility()==View.VISIBLE,"reject profile");
                m.source.tabs[4].performClick();
                require(m.platform().equals("Facebook")&&m.options.getVisibility()==View.VISIBLE
                        &&m.multi.getVisibility()==View.VISIBLE,"Facebook controls");
                require(Main.sourceForFolder("Facebook-MP4-123")==4,"Facebook history");
                m.input.setText("https://www.facebook.com/akun/");
                m.start();
                require(m.error.getVisibility()==View.VISIBLE,"reject Facebook profile");
                m.source.tabs[1].performClick();
                m.format.tabs[1].performClick();
                m.parallel.setChecked(true);
                require(m.platform().equals("TikTok")&&m.selected().equals("192 kbps"),"format");
                m.input.setText("https://www.youtube.com/watch?v=demo");
                m.start();
                require(m.error.getVisibility()==View.VISIBLE,"platform mismatch");
                StringBuilder urls=new StringBuilder();
                JSONArray array=new JSONArray();
                Downloads.batch=new Transfer[10];
                for(int i=0;i<10;i++){
                    Downloads.batch[i]=new Transfer();
                    String url="https://vt.tiktok.com/contoh"+(i+1)+"/";
                    if(i>0)urls.append('\n');
                    urls.append(url);
                    try{
                        array.put(new JSONObject().put("url",url).put("folder","TikTok-MP3-demo")
                            .put("quality","192 kbps").put("status","Menunggu"));
                    }catch(JSONException e){throw new AssertionError(e);}
                }
                m.input.setText(urls);
                Downloads.active=true;
                Downloads.batch[0].update(62.5f,"[download] 62.5% of 24MiB ETA 00:08");
                Downloads.batch[1].update(15f,"[download] 15.0% of 26MiB ETA 00:12");
                Downloads.batch[2].update(100f,"[ExtractAudio] Destination: song.mp3");
                m.showHistory(array);
                require(!m.action.isEnabled()&&m.live.size()==10,"batch");
                require(m.live.get(0).bar.getProgress()==62,"transfer percentage");
                require(m.live.get(2).status.getText().toString().equals("Mengonversi"),"conversion stage");
            });
            Thread.sleep(480);
            runOnMainSync(()->m.scroll.scrollTo(0,m.action.getTop()-m.dp(16)));
            shot("batch");
            runOnMainSync(()->{
                m.live.get(0).cancel.performClick();
                require(Downloads.batch[0].cancelled()&&!Downloads.batch[1].cancelled(),"single cancellation");
                Downloads.cancelAll();
                for(Transfer t:Downloads.batch)require(t.cancelled(),"batch cancellation");
                Downloads.active=false;
            });
            result.putString("result","PASS");
            finish(Activity.RESULT_OK,result);
        }catch(Throwable e){
            result.putString("error",e.toString());finish(Activity.RESULT_CANCELED,result);
        }
    }
    void require(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    void shot(String name){
        waitForIdleSync();
        runOnMainSync(()->{
            View view=m.scroll;
            int width=m.getResources().getDisplayMetrics().widthPixels;
            int height=m.getResources().getDisplayMetrics().heightPixels;
            view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                         View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
            view.layout(0,0,width,height);
            Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(b);
            canvas.translate(0,-view.getScrollY());
            view.draw(canvas);
            try(OutputStream out=new FileOutputStream(new File(m.getCacheDir(),name+".png"))){
                b.compress(Bitmap.CompressFormat.PNG,100,out);
            }catch(IOException e){throw new AssertionError(e);}
        });
    }
}
