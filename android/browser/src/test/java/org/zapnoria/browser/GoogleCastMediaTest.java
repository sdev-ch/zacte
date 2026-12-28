package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.zapnoria.connect.GoogleCastMedia;
public class GoogleCastMediaTest {
 @Test public void supportedDirectFormats(){assertEquals("application/x-mpegURL",GoogleCastMedia.mime("https://media.example/LIVE.M3U8"));assertEquals("application/dash+xml",GoogleCastMedia.mime("https://media.example/movie.mpd"));assertEquals("video/mp4",GoogleCastMedia.mime("https://media.example/movie.mp4"));assertEquals("audio/mpeg",GoogleCastMedia.mime("https://media.example/radio.mp3"));}
 @Test public void noGuessingUnsupportedOrPrivateSessionLinks(){for(String u:new String[]{null,"https://media.example/watch","https://media.example/channel.ts","https://media.example/live.flv","https://media.example/movie.mp4?token=example","https://user:pass@media.example/movie.mp4","blob:https://media.example/video","http://media.example/movie.mp4","https://media.example/movie.mp4#part"})assertNull(u,GoogleCastMedia.mime(u));}
}
