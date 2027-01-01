package id.arus.media;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;

final class ShareLink {
    // Follow one hop at a time. Each platform validates the next host and path.
    static String redirect(String link,Transfer task)throws IOException{
        task.check();
        URI url=URI.create(link);
        HttpURLConnection c=(HttpURLConnection)url.toURL().openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(7000);c.setReadTimeout(7000);
        try{
            int status=c.getResponseCode();
            String location=c.getHeaderField("Location");
            if(status<300||status>=400||location==null)return null;
            return url.resolve(location).toString();
        }catch(IllegalArgumentException badLocation){
            return null;
        }finally{c.disconnect();}
    }
}
