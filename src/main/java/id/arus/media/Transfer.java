package id.arus.media;

import java.util.UUID;
import java.util.concurrent.CancellationException;

final class Transfer {
    final String id=UUID.randomUUID().toString();
    private volatile boolean cancelled, executing;
    private boolean closed;

    boolean cancelled(){return cancelled;}
    void check(){if(cancelled)throw new CancellationException();}

    synchronized void beginProcess(){
        check();
        executing=true;
    }
    void endProcess(){executing=false;}

    // Exactly one of cancellation and the final MediaStore commit may win.
    synchronized void beginPublish(){
        check();
        closed=true;
    }
    synchronized void finish(){closed=true;}

    interface Stopper {boolean stop(String id);}
    synchronized boolean cancel(Stopper stopper){
        if(closed||cancelled)return false;
        cancelled=true;
        if(executing){
            // The process may not yet be registered when the user taps Cancel.
            new Thread(()->{
                while(executing){
                    try{
                        if(stopper.stop(id))return;
                    }catch(RuntimeException ignored){
                        // The process can exit between the library's lookup and stop.
                    }
                    try{Thread.sleep(100);}
                    catch(InterruptedException e){Thread.currentThread().interrupt();return;}
                }
            },"Arus-cancel").start();
        }
        return true;
    }

    volatile String phase="Menunggu";
    volatile int percent=-1;
    void stage(String name){percent=-1;phase=name;}
    void update(float progress,String line){
        if(line.startsWith("[download]")){
            if(line.contains("Destination:"))stage("Mengunduh");
            else if(line.contains("%") && line.contains(" ETA ")){
                phase="Mengunduh";
                percent=Math.max(0,Math.min(100,(int)progress));
            }
        }else if(line.startsWith("[Merger]"))stage("Menggabungkan");
        else if(line.startsWith("[ExtractAudio]"))stage("Mengonversi");
    }
}
