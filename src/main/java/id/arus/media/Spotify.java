package id.arus.media;

import java.net.URI;
import java.util.regex.Pattern;

final class Spotify {
    private static final String TYPE="(track|album|playlist|episode|show)";
    private static final Pattern PATH=Pattern.compile("/(?:intl-[a-zA-Z-]{2,8}/)?"+TYPE+"/([A-Za-z0-9]{22})/?");
    private static final Pattern APP=Pattern.compile("spotify:"+TYPE+":([A-Za-z0-9]{22})");

    // Only return Spotify destinations. Never send Spotify content to the media engine.
    static String link(String text){
        String s=text.trim();
        java.util.regex.Matcher app=APP.matcher(s);
        if(app.matches())return "https://open.spotify.com/"+app.group(1)+"/"+app.group(2);
        try{
            URI uri=URI.create(s);
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getRawUserInfo()!=null||uri.getPort()!=-1)return null;
            String host=uri.getHost(),path=uri.getRawPath();
            if("open.spotify.com".equalsIgnoreCase(host)&&PATH.matcher(path).matches())
                return "https://open.spotify.com"+path;
            if(("spotify.link".equalsIgnoreCase(host)||"spotify.app.link".equalsIgnoreCase(host)
                ||"spoti.fi".equalsIgnoreCase(host))&&path.matches("/[A-Za-z0-9_-]+/?"))return s;
        }catch(IllegalArgumentException ignored){}
        return null;
    }
}
