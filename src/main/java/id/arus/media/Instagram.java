package id.arus.media;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Instagram {
    private static final Pattern POST=Pattern.compile(
        "/(?:(?!share/)[A-Za-z0-9_.]+/)?(reels?|p|tv)/([A-Za-z0-9_-]+)/?");
    private static final Pattern SHARE=Pattern.compile("/share/(?:(?:reels?|p|tv)/)?[A-Za-z0-9_-]+/?");
    private static final Pattern INDEX=Pattern.compile("(?:^|&)img_index=([1-9][0-9]?)(?:&|$)");
    final String link,index;
    final boolean share;
    private Instagram(String path,String index,boolean share){
        this.link="https://www.instagram.com"+path;
        this.index=index;
        this.share=share;
    }
    static Instagram parse(String text){
        try{
            URI uri=URI.create(text);
            String host=uri.getHost(),path=uri.getRawPath();
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getRawUserInfo()!=null||uri.getPort()!=-1
                    ||!("instagram.com".equalsIgnoreCase(host)||"www.instagram.com".equalsIgnoreCase(host)
                    ||"m.instagram.com".equalsIgnoreCase(host)))return null;
            if(SHARE.matcher(path).matches())return new Instagram(path,"1",true);
            Matcher post=POST.matcher(path);
            if(!post.matches()||post.group(2).equals("audio"))return null;
            Matcher selected=INDEX.matcher(uri.getRawQuery()==null?"":uri.getRawQuery());
            String index=selected.find()?selected.group(1):"1";
            return new Instagram("/"+post.group(1)+"/"+post.group(2)+"/",index,false);
        }catch(IllegalArgumentException e){return null;}
    }
    Instagram resolve(Transfer task)throws IOException{
        Instagram current=this;
        for(int n=0;n<3&&current!=null&&current.share;n++){
            task.check();
            URI url=URI.create(current.link);
            HttpURLConnection c=(HttpURLConnection)url.toURL().openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(7000);c.setReadTimeout(7000);
            try{
                int status=c.getResponseCode();
                String location=c.getHeaderField("Location");
                if(status<300||status>=400||location==null)break;
                current=parse(url.resolve(location).toString());
            }finally{c.disconnect();}
        }
        task.check();
        if(current==null||current.share)throw new IOException("Gunakan link langsung Reel atau postingan video publik.");
        return current;
    }
}
