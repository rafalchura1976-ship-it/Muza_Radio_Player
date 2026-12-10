package pl.muza.radio;
import android.os.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.session.*;
public class RadioService extends MediaSessionService {
 private MediaSession session; private ExoPlayer player; private final Handler h=new Handler(Looper.getMainLooper()); private long deadline; private boolean once; private boolean replaying;
 @Override public void onCreate(){super.onCreate(); player=new ExoPlayer.Builder(this).build(); player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(),true); player.setWakeMode(C.WAKE_MODE_NETWORK); player.setHandleAudioBecomingNoisy(true);
 player.addListener(new Player.Listener(){public void onPlayerError(PlaybackException e){h.postDelayed(()->{if(player.getPlayWhenReady() && player.getPlayerError()!=null) player.prepare();},5000);} public void onMediaItemTransition(MediaItem item,int reason){if(reason==Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT && once){once=false;player.setRepeatMode(Player.REPEAT_MODE_OFF);}}});
 session=new MediaSession.Builder(this,player).setCallback(new MediaSession.Callback(){
 public MediaSession.ConnectionResult onConnect(MediaSession s,MediaSession.ControllerInfo c){return new MediaSession.ConnectionResult.AcceptedResultBuilder(s).setAvailableSessionCommands(MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon().add(new SessionCommand("timer",Bundle.EMPTY)).add(new SessionCommand("once",Bundle.EMPTY)).add(new SessionCommand("exit",Bundle.EMPTY)).build()).build();}
 public com.google.common.util.concurrent.ListenableFuture<SessionResult> onCustomCommand(MediaSession s,MediaSession.ControllerInfo c,SessionCommand cmd,Bundle args){switch(cmd.customAction){case "timer":deadline=args.getInt("minutes")==0?0:SystemClock.elapsedRealtime()+args.getInt("minutes")*60000L;break;case "once":once=true;player.setRepeatMode(Player.REPEAT_MODE_ONE);break;case "exit":deadline=0;player.stop();player.clearMediaItems();stopSelf();break;}return com.google.common.util.concurrent.Futures.immediateFuture(new SessionResult(SessionResult.RESULT_SUCCESS));}
 }).build(); h.post(tick); }
 private final Runnable tick=new Runnable(){public void run(){if(deadline>0&&SystemClock.elapsedRealtime()>=deadline){deadline=0;player.pause();}h.postDelayed(this,1000);}};
 @Override public MediaSession onGetSession(MediaSession.ControllerInfo c){return session;}
 @Override public void onDestroy(){h.removeCallbacksAndMessages(null);if(session!=null){session.release();player.release();}super.onDestroy();}
}
