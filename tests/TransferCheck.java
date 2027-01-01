package id.arus.media;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

// Plain JVM test. No Android device, credentials, or external downloads required.
public class TransferCheck {
    static void check(boolean passed,String label){
        if(!passed)throw new AssertionError(label);
    }
    static void mustCancel(Runnable action){
        try{action.run();throw new AssertionError("cancelled operation proceeded");}
        catch(CancellationException expected){}
    }
    public static void main(String[] args)throws Exception{
        String id="0123456789abcdefghijAB";
        for(String type:new String[]{"track","playlist","album","episode","show"}){
            String link="https://open.spotify.com/"+type+"/"+id;
            check(link.equals(Spotify.link("spotify:"+type+":"+id)),"app URI");
            check(link.equals(Spotify.link(link+"?si=example")),"tracking parameters");
        }
        check(Spotify.link("https://open.spotify.com/intl-id/track/"+id)!=null,"localized link");
        check(Spotify.link("https://spotify.link/abcd")!=null,"short link");
        for(String invalid:new String[]{"http://open.spotify.com/track/"+id,
                "https://open.spotify.com@fake.example/track/"+id,
                "https://fake.example@open.spotify.com/track/"+id,
                "https://open.spotify.com.fake.example/track/"+id,
                "https://open.spotify.com/track/short","spotify:invalid:"+id,
                "https://spotify.link/one https://spotify.link/two","https://spotify.link:3456/abc"}){
            check(Spotify.link(invalid)==null,"invalid link "+invalid);
        }
        Instagram reel=Instagram.parse("https://www.instagram.com/reel/A_2-cD/?igsh=abc");
        check(reel.link.equals("https://www.instagram.com/reel/A_2-cD/"),"reel URL");
        check(Instagram.parse("https://instagram.com/creator/reels/Ab12/")!=null,"username reel");
        check(Instagram.parse("https://instagram.com/p/Ab12/?igsh=test&img_index=3").index.equals("3"),"carousel selection");
        check(Instagram.parse("https://www.instagram.com/share/reel/AB_12/").share,"share link");
        check(Instagram.parse("https://m.instagram.com/tv/Ab12/")!=null,"legacy video");
        for(String invalid:new String[]{"https://www.instagram.com/username/","https://instagram.com/reels/audio/123/",
                "https://instagram.com.evil.example/reel/code","https://instagram.com@fake.example/p/code",
                "https://www.instagram.com/stories/username/123","http://instagram.com/p/foo"}){
            check(Instagram.parse(invalid)==null,"reject "+invalid);
        }
        String watch="https://www.facebook.com/watch/?v=123456";
        for(String link:new String[]{"https://m.facebook.com/watch/?ref=sharing&v=123456",
                "https://www.facebook.com/channel/videos/123456/?mibextid=abc",
                "https://facebook.com/channel/videos/title/123456",
                "https://web.facebook.com/video.php?video_id=123456",
                "https://www.facebook.com/watch/live/?v=123456"}){
            check(Facebook.parse(link).link.equals(watch),"video URL "+link);
        }
        check(Facebook.parse("https://facebook.com/reel/123456/?s=abc").link
                .equals("https://www.facebook.com/reel/123456"),"Facebook Reel");
        check(Facebook.parse("https://www.facebook.com/page/posts/pfbid123ABC/")!=null,"video post");
        for(String link:new String[]{"https://www.facebook.com/share/r/abc-123/",
                "https://m.facebook.com/share/v/abc123/?ref=share","https://fb.watch/aB_123/"}){
            check(Facebook.parse(link).share,"short link "+link);
        }
        for(String link:new String[]{"https://www.facebook.com/user/","https://facebook.com/watch/",
                "https://facebook.com/reel/invalid","https://www.facebook.com/watch/?notv=123456",
                "https://fb.watch.evil.example/abc","https://facebook.com.evil.example/reel/123",
                "https://facebook.com@fake.example/watch/?v=123456","https://www.facebook.com:9999/reel/123",
                "https://www.facebook.com/login/","http://facebook.com/reel/123"}){
            check(Facebook.parse(link)==null,"reject "+link);
        }
        Transfer[] tasks=new Transfer[10];
        for(int i=0;i<tasks.length;i++)tasks[i]=new Transfer();
        for(int i=0;i<3;i++)tasks[i].beginProcess();
        Transfer queued=tasks[9];
        check(queued.cancel(key->{throw new AssertionError("queued worker started");}),"waiting");
        mustCancel(queued::beginProcess);
        Transfer active=tasks[1];
        CountDownLatch stopped=new CountDownLatch(1);
        AtomicInteger attempts=new AtomicInteger();
        active.cancel(key->{
            check(key.equals(active.id),"wrong worker");
            if(attempts.incrementAndGet()==1)return false;
            stopped.countDown();
            return true;
        });
        check(stopped.await(3,TimeUnit.SECONDS),"retry during process registration");
        active.endProcess();
        mustCancel(active::beginPublish);
        check(!active.cancel(key->true),"duplicate cancel");
        for(int i=0;i<9;i++)if(i!=1)check(!tasks[i].cancelled(),"isolated cancellation");
        tasks[0].endProcess();
        tasks[0].beginPublish();
        tasks[0].finish();
        tasks[2].endProcess();
        for(Transfer task:tasks)task.cancel(key->true);
        check(!tasks[0].cancelled(),"completed file retained");
        for(int i=1;i<10;i++)mustCancel(tasks[i]::check);
        mustCancel(tasks[2]::beginPublish);
        System.out.println("PASS - Facebook, Instagram and Spotify links, queue, single, bulk, copy and final commit");
    }
}
