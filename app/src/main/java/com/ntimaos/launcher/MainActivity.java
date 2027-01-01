package com.ntimaos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int INK=0xff17244d, BLUE=0xff4778ed, VIOLET=0xff9278e8;
    private static final int MUTED=0xff7783a5, PAPER=0xfff7f8ff, LINE=0xffdce3f7;
    private final ArrayList<ResolveInfo> apps=new ArrayList<>();
    private final HashSet<String> favorites=new HashSet<>();
    private final HashMap<String,Drawable> iconCache=new HashMap<>();
    private FrameLayout root;
    private LinearLayout content;
    private int currentPage=0;
    private TextView clockView,dateView,batteryView;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable clockTick=new Runnable(){@Override public void run(){
        if(clockView!=null) clockView.setText(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()));
        if(dateView!=null) dateView.setText(new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("pt","PT")).format(new Date()));
        if(batteryView!=null) batteryView.setText(batteryPercent());
        handler.postDelayed(this,30000);
    }};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(0xffedf1ff);
        getWindow().setNavigationBarColor(0xffedf1ff);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        loadFavorites(); loadApps(); showPage(0);
    }
    @Override protected void onResume(){super.onResume();loadApps();handler.removeCallbacks(clockTick);handler.post(clockTick);}
    @Override protected void onPause(){handler.removeCallbacks(clockTick);super.onPause();}
    private void loadFavorites(){
        favorites.clear();
        favorites.addAll(getSharedPreferences("ntimaos_preferences",MODE_PRIVATE).getStringSet("favorite_apps",new HashSet<String>()));
    }
    private void toggleFavorite(ResolveInfo info){
        String pkg=info.activityInfo.packageName;
        if(favorites.contains(pkg)) favorites.remove(pkg); else favorites.add(pkg);
        getSharedPreferences("ntimaos_preferences",MODE_PRIVATE).edit().putStringSet("favorite_apps",new HashSet<>(favorites)).apply();
        iconCache.clear();
        Toast.makeText(this,favorites.contains(pkg)?"Adicionada aos favoritos":"Removida dos favoritos",Toast.LENGTH_SHORT).show();
        if(currentPage==0) showPage(0); else if(currentPage==1) showPage(1);
    }
    private ArrayList<ResolveInfo> orbitApps(){
        ArrayList<ResolveInfo> ordered=new ArrayList<>();
        for(ResolveInfo info:apps) if(favorites.contains(info.activityInfo.packageName)) ordered.add(info);
        if(ordered.isEmpty()) ordered.addAll(apps);
        return ordered;
    }
    private Drawable appIcon(ResolveInfo info){
        String pkg=info.activityInfo.packageName;
        Drawable cached=iconCache.get(pkg);
        if(cached==null){try{cached=info.loadIcon(getPackageManager());iconCache.put(pkg,cached);}catch(Exception ignored){cached=getDrawable(android.R.drawable.sym_def_app_icon);}}
        return cached;
    }
    private void loadApps(){
        apps.clear();
        iconCache.clear();
        Intent q=new Intent(Intent.ACTION_MAIN,null);q.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found=getPackageManager().queryIntentActivities(q,0);
        if(found!=null) for(ResolveInfo r:found){
            if(!r.activityInfo.packageName.equals(getPackageName())) apps.add(r);
        }
        Collections.sort(apps,(a,b)->label(a).compareToIgnoreCase(label(b)));
    }
    private String label(ResolveInfo r){return r.loadLabel(getPackageManager()).toString();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    private TextView txt(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);return t;
    }
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void showPage(int page){
        currentPage=page;clockView=null;dateView=null;batteryView=null;
        root=new FrameLayout(this);root.addView(new Aurora());
        LinearLayout shell=row();root.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        shell.addView(sidebar(),new LinearLayout.LayoutParams(dp(54),-1));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);scroll.setClipToPadding(false);
        content=col();content.setPadding(dp(13),dp(14),dp(14),dp(22));scroll.addView(content);
        shell.addView(scroll,new LinearLayout.LayoutParams(0,-1,1));setContentView(root);
        if(page==0)home();else if(page==1)applications("");else if(page==2)widgets();else if(page==3)quickPanel();else if(page==4)notifications();else settingsPage();
    }
    private void navButton(LinearLayout rail,String glyph,String hint,Runnable action){
        TextView v=txt(glyph,20,INK,true);v.setGravity(Gravity.CENTER);v.setContentDescription(hint);
        rail.addView(v,new LinearLayout.LayoutParams(dp(44),dp(47)));v.setOnClickListener(w->action.run());
    }
    private View sidebar(){
        LinearLayout rail=col();rail.setGravity(Gravity.CENTER_HORIZONTAL);rail.setPadding(0,dp(12),0,dp(9));
        rail.setBackground(shape(0xeef9faff,25,0xffdce5fa));rail.setElevation(dp(7));
        navButton(rail,"⌂","Início",()->showPage(0));
        navButton(rail,"▦","Aplicações",()->showPage(1));
        navButton(rail,"⌁","Wi-Fi",()->openSettings(Settings.ACTION_WIFI_SETTINGS));
        navButton(rail,"ᛒ","Bluetooth",()->openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        navButton(rail,"♧","Notificações",()->showPage(4));
        navButton(rail,"⚙","Definições",()->showPage(5));
        View spacer=new View(this);rail.addView(spacer,new LinearLayout.LayoutParams(1,0,1));
        batteryView=txt(batteryPercent(),10,BLUE,true);batteryView.setGravity(Gravity.CENTER);rail.addView(batteryView,new LinearLayout.LayoutParams(dp(44),dp(34)));
        navButton(rail,"⋯","Painel rápido",()->showPage(3));
        return rail;
    }
    private String batteryPercent(){
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(b==null)return "ϟ";
        int level=b.getIntExtra("level",-1),scale=b.getIntExtra("scale",100);
        return level<0?"ϟ":Math.round(level*100f/Math.max(1,scale))+"%";
    }
    private void home(){
        LinearLayout top=row();top.addView(txt("NtimaOS",22,INK,true),new LinearLayout.LayoutParams(0,dp(39),1));
        top.addView(txt("Inspira. Organiza. Conecta.",9,MUTED,true));content.addView(top);
        LinearLayout greeting=row();greeting.setPadding(0,dp(8),0,dp(4));
        TextView mark=txt("N",17,Color.WHITE,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(BLUE,24,0xffa9bcff));
        greeting.addView(mark,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout words=col();words.setPadding(dp(10),0,0,0);
        words.addView(txt("O teu espaço digital",13,INK,true));words.addView(txt("Tudo no seu lugar.",10,MUTED,false));
        greeting.addView(words,new LinearLayout.LayoutParams(0,dp(47),1));
        TextView bell=txt("♧",20,INK,true);bell.setGravity(Gravity.CENTER);bell.setBackground(shape(PAPER,24,LINE));
        greeting.addView(bell,new LinearLayout.LayoutParams(dp(40),dp(40)));bell.setOnClickListener(v->showPage(4));
        LinearLayout.LayoutParams gr=new LinearLayout.LayoutParams(-1,dp(54));gr.topMargin=dp(7);content.addView(greeting,gr);

        clockView=txt(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),54,INK,true);clockView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(76));cp.topMargin=dp(2);content.addView(clockView,cp);
        dateView=txt(new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("pt","PT")).format(new Date()),12,MUTED,false);
        dateView.setGravity(Gravity.CENTER);content.addView(dateView);
        TextView search=txt("⌕    Pesquisar aplicações",14,MUTED,false);search.setPadding(dp(16),0,dp(12),0);
        search.setBackground(shape(0xf8ffffff,25,0xffe0e6f7));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(48));sp.topMargin=dp(16);content.addView(search,sp);
        search.setOnClickListener(v->showPage(1));

        LinearLayout feature=col();feature.setPadding(dp(16),dp(12),dp(15),dp(12));
        feature.setBackground(shape(0xeef9faff,20,0xffffffff));feature.setElevation(dp(8));
        feature.addView(txt("PROJECTO EM DESTAQUE",9,BLUE,true));
        feature.addView(txt("TUNGAMOYO",20,INK,true));
        feature.addView(txt("Reconstruindo a alma da história",11,MUTED,false));
        TextView open=txt("Explorar projecto   ↗",10,BLUE,true);feature.addView(open);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,dp(104));fp.topMargin=dp(14);content.addView(feature,fp);
        feature.setOnClickListener(v->Toast.makeText(this,"Área de projectos em preparação.",Toast.LENGTH_SHORT).show());

        LinearLayout section=row();section.addView(txt("Aplicações em órbita",15,INK,true),new LinearLayout.LayoutParams(0,dp(40),1));
        TextView all=txt("VER TODAS  ›",9,BLUE,true);section.addView(all);all.setOnClickListener(v->showPage(1));
        LinearLayout.LayoutParams sec=new LinearLayout.LayoutParams(-1,dp(40));sec.topMargin=dp(8);content.addView(section,sec);
        Orbit orbit=new Orbit();content.addView(orbit,new LinearLayout.LayoutParams(-1,dp(245)));
        TextView hint=txt("Desliza em qualquer direcção para rodar",10,MUTED,false);hint.setGravity(Gravity.CENTER);content.addView(hint);
        LinearLayout dock=row();dock.setGravity(Gravity.CENTER);dock.setPadding(dp(5),dp(7),dp(5),dp(7));
        dock.setBackground(shape(0xf7ffffff,22,0xffffffff));dock.setElevation(dp(8));
        String[] names={"Telefone","Mensagens","Câmara","Aplicações"};String[] glyph={"☎","✉","◎","▦"};
        for(int i=0;i<4;i++){final int ix=i;LinearLayout cell=col();cell.setGravity(Gravity.CENTER);
            TextView ic=txt(glyph[i],21,BLUE,true);ic.setGravity(Gravity.CENTER);cell.addView(ic);
            TextView nm=txt(names[i],9,INK,true);nm.setGravity(Gravity.CENTER);cell.addView(nm);
            dock.addView(cell,new LinearLayout.LayoutParams(0,dp(52),1));
            cell.setOnClickListener(v->{if(ix==3)showPage(1);else launchNamed(names[ix]);});
        }
        LinearLayout.LayoutParams dockp=new LinearLayout.LayoutParams(-1,dp(66));dockp.topMargin=dp(13);content.addView(dock,dockp);
        addDots();
    }
    private void addDots(){
        LinearLayout dots=row();dots.setGravity(Gravity.CENTER);
        for(int i=0;i<3;i++){View d=new View(this);d.setBackground(shape(i==0?BLUE:0x557b8bb5,8,0));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(i==0?17:6),dp(6));p.setMargins(dp(3),dp(12),dp(3),0);dots.addView(d,p);}
        content.addView(dots);
    }
    private void applications(String query){
        header("Aplicações","Biblioteca completa • "+apps.size()+" aplicações");
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Pesquisar aplicações…");
        search.setPadding(dp(15),0,dp(15),0);search.setBackground(shape(0xffffffff,22,LINE));
        content.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        GridLayout grid=new GridLayout(this);grid.setColumnCount(4);
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(12);content.addView(grid,gp);
        Runnable fill=()->{
            grid.removeAllViews();String term=search.getText().toString().trim().toLowerCase(Locale.ROOT);
            for(ResolveInfo info:apps){if(!label(info).toLowerCase(Locale.ROOT).contains(term))continue;
                LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(3),dp(7),dp(3),dp(5));
                tile.setBackground(shape(0xeefbfcff,17,0xffe9edfa));
                ImageView icon=new ImageView(this);icon.setImageDrawable(info.loadIcon(getPackageManager()));
                tile.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
                TextView name=txt(label(info),9,INK,false);name.setGravity(Gravity.CENTER);name.setMaxLines(2);
                name.setContentDescription(label(info)+(favorites.contains(info.activityInfo.packageName)?", favorito":""));
                tile.addView(name,new LinearLayout.LayoutParams(-1,dp(30)));
                GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.height=dp(83);
                lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);lp.setMargins(dp(3),dp(3),dp(3),dp(3));
                grid.addView(tile,lp);tile.setOnClickListener(v->openApp(info));
                tile.setOnLongClickListener(v->{toggleFavorite(info);return true;});
            }
            if(grid.getChildCount()==0){TextView empty=txt("Nenhuma aplicação encontrada.",12,MUTED,false);grid.addView(empty);}
        };
        fill.run();search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){fill.run();}
            public void afterTextChanged(Editable e){}
        });
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        TextView tip=txt("Toque para abrir • mantenha premido para marcar favorito",9,MUTED,false);tip.setGravity(Gravity.CENTER);content.addView(tip);
    }
    private View widget(String title,String sub,String symbol){
        LinearLayout c=col();c.setPadding(dp(13),dp(11),dp(12),dp(10));
        c.setBackground(shape(0xeefbfcff,18,Color.WHITE));c.setElevation(dp(5));
        c.addView(txt(symbol,20,BLUE,true));c.addView(txt(title,15,INK,true));c.addView(txt(sub,10,MUTED,false));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-1);p.setMargins(dp(4),dp(5),dp(4),dp(7));c.setLayoutParams(p);return c;
    }
    private void widgets(){
        header("Widgets","Informação útil, num só olhar");
        LinearLayout r=row();r.addView(widget("Hora e data","Relógio do sistema","◷"),new LinearLayout.LayoutParams(0,dp(116),1));
        r.addView(widget("Meteorologia","Adicionar localização","☼"),new LinearLayout.LayoutParams(0,dp(116),1));content.addView(r);
        LinearLayout r2=row();r2.addView(widget("Bateria",batteryPercent()+" de carga","ϟ"),new LinearLayout.LayoutParams(0,dp(116),1));
        r2.addView(widget("Agenda","Próximos compromissos","▦"),new LinearLayout.LayoutParams(0,dp(116),1));content.addView(r2);
        content.addView(widget("Tungamoyo","Reconstruindo a alma da história","✦"),new LinearLayout.LayoutParams(-1,dp(105)));
        content.addView(txt("Os widgets demonstrativos serão ligados a fontes de dados nas próximas versões.",10,MUTED,false));
    }
    private void quickPanel(){
        header("Painel rápido","Atalhos para controlos do dispositivo");
        String[] names={"Wi-Fi","Bluetooth","Dados móveis","Som","Ecrã","Segurança","Notificações","Definições"};
        String[] glyph={"⌁","ᛒ","▥","♫","☼","♙","♧","⚙"};
        for(int i=0;i<names.length;i+=2){LinearLayout r=row();
            for(int j=i;j<Math.min(i+2,names.length);j++){final int ix=j;LinearLayout card=col();
                card.setPadding(dp(13),dp(11),dp(8),dp(10));card.setBackground(shape(0xf5ffffff,17,0xffe6ebfa));card.setElevation(dp(4));
                card.addView(txt(glyph[j],22,BLUE,true));card.addView(txt(names[j],12,INK,true));
                r.addView(card,new LinearLayout.LayoutParams(0,dp(83),1));
                card.setOnClickListener(v->{switch(ix){
                    case 0:openSettings(Settings.ACTION_WIFI_SETTINGS);break;
                    case 1:openSettings(Settings.ACTION_BLUETOOTH_SETTINGS);break;
                    case 2:openSettings("android.settings.DATA_USAGE_SETTINGS");break;
                    case 3:openSettings("android.settings.SOUND_SETTINGS");break;
                    case 4:openSettings(Settings.ACTION_DISPLAY_SETTINGS);break;
                    case 5:openSettings(Settings.ACTION_SECURITY_SETTINGS);break;
                    case 6:openSettings("android.settings.NOTIFICATION_SETTINGS");break;
                    default:openSettings(Settings.ACTION_SETTINGS);
                }});
            }
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(91));p.bottomMargin=dp(8);content.addView(r,p);
        }
    }
    private void notifications(){
        header("Notificações","Centro de actividade");
        content.addView(widget("Notificações do Android","As notificações são apresentadas e geridas pelo sistema. Abre o painel de notificações do dispositivo para as consultar.","♧"),new LinearLayout.LayoutParams(-1,dp(140)));
        actionRow("Definições de notificações",()->openSettings("android.settings.NOTIFICATION_SETTINGS"));
    }
    private void settingsPage(){
        header("Definições","Configura a experiência NtimaOS");
        actionRow("Definições do Android",()->openSettings(Settings.ACTION_SETTINGS));
        actionRow("Wi-Fi e ligações",()->openSettings(Settings.ACTION_WIFI_SETTINGS));
        actionRow("Bluetooth",()->openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        actionRow("Ecrã e brilho",()->openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        actionRow("Segurança e privacidade",()->openSettings(Settings.ACTION_SECURITY_SETTINGS));
        actionRow("Aplicações instaladas",()->openSettings(Settings.ACTION_APPLICATION_SETTINGS));
        actionRow("Escolher ecrã inicial",()->openSettings(Settings.ACTION_HOME_SETTINGS));
        content.addView(txt("NtimaOS • Inspira. Organiza. Conecta.",10,MUTED,false));
    }
    private void actionRow(String title,Runnable action){
        TextView t=txt("⚙    "+title+"     ›",13,INK,true);t.setPadding(dp(14),0,dp(10),0);
        t.setBackground(shape(0xf5ffffff,16,0xffe5eafa));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(53));p.bottomMargin=dp(8);content.addView(t,p);t.setOnClickListener(v->action.run());
    }
    private void header(String title,String subtitle){
        TextView back=txt("‹   "+title,24,INK,true);content.addView(back,new LinearLayout.LayoutParams(-1,dp(47)));
        back.setOnClickListener(v->showPage(0));content.addView(txt(subtitle,11,MUTED,false),new LinearLayout.LayoutParams(-1,dp(30)));
    }
    private void openSettings(String action){
        try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
    }
    private void launchNamed(String name){
        String key=name.toLowerCase(Locale.ROOT);
        for(ResolveInfo r:apps)if(label(r).toLowerCase(Locale.ROOT).contains(key)){openApp(r);return;}
        if(name.equals("Câmara")){try{startActivity(new Intent("android.media.action.IMAGE_CAPTURE"));return;}catch(Exception ignored){}}
        showPage(1);
    }
    private void openApp(ResolveInfo r){
        Intent i=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);
        if(i!=null)try{startActivity(i);}catch(Exception e){Toast.makeText(this,"Não foi possível abrir a aplicação.",Toast.LENGTH_SHORT).show();}
    }
    @Override public void onBackPressed(){if(currentPage!=0)showPage(0);else super.onBackPressed();}

    private class Aurora extends View{
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Aurora(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();
            p.setShader(new LinearGradient(0,0,w,h,new int[]{0xfff3f6ff,0xffdce6ff,0xffeee8ff,0xfff8f8ff},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p);p.setShader(null);
            wave(c,w,h,.18f,.39f,0x553e8cff,0x223d7aff);
            wave(c,w,h,.55f,.74f,0x443a74ff,0x225b9dff);
            wave(c,w,h,.84f,1.04f,0x334d8aff,0x224f5fff);
            p.setShader(new RadialGradient(w*.87f,h*.24f,w*.52f,new int[]{0x335d80ff,0x003b78ff},null,Shader.TileMode.CLAMP));
            c.drawCircle(w*.87f,h*.24f,w*.52f,p);p.setShader(null);
        }
        private void wave(Canvas c,float w,float h,float y1,float y2,int a,int b){
            Path path=new Path();path.moveTo(-w*.2f,h*y1);path.cubicTo(w*.25f,h*(y1-.13f),w*.62f,h*(y1+.16f),w*1.2f,h*(y1-.04f));
            path.lineTo(w*1.2f,h*y2);path.cubicTo(w*.6f,h*(y2+.13f),w*.25f,h*(y2-.14f),-w*.2f,h*y2);path.close();
            p.setShader(new LinearGradient(0,h*y1,w,h*y2,a,b,Shader.TileMode.CLAMP));c.drawPath(path,p);p.setShader(null);
        }
    }
    private class Orbit extends View{
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ArrayList<RectF> hit=new ArrayList<>();
        private final ArrayList<ResolveInfo> hitApps=new ArrayList<>();
        private float rotation=0,lastAngle;
        private boolean moved=false,tracking=false;
        Orbit(){super(MainActivity.this);setContentDescription("Roda de aplicações. Deslize para rodar, toque numa aplicação para abrir ou no centro para ver todas.");}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            float cx=getWidth()/2f,cy=getHeight()/2f;
            float r=Math.min(getWidth(),getHeight())*.37f;
            hit.clear();hitApps.clear();
            p.setShader(new RadialGradient(cx,cy,r*1.8f,new int[]{0x66ffffff,0x333d7cff,0x003b70ff},null,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,r*1.8f,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(dp(2));
            p.setShader(new LinearGradient(cx-r,cy-r,cx+r,cy+r,BLUE,VIOLET,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,r,p);p.setStrokeWidth(dp(1));p.setColor(0x66849bea);p.setShader(null);c.drawCircle(cx,cy,r*.70f,p);
            p.setStyle(Paint.Style.FILL);
            ArrayList<ResolveInfo> ordered=orbitApps();
            int n=Math.min(12,ordered.size());
            for(int i=0;i<n;i++){
                ResolveInfo info=ordered.get(i);
                double a=-Math.PI/2+Math.PI*2*i/Math.max(1,n)+rotation;
                float x=cx+(float)Math.cos(a)*r,y=cy+(float)Math.sin(a)*r,sz=dp(28);
                p.setColor(0xfffbfcff);p.setShadowLayer(dp(8),dp(1),dp(3),0x66506bc0);c.drawCircle(x,y,sz,p);p.clearShadowLayer();
                Drawable d=appIcon(info);int z=dp(34);
                d.setBounds((int)x-z/2,(int)y-z/2,(int)x+z/2,(int)y+z/2);
                try{d.draw(c);}catch(Exception ignored){}
                hit.add(new RectF(x-sz,y-sz,x+sz,y+sz));hitApps.add(info);
            }
            p.setColor(0xfffbfcff);p.setShadowLayer(dp(12),0,dp(4),0x77536bc0);c.drawCircle(cx,cy,dp(47),p);p.clearShadowLayer();
            p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setColor(INK);p.setTextSize(dp(14));c.drawText("Ntima",cx,cy+dp(1),p);
            p.setTextSize(dp(8));p.setColor(MUTED);c.drawText(favorites.isEmpty()?"APLICAÇÕES":"FAVORITOS",cx,cy+dp(16),p);
        }
        private float angle(float x,float y){return (float)Math.atan2(y-getHeight()/2f,x-getWidth()/2f);}
        private float delta(float now,float before){
            float d=now-before;
            while(d>(float)Math.PI)d-=2f*(float)Math.PI;
            while(d<-(float)Math.PI)d+=2f*(float)Math.PI;
            return d;
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX(),y=e.getY();
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    lastAngle=angle(x,y);moved=false;tracking=true;return true;
                case MotionEvent.ACTION_MOVE:
                    if(!tracking)return true;
                    float cx=getWidth()/2f,cy=getHeight()/2f;
                    float radius=(float)Math.hypot(x-cx,y-cy);
                    if(radius>dp(48)){
                        float a=angle(x,y);
                        if(!moved){lastAngle=a;moved=true;}
                        else rotation+=delta(a,lastAngle);
                        lastAngle=a;
                        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                        invalidate();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    tracking=false;
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                    if(moved){performClick();return true;}
                    for(int i=0;i<hit.size();i++)if(hit.get(i).contains(x,y)){openApp(hitApps.get(i));performClick();return true;}
                    showPage(1);performClick();return true;
                case MotionEvent.ACTION_CANCEL:
                    tracking=false;moved=false;
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                    return true;
            }
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}