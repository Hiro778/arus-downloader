package id.arus.media;

import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Facebook {
    private static final String ROOT="https://www.facebook.com";
    private static final Pattern VIDEO=Pattern.compile(
        "/(?:reels?|(?:[A-Za-z0-9._-]+/)?videos(?:/[^/]+)?)/([0-9]+)/?");
    private static final Pattern WATCH_ID=Pattern.compile("(?:^|&)(?:v|video_id)=([0-9]+)(?:&|$)");
    private static final Pattern POST=Pattern.compile(
        "/(?:[A-Za-z0-9._-]+/posts|groups/[A-Za-z0-9._-]+/(?:posts|permalink))/(?:pfbid[A-Za-z0-9]+|[0-9]+)/?");
    final String link;
    final boolean share;

    private Facebook(String link,boolean share){
        this.link=link;
        this.share=share;
    }

    static Facebook parse(String value){
        try{
            URI uri=URI.create(value);
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null
                ||uri.getRawUserInfo()!=null||uri.getPort()!=-1)return null;
            String host=uri.getHost().toLowerCase(Locale.ROOT),path=uri.getRawPath();
            if(host.equals("fb.watch")||host.equals("www.fb.watch")){
                if(!path.matches("/[A-Za-z0-9_-]+/?"))return null;
                return new Facebook("https://fb.watch"+path,true);
            }
            if(!host.matches("(?:(?:www|m|web|mbasic)\\.)?facebook\\.com"))return null;
            if(path.matches("/share/(?:(?:v|r|p)/)?[A-Za-z0-9_-]+/?"))
                return new Facebook(ROOT+path,true);
            Matcher video=VIDEO.matcher(path);
            if(video.matches()){
                String id=video.group(1);
                return new Facebook(ROOT+(path.startsWith("/reel")?"/reel/":"/watch/?v=")+id,false);
            }
            if(path.matches("/(?:watch(?:/live)?/?|(?:video/)?video\\.php|video/embed)")){
                Matcher id=WATCH_ID.matcher(uri.getRawQuery()==null?"":uri.getRawQuery());
                if(id.find())return new Facebook(ROOT+"/watch/?v="+id.group(1),false);
            }
            if(POST.matcher(path).matches())return new Facebook(ROOT+path,false);
        }catch(IllegalArgumentException ignored){}
        return null;
    }

    String resolve(Transfer task)throws IOException{
        Facebook current=this;
        for(int n=0;n<4&&current!=null&&current.share;n++){
            String next=ShareLink.redirect(current.link,task);
            if(next==null)break;
            current=parse(next);
        }
        task.check();
        if(current==null||current.share)
            throw new IOException("Buka videonya di Facebook, lalu salin link langsung Reel atau video publik.");
        return current.link;
    }
}
