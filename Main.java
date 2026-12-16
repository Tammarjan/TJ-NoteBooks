package pk.tj.notebooks;
import android.app.*;
import android.os.*;
import android.net.Uri;
import android.content.*;
import android.webkit.*;
import android.widget.Toast;
public class Main extends Activity {
 WebView web;
 int pending;
 protected void onCreate(Bundle b){
  super.onCreate(b);
  getWindow().setStatusBarColor(0xff11594f);
  web=new WebView(this);
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setAllowFileAccess(false);s.setAllowContentAccess(false);
  s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    Uri u=r.getUrl();
    if(u.toString().matches("https://ebooks[.]stbb[.]edu[.]pk/book[.]php[?]id=[0-9]+"))
     launch(new Intent(Intent.ACTION_VIEW,u));
    return true;
   }
  });
  web.addJavascriptInterface(new Files(),"Notebook");
  setContentView(web);
  if(b!=null)pending=b.getInt("id");
  web.loadUrl("file:///android_asset/index.html");
 }
 void launch(Intent i){
  try{startActivity(i);}catch(Exception e){Toast.makeText(this,"Check your PDF reader or browser and try again.",1).show();}
 }
 public class Files {
  @JavascriptInterface public boolean has(int id){return getPreferences(0).contains("pdf"+id);}
  @JavascriptInterface public void pick(int id){runOnUiThread(()->{
   pending=id;
   startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE),1);
  });}
  @JavascriptInterface public void read(int id){runOnUiThread(()->{
   String path=getPreferences(0).getString("pdf"+id,null);
   if(path!=null)launch(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(path),"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
  });}
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("id",pending);}
 protected void onActivityResult(int req,int code,Intent data){
  super.onActivityResult(req,code,data);
  if(req!=1||code!=RESULT_OK||data==null||data.getData()==null)return;
  Uri u=data.getData();
  try{
   getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
   getPreferences(0).edit().putString("pdf"+pending,u.toString()).apply();
   web.evaluateJavascript("draw()",null);
  }catch(Exception e){Toast.makeText(this,"Choose a PDF saved on this device.",1).show();}
 }
 public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
