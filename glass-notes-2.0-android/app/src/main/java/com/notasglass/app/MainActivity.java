package com.notasglass.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.graphics.Color;
import android.view.Window;
import android.view.WindowManager;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  private WebView web;
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().setStatusBarColor(Color.rgb(9,13,24));
    getWindow().setNavigationBarColor(Color.rgb(9,13,24));
    if (android.os.Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
    web = new WebView(this);
    web.setBackgroundColor(Color.rgb(9,13,24));
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true); s.setDatabaseEnabled(true);
    web.addJavascriptInterface(new GlassBridge(), "GlassAI");
    web.setWebChromeClient(new WebChromeClient());
    web.loadUrl("file:///android_asset/index.html");
    setContentView(web);
  }
  private class GlassBridge {
    @JavascriptInterface public void ask(String prompt, String apiKey, String callbackId) {
      executor.execute(() -> {
        boolean ok=false; String result="";
        try {
          if(apiKey==null || apiKey.trim().isEmpty()) throw new Exception("Configure uma chave Gemini em Ajustes.");
          URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="+URLEncoder.encode(apiKey,"UTF-8"));
          HttpURLConnection c=(HttpURLConnection)url.openConnection();
          c.setRequestMethod("POST"); c.setConnectTimeout(20000); c.setReadTimeout(60000);
          c.setRequestProperty("Content-Type","application/json; charset=utf-8"); c.setDoOutput(true);
          JSONObject part=new JSONObject().put("text",prompt);
          JSONObject content=new JSONObject().put("parts",new JSONArray().put(part));
          JSONObject body=new JSONObject().put("contents",new JSONArray().put(content));
          try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
          int code=c.getResponseCode(); InputStream is=(code>=200&&code<300)?c.getInputStream():c.getErrorStream();
          ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n;
          while((n=is.read(buf))!=-1)out.write(buf,0,n);
          String raw=out.toString("UTF-8");
          if(code<200||code>=300) throw new Exception("API respondeu HTTP "+code+": "+raw);
          JSONObject data=new JSONObject(raw);
          result=data.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
          ok=true;
        } catch(Exception e){result=e.getMessage()==null?"Erro desconhecido":e.getMessage();}
        final boolean success=ok; final String answer=result;
        runOnUiThread(()->{
          String js="window["+JSONObject.quote(callbackId)+"]("+success+","+JSONObject.quote(answer)+")";
          web.evaluateJavascript(js,null);
        });
      });
    }
  }
  @Override public void onBackPressed(){ if(web!=null && web.canGoBack())web.goBack(); else super.onBackPressed(); }
  @Override protected void onDestroy(){executor.shutdown();super.onDestroy();}
}