package com.playhubz.app;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.widget.*;
public class MainActivity extends Activity {
 WebView web; FrameLayout root; View full; WebChromeClient.CustomViewCallback callback;
 public void onCreate(Bundle b){super.onCreate(b);root=new FrameLayout(this);root.setBackgroundColor(0xff101019);setContentView(root);web=new WebView(this);root.addView(web,new FrameLayout.LayoutParams(-1,-1));web.setBackgroundColor(0xff101019);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.setWebViewClient(new WebViewClient(){public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()){Button retry=new Button(MainActivity.this);retry.setText("Connection failed — Retry");root.addView(retry,new FrameLayout.LayoutParams(-1,-2,17));retry.setOnClickListener(x->{root.removeView(retry);web.reload();});}}});web.setWebChromeClient(new WebChromeClient(){public void onShowCustomView(View v,CustomViewCallback c){full=v;callback=c;web.setVisibility(View.GONE);root.addView(v,new FrameLayout.LayoutParams(-1,-1));getWindow().getDecorView().setSystemUiVisibility(5894);}public void onHideCustomView(){hideFull();}});web.loadUrl("https://playhubz.lovable.app/");}
 void hideFull(){if(full!=null){root.removeView(full);full=null;web.setVisibility(View.VISIBLE);getWindow().getDecorView().setSystemUiVisibility(0);callback.onCustomViewHidden();}}
 @Override public void onBackPressed(){if(full!=null)hideFull();else if(web.canGoBack())web.goBack();else super.onBackPressed();}
}