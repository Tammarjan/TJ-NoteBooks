package pk.tj.notebooks.online;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.print.*;
import android.webkit.*;
import android.widget.*;
import android.view.*;
import android.graphics.Color;
public class Main extends Activity {
 static final String SITE="https://tammarjan.github.io/TJ-NoteBooks/";
 WebView web;
 ValueCallback<Uri[]> picker;
 boolean trusted(String url){if(url==null)return false;Uri u=Uri.parse(url);return "https".equals(u.getScheme())&&"tammarjan.github.io".equalsIgnoreCase(u.getHost())&&u.getPort()==-1&&u.getPath()!=null&&u.getPath().startsWith("/TJ-NoteBooks/");}
 void external(String url){try{Uri u=Uri.parse(url);if("https".equals(u.getScheme()))startActivity(new Intent(Intent.ACTION_VIEW,u));else Toast.makeText(this,"Open the site in your browser for private PDF downloads.",1).show();}catch(Exception e){Toast.makeText(this,"No browser available",1).show();}}
 @Override public void onCreate(Bundle b){super.onCreate(b);
 getWindow().setStatusBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);LinearLayout bar=new LinearLayout(this);
 Button home=new Button(this);home.setText("Library");home.setOnClickListener(v->web.loadUrl(SITE));
 Button browser=new Button(this);browser.setText("Open in browser");browser.setOnClickListener(v->external(trusted(web.getUrl())?web.getUrl():SITE));
 Button refresh=new Button(this);refresh.setText("Reload");refresh.setOnClickListener(v->web.reload());
 bar.addView(home,new LinearLayout.LayoutParams(0,-2,1));bar.addView(browser,new LinearLayout.LayoutParams(0,-2,2));bar.addView(refresh,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);
 web=new WebView(this);root.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
 web.addJavascriptInterface(new Native(),"TJNative");
 web.setWebViewClient(new WebViewClient(){
 public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String url=r.getUrl().toString();if(trusted(url)&&!url.endsWith(".pdf"))return false;external(url);return true;}
 public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())Toast.makeText(Main.this,"Unable to load website. Check connection or Pages deployment.",Toast.LENGTH_LONG).show();}
 });
 web.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> callback,FileChooserParams p){if(!trusted(web.getUrl()))return false;if(picker!=null)picker.onReceiveValue(null);picker=callback;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,7);return true;}catch(Exception e){picker=null;return false;}}});
 web.setDownloadListener((url,ua,disp,mime,length)->external(url));
 if(b==null||web.restoreState(b)==null)web.loadUrl(SITE);
 }
 public class Native{@JavascriptInterface public void printPage(){runOnUiThread(()->{if(!trusted(web.getUrl()))return;PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);pm.print("TJ NoteBooks",web.createPrintDocumentAdapter("TJ NoteBooks"),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build());});}}
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&picker!=null){picker.onReceiveValue(c==RESULT_OK&&d!=null&&d.getData()!=null?new Uri[]{d.getData()}:null);picker=null;}}
 public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
