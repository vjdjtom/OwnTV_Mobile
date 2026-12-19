package app.megatv.lite;
import android.app.Activity;
import android.app.DownloadManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
public class MainActivity extends Activity {
    TextView estado; ListView lista; VideoView video; WebView web; LinearLayout conteudo, carrossel;
    final String BASE="https://megatom.app";
    TextView txt(String s,int tam,int cor){TextView t=new TextView(this);t.setText(s);t.setTextSize(tam);t.setTextColor(cor);return t;}
    GradientDrawable grad(int r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.parseColor("#00E5FF"),Color.parseColor("#7C4DFF"),Color.parseColor("#FF2EA6")});g.setCornerRadius(r);return g;}
    protected void onCreate(Bundle b){super.onCreate(b);
        LinearLayout raiz=new LinearLayout(this);raiz.setOrientation(LinearLayout.VERTICAL);raiz.setBackgroundColor(Color.parseColor("#050818"));
        LinearLayout topo=new LinearLayout(this);topo.setPadding(28,24,28,8);topo.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo=txt("M▶",24,Color.WHITE);logo.setPadding(18,8,18,8);logo.setBackground(grad(18));topo.addView(logo);
        TextView nome=txt(" MegaTV",24,Color.WHITE);nome.setTypeface(Typeface.DEFAULT_BOLD);topo.addView(nome);
        TextView lite=txt(" LITE ",13,Color.WHITE);lite.setBackground(grad(12));topo.addView(lite);
        raiz.addView(topo);
        TextView busca=txt("🔎  Buscar filmes e séries…",15,Color.parseColor("#9AA7C7"));busca.setPadding(28,18,28,18);
        GradientDrawable fundo=new GradientDrawable();fundo.setColor(Color.parseColor("#101736"));fundo.setCornerRadius(28);fundo.setStroke(2,Color.parseColor("#2A335E"));busca.setBackground(fundo);
        LinearLayout buscaBox=new LinearLayout(this);buscaBox.setPadding(24,8,24,8);buscaBox.addView(busca,new LinearLayout.LayoutParams(-1,-2));raiz.addView(buscaBox);
        ScrollView scroll=new ScrollView(this);conteudo=new LinearLayout(this);conteudo.setOrientation(LinearLayout.VERTICAL);conteudo.setPadding(24,8,24,16);scroll.addView(conteudo);
        estado=txt("Entraram agora",22,Color.WHITE);estado.setTypeface(Typeface.DEFAULT_BOLD);conteudo.addView(estado);
        HorizontalScrollView hs=new HorizontalScrollView(this);carrossel=new LinearLayout(this);hs.addView(carrossel);conteudo.addView(hs);
        LinearLayout acoes=new LinearLayout(this);
        Button bv=new Button(this);bv.setText("▶ Vídeo MegaTV");bv.setOnClickListener(v->tocarVideo());acoes.addView(bv,new LinearLayout.LayoutParams(0,-2,1));
        Button bd=new Button(this);bd.setText("⬇ Baixar abertura");bd.setOnClickListener(v->baixar());acoes.addView(bd,new LinearLayout.LayoutParams(0,-2,1));
        conteudo.addView(acoes);
        video=new VideoView(this);video.setVisibility(View.GONE);conteudo.addView(video,new LinearLayout.LayoutParams(-1,420));
        web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.setVisibility(View.GONE);conteudo.addView(web,new LinearLayout.LayoutParams(-1,900));
        lista=new ListView(this);conteudo.addView(lista,new LinearLayout.LayoutParams(-1,900));
        raiz.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout abas=new LinearLayout(this);abas.setBackgroundColor(Color.parseColor("#0A1028"));abas.setPadding(8,10,8,14);
        String[][] tabs={{"⌂","Início"},{"▦","Biblioteca"},{"📺","TV ao vivo"},{"⚽","Esportes"},{"👤","Conta"}};
        for(int i=0;i<tabs.length;i++){final int idx=i;TextView t=txt(tabs[i][0]+"\n"+tabs[i][1],12,Color.WHITE);t.setGravity(Gravity.CENTER);t.setOnClickListener(v->aba(idx));abas.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
        raiz.addView(abas);setContentView(raiz);aba(0);}
    void aba(int i){web.setVisibility(i==4?View.VISIBLE:View.GONE);lista.setVisibility(i==4?View.GONE:View.VISIBLE);
        if(i==4){estado.setText("Conta MegaTV");web.loadUrl(BASE+"/entrar");return;}
        String[] urls={"/api/novidades","/api/minha-lista","/api/canais","/api/jogos?days=7"};
        String[] tit={"Entraram agora","Biblioteca","TV ao vivo • Premium","Esportes • Jogos da semana"};
        estado.setText(tit[i]);buscar(urls[i],i==0);}
    void buscar(String path,boolean posters){new Thread(()->{String msg;List<String> itens=new ArrayList<>();List<String[]> cards=new ArrayList<>();
        try{HttpURLConnection c=(HttpURLConnection)new URL(BASE+path).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(8000);
            int code=c.getResponseCode();InputStream in=code<400?c.getInputStream():c.getErrorStream();
            String txt=new Scanner(in,"UTF-8").useDelimiter("\\A").next();
            if(code==401)msg="Entre na sua conta para continuar.";
            else if(code==403)msg="Conteúdo exclusivo para assinantes Premium.";
            else{msg=null;JSONObject o=new JSONObject(txt);JSONArray a=null;
                for(String k:new String[]{"items","results","games","canais","channels","data"})if(o.has(k)&&o.optJSONArray(k)!=null){a=o.optJSONArray(k);break;}
                if(a!=null)for(int j=0;j<Math.min(a.length(),40);j++){JSONObject it=a.optJSONObject(j);if(it==null)continue;
                    String t=it.optString("title",it.optString("name",""));
                    if(t.isEmpty()&&it.has("home"))t=it.optString("home")+" x "+it.optString("away");
                    String s=it.optString("country",it.optString("category",it.optString("leagueName","")));
                    String p=it.optString("poster",it.optString("posterPath",it.optString("poster_path",it.optString("image",""))));
                    if(!t.isEmpty()){itens.add(t+(s.isEmpty()?"":" • "+s));cards.add(new String[]{t,p});}}}
        }catch(Exception e){msg="Sem ligação. Tente novamente.";}
        if(itens.isEmpty())itens.add(msg==null?"Nada por aqui ainda.":msg);
        final String msgFinal=msg;runOnUiThread(()->{if(msgFinal!=null)estado.setText(msgFinal);lista.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,itens));
            carrossel.removeAllViews();if(posters)for(String[] card:cards)carrossel.addView(cartao(card[0],card[1]));});
    }).start();}
    View cartao(String titulo,String poster){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(8,8,8,8);
        ImageView img=new ImageView(this);img.setScaleType(ImageView.ScaleType.CENTER_CROP);img.setBackground(grad(24));
        box.addView(img,new LinearLayout.LayoutParams(300,440));
        TextView t=txt(titulo,13,Color.WHITE);t.setMaxLines(2);box.addView(t,new LinearLayout.LayoutParams(300,-2));
        if(poster!=null&&!poster.isEmpty()){String url=poster.startsWith("http")?poster:"https://image.tmdb.org/t/p/w342"+(poster.startsWith("/")?poster:"/"+poster);
            new Thread(()->{try{Bitmap bm=BitmapFactory.decodeStream(new URL(url).openStream());runOnUiThread(()->img.setImageBitmap(bm));}catch(Exception ignored){}}).start();}
        return box;}
    void tocarVideo(){video.setVisibility(View.VISIBLE);video.setVideoURI(Uri.parse(BASE+"/brand/abertura-megatom.mp4"));
        video.setOnPreparedListener(mp->{mp.setLooping(true);video.start();estado.setText("Vídeo MegaTV tocando");});}
    void baixar(){DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        DownloadManager.Request r=new DownloadManager.Request(Uri.parse(BASE+"/brand/abertura-megatom.mp4"));
        r.setTitle("Abertura MegaTV");r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        r.setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,"abertura-megatom.mp4");
        dm.enqueue(r);estado.setText("Download iniciado — progresso na notificação");}
}
