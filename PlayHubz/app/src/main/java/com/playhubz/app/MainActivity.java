package com.playhubz.app;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.util.Rational;

public class MainActivity extends Activity {
 static final String HOME="https://playhubz.lovable.app/";
 WebView web; FrameLayout root; LinearLayout bar; View full; WebChromeClient.CustomViewCallback callback; Button retry; boolean landscape=false;
 void browser(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}}
 void menu(){String[] options={"Rotate screen","Open website / Google login in browser","Reload","Clear temporary cache","Check for updates","Downloads"};new AlertDialog.Builder(this).setTitle("PlayHubz").setItems(options,(d,i)->{switch(i){case 0:landscape=!landscape;setRequestedOrientation(landscape?ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);break;case 1:browser(HOME+"auth");break;case 2:web.reload();break;case 3:web.clearCache(true);Toast.makeText(this,"Cache cleared",0).show();break;case 4:browser("https://github.com/dsouzaglen/PlayHubz-Android/actions");break;case 5:try{startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));}catch(Exception e){Toast.makeText(this,"Downloads unavailable",0).show();}break;}}).show();}
 @Override public void onCreate(Bundle b){super.onCreate(b);root=new FrameLayout(this);root.setBackgroundColor(0xff101019);setContentView(root);
 LinearLayout page=new LinearLayout(this);page.setOrientation(1);root.addView(page,new FrameLayout.LayoutParams(-1,-1));bar=new LinearLayout(this);bar.setBackgroundColor(0xff171020);Button settings=new Button(this);settings.setText("PlayHubz  •  Menu");settings.setOnClickListener(v->menu());bar.addView(settings,new LinearLayout.LayoutParams(-1,-2));page.addView(bar);web=new WebView(this);page.addView(web,new LinearLayout.LayoutParams(-1,0,1));web.setBackgroundColor(0xff101019);
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;Uri u=req.getUrl();String host=u.getHost();if("https".equals(u.getScheme())&&"playhubz.lovable.app".equals(host))return false;if("https".equals(u.getScheme())){if("accounts.google.com".equals(host)){new AlertDialog.Builder(MainActivity.this).setTitle("Google sign-in").setMessage("Google blocks embedded sign-in. Open PlayHubz in your browser and sign in there. Browser sessions are separate from this app.").setPositiveButton("Open browser",(d,i)->browser(HOME+"auth")).setNegativeButton("Cancel",null).show();}else browser(u.toString());return true;}return true;}
 @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&retry==null){retry=new Button(MainActivity.this);retry.setText("Connection failed — Retry");root.addView(retry,new FrameLayout.LayoutParams(-1,-2,17));retry.setOnClickListener(x->{root.removeView(retry);retry=null;web.reload();});}}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onShowCustomView(View v,CustomViewCallback c){if(full!=null){c.onCustomViewHidden();return;}full=v;callback=c;web.setVisibility(View.GONE);bar.setVisibility(View.GONE);root.addView(v,new FrameLayout.LayoutParams(-1,-1));setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().getDecorView().setSystemUiVisibility(5894);}
 @Override public void onHideCustomView(){hideFull();}
 });
 web.setDownloadListener((url,agent,disposition,mime,length)->{Uri u=Uri.parse(url);if(!"https".equals(u.getScheme())||!"playhubz.lovable.app".equals(u.getHost())||disposition==null||!disposition.toLowerCase(java.util.Locale.ROOT).contains("attachment")){Toast.makeText(this,"Only explicit website downloads are supported",1).show();return;}new AlertDialog.Builder(this).setTitle("Download file").setMessage("Save this file for offline use if you have permission?").setPositiveButton("Download",(d,i)->{try{String name=URLUtil.guessFileName(url,disposition,mime).replaceAll("[^a-zA-Z0-9._-]","_");DownloadManager.Request request=new DownloadManager.Request(u);request.setTitle(name);request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);request.setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,name);((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(request);}catch(Exception e){Toast.makeText(this,"Download failed",1).show();}}).setNegativeButton("Cancel",null).show();});
 web.loadUrl(HOME);}
 void hideFull(){if(full!=null){root.removeView(full);full=null;web.setVisibility(View.VISIBLE);bar.setVisibility(View.VISIBLE);getWindow().getDecorView().setSystemUiVisibility(0);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);setRequestedOrientation(landscape?ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);WebChromeClient.CustomViewCallback c=callback;callback=null;if(c!=null)c.onCustomViewHidden();}}
 @Override protected void onUserLeaveHint(){super.onUserLeaveHint();if(full!=null&&Build.VERSION.SDK_INT>=26&&getPackageManager().hasSystemFeature("android.software.picture_in_picture")){try{enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(16,9)).build());}catch(Exception ignored){}}}
 @Override public void onBackPressed(){if(full!=null)hideFull();else if(web.canGoBack())web.goBack();else super.onBackPressed();}
}