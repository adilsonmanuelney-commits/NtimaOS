package com.ntimaos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int NAVY=Color.rgb(13,27,76), BLUE=Color.rgb(0,112,255), PURPLE=Color.rgb(133,65,255);
    private final int MUTED=Color.rgb(92,105,151), WHITE=Color.rgb(247,249,255);
    private final ArrayList<ResolveInfo> apps=new ArrayList<>();
    private FrameLayout root;
    private LinearLayout content;
    private int currentPage=0;
    private HandlerClock clock;
    private final String[] pageNames={"Início","Aplicações","Widgets","Painel rápido","Notificações","Definições"};

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(225,233,255));
        getWindow().setNavigationBarColor(Color.rgb(225,233,255));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        Intent q=new Intent(Intent.ACTION_MAIN,null); q.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found=getPackageManager().queryIntentActivities(q,0);
        if(found!=null) for(ResolveInfo r:found) if(!r.activityInfo.packageName.equals(getPackageName())) apps.add(r);
        Collections.sort(apps,(a,b1)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b1.loadLabel(getPackageManager()).toString()));
        showPage(0);
    }

    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke); return d;
    }
    private TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);return t;
    }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void showPage(int page){
        currentPage=page;
        root=new FrameLayout(this);root.addView(new AuroraWallpaper());
        LinearLayout shell=row();root.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        shell.addView(sidebar(),new LinearLayout.LayoutParams(dp(55),-1));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setClipToPadding(false);
        content=column();content.setPadding(dp(13),dp(17),dp(15),dp(22));sc.addView(content);
        shell.addView(sc,new LinearLayout.LayoutParams(0,-1,1));
        setContentView(root);
        if(page==0)home(); else if(page==1)applications(); else if(page==2)widgets(); else if(page==3)quickPanel(); else if(page==4)notifications(); else settingsPage();
    }

    private View sidebar(){
        LinearLayout rail=column();rail.setGravity(Gravity.CENTER_HORIZONTAL);rail.setPadding(0,dp(12),0,dp(10));
        GradientDrawable bg=shape(Color.argb(150,246,249,255),27,Color.argb(190,255,255,255));rail.setBackground(bg);rail.setElevation(dp(8));
        String[] glyph={"▥","⌁","ᛒ","♧","♙","▣"};
        String[] names={"Rede","Wi-Fi","Bluetooth","Silêncio","Segurança","Bateria"};
        for(int i=0;i<glyph.length;i++){final int ix=i;TextView v=text(glyph[i],21,NAVY,true);v.setGravity(Gravity.CENTER);
            rail.addView(v,new LinearLayout.LayoutParams(dp(48),dp(48)));
            v.setOnClickListener(w->{if(ix==1)openSettings(Settings.ACTION_WIFI_SETTINGS);else if(ix==2)openSettings(Settings.ACTION_BLUETOOTH_SETTINGS);else if(ix==4)openSettings(Settings.ACTION_SECURITY_SETTINGS);else if(ix==0)openSettings(Settings.ACTION_DATA_ROAMING_SETTINGS);else showPage(3);});
        }
        View gap=new View(this);rail.addView(gap,new LinearLayout.LayoutParams(1,0,1));
        TextView bolt=text("ϟ",22,BLUE,true);bolt.setGravity(Gravity.CENTER);rail.addView(bolt,new LinearLayout.LayoutParams(dp(48),dp(35)));
        TextView battery=text("•••",9,MUTED,true);battery.setGravity(Gravity.CENTER);rail.addView(battery);
        TextView arrow=text("›",27,BLUE,true);arrow.setGravity(Gravity.CENTER);rail.addView(arrow,new LinearLayout.LayoutParams(dp(48),dp(50)));
        arrow.setOnClickListener(v->showPage(3));return rail;
    }

    private void home(){
        LinearLayout head=row();TextView logo=text("Ntima OS",22,NAVY,true);head.addView(logo,new LinearLayout.LayoutParams(0,dp(42),1));
        head.addView(text(new SimpleDateFormat("EEE, d MMM",Locale.getDefault()).format(new Date()),12,MUTED,false));content.addView(head);
        LinearLayout welcome=row();welcome.setPadding(0,dp(5),0,0);
        TextView avatar=text("N",17,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(BLUE,30,Color.WHITE));
        welcome.addView(avatar,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout greet=column();greet.setPadding(dp(10),0,0,0);greet.addView(text("Olá! Bem-vindo ao NtimaOS",13,NAVY,true));greet.addView(text("O teu espaço, ao teu ritmo.",10,MUTED,false));
        welcome.addView(greet,new LinearLayout.LayoutParams(0,dp(48),1));
        TextView bell=text("♧",20,NAVY,true);bell.setGravity(Gravity.CENTER);bell.setBackground(shape(WHITE,30,Color.WHITE));welcome.addView(bell,new LinearLayout.LayoutParams(dp(42),dp(42)));bell.setOnClickListener(v->showPage(4));
        LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,dp(55));wp.topMargin=dp(12);content.addView(welcome,wp);

        TextView clock=text(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),48,NAVY,true);clock.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(76));cp.topMargin=dp(4);content.addView(clock,cp);
        TextView date=text(new SimpleDateFormat("EEEE, d 'de' MMMM",new Locale("pt","PT")).format(new Date()),12,MUTED,false);date.setGravity(Gravity.CENTER);content.addView(date);
        TextView search=text("⌕    Pesquisar aplicações",14,MUTED,false);search.setPadding(dp(17),0,dp(12),0);search.setBackground(shape(Color.rgb(248,250,255),28,Color.WHITE));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(49));sp.topMargin=dp(17);content.addView(search,sp);search.setOnClickListener(v->showPage(1));

        LinearLayout project=column();project.setPadding(dp(15),dp(12),dp(12),dp(12));project.setBackground(shape(Color.argb(225,246,249,255),20,Color.WHITE));project.setElevation(dp(9));
        project.addView(text("PROJECTO EM DESTAQUE",9,MUTED,true));project.addView(text("TUNGAMOYO",18,NAVY,true));
        project.addView(text("Reconstruindo a alma da história",11,MUTED,false));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(92));pp.topMargin=dp(14);content.addView(project,pp);

        LinearLayout section=row();TextView quick=text("Acesso rápido",16,NAVY,true);section.addView(quick,new LinearLayout.LayoutParams(0,dp(38),1));
        TextView all=text("VER TODAS  ›",9,BLUE,true);section.addView(all);all.setOnClickListener(v->showPage(1));
        LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(-1,dp(39));qp.topMargin=dp(10);content.addView(section,qp);
        Orbit orbit=new Orbit();content.addView(orbit,new LinearLayout.LayoutParams(-1,dp(255)));
        TextView hint=text("Desliza para rodar • toca para abrir",10,MUTED,false);hint.setGravity(Gravity.CENTER);content.addView(hint);
        LinearLayout dock=row();dock.setGravity(Gravity.CENTER);dock.setPadding(dp(5),dp(7),dp(5),dp(7));dock.setBackground(shape(Color.argb(235,248,250,255),23,Color.WHITE));dock.setElevation(dp(9));
        String[] labels={"Telefone","Mensagens","Câmara","Apps"};String[] icons={"☎","✉","◎","▦"};
        for(int i=0;i<4;i++){final int ix=i;LinearLayout cell=column();cell.setGravity(Gravity.CENTER);
            TextView ic=text(icons[i],21,BLUE,true);ic.setGravity(Gravity.CENTER);cell.addView(ic);
            TextView tx=text(labels[i],9,NAVY,true);tx.setGravity(Gravity.CENTER);cell.addView(tx);
            dock.addView(cell,new LinearLayout.LayoutParams(0,dp(53),1));cell.setOnClickListener(v->{if(ix==3)showPage(1);else launchNamed(labels[ix]);});
        }
        LinearLayout.LayoutParams dp1=new LinearLayout.LayoutParams(-1,dp(67));dp1.topMargin=dp(14);content.addView(dock,dp1);
        addPageDots();
    }

    private void addPageDots(){LinearLayout dots=row();dots.setGravity(Gravity.CENTER);for(int i=0;i<3;i++){View d=new View(this);d.setBackground(shape(i==0?BLUE:Color.argb(80,75,103,180),8,0));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(i==0?17:6),dp(6));p.setMargins(dp(3),dp(13),dp(3),0);dots.addView(d,p);}content.addView(dots);}

    private void applications(){
        header("Aplicações","A tua biblioteca de aplicações");
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Pesquisar aplicações…");search.setPadding(dp(15),0,dp(15),0);search.setBackground(shape(WHITE,22,Color.WHITE));
        content.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        GridLayout grid=new GridLayout(this);grid.setColumnCount(4);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(13);content.addView(grid,gp);
        for(ResolveInfo info:apps){LinearLayout tile=column();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(3),dp(8),dp(3),dp(8));tile.setBackground(shape(Color.argb(185,249,251,255),18,Color.WHITE));
            ImageView icon=new ImageView(this);icon.setImageDrawable(info.loadIcon(getPackageManager()));tile.addView(icon,new LinearLayout.LayoutParams(dp(39),dp(39)));
            TextView name=text(info.loadLabel(getPackageManager()).toString(),9,NAVY,false);name.setGravity(Gravity.CENTER);name.setMaxLines(2);tile.addView(name,new LinearLayout.LayoutParams(-1,dp(30)));
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.height=dp(82);lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);lp.setMargins(dp(3),dp(3),dp(3),dp(3));grid.addView(tile,lp);tile.setOnClickListener(v->openApp(info));
        }
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){for(int i=0;i<grid.getChildCount();i++){View v=grid.getChildAt(i);ResolveInfo info=apps.get(i);v.setVisibility(info.loadLabel(getPackageManager()).toString().toLowerCase().contains(s.toString().toLowerCase())?View.VISIBLE:View.GONE);}}public void afterTextChanged(android.text.Editable e){}});
    }

    private void widgets(){
        header("Widgets","Informação útil, num só olhar");
        LinearLayout r=row();r.addView(widget("09:41","Hora e data","◷"),new LinearLayout.LayoutParams(0,dp(125),1));r.addView(widget("26°","Meteorologia","☀"),new LinearLayout.LayoutParams(0,dp(125),1));content.addView(r);
        LinearLayout r2=row();r2.addView(widget("Bateria","Estado do dispositivo","ϟ"),new LinearLayout.LayoutParams(0,dp(125),1));r2.addView(widget("Agenda","Próximos compromissos","▦"),new LinearLayout.LayoutParams(0,dp(125),1));content.addView(r2);
        content.addView(widget("Música","Controlos multimédia","♫"),new LinearLayout.LayoutParams(-1,dp(115)));
        content.addView(widget("Tungamoyo","Projecto em destaque","✦"),new LinearLayout.LayoutParams(-1,dp(115)));
        content.addView(text("Os valores demonstrativos serão ligados aos dados reais nas próximas etapas.",10,MUTED,false));
    }
    private View widget(String title,String sub,String symbol){LinearLayout c=column();c.setPadding(dp(14),dp(12),dp(12),dp(10));c.setBackground(shape(Color.argb(225,247,249,255),20,Color.WHITE));c.setElevation(dp(7));TextView i=text(symbol,20,BLUE,true);c.addView(i);c.addView(text(title,16,NAVY,true));c.addView(text(sub,10,MUTED,false));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-1);p.setMargins(dp(4),dp(5),dp(4),dp(7));c.setLayoutParams(p);return c;}

    private void quickPanel(){header("Painel rápido","Controlos do dispositivo");String[] names={"Wi-Fi","Bluetooth","Dados móveis","Modo avião","Som","Ecrã","Segurança","Definições"};String[] icons={"⌁","ᛒ","▥","✈","♫","☼","♙","⚙"};for(int i=0;i<names.length;i+=2){LinearLayout r=row();for(int j=i;j<Math.min(i+2,names.length);j++){final int ix=j;LinearLayout card=column();card.setPadding(dp(14),dp(12),dp(10),dp(12));card.setBackground(shape(Color.argb(230,247,250,255),18,Color.WHITE));card.setElevation(dp(6));card.addView(text(icons[j],23,BLUE,true));card.addView(text(names[j],13,NAVY,true));r.addView(card,new LinearLayout.LayoutParams(0,dp(91),1));card.setOnClickListener(v->{if(ix==0)openSettings(Settings.ACTION_WIFI_SETTINGS);else if(ix==1)openSettings(Settings.ACTION_BLUETOOTH_SETTINGS);else if(ix==7)openSettings(Settings.ACTION_SETTINGS);else Toast.makeText(this,"Este controlo depende das permissões do Android.",Toast.LENGTH_SHORT).show();});}LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(98));p.bottomMargin=dp(8);content.addView(r,p);}}
    private void notifications(){header("Notificações","As tuas novidades");content.addView(widget("Central de notificações","O Android gere as notificações do sistema. Usa o painel do dispositivo para as consultar.","♧"),new LinearLayout.LayoutParams(-1,dp(130)));TextView b=text("Abrir definições de notificações  ›",13,BLUE,true);content.addView(b);b.setOnClickListener(v->openSettings("android.settings.NOTIFICATION_SETTINGS"));}
    private void settingsPage(){header("Definições","Personaliza a experiência NtimaOS");String[] n={"Definições do Android","Wi-Fi e ligações","Bluetooth","Segurança e privacidade","Escolher ecrã inicial"};String[] a={Settings.ACTION_SETTINGS,Settings.ACTION_WIFI_SETTINGS,Settings.ACTION_BLUETOOTH_SETTINGS,Settings.ACTION_SECURITY_SETTINGS,Settings.ACTION_HOME_SETTINGS};for(int i=0;i<n.length;i++){final String action=a[i];TextView t=text("⚙    "+n[i]+"     ›",14,NAVY,true);t.setPadding(dp(15),0,dp(10),0);t.setBackground(shape(Color.argb(225,248,250,255),17,Color.WHITE));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(55));p.bottomMargin=dp(9);content.addView(t,p);t.setOnClickListener(v->openSettings(action));}}
    private void header(String title,String subtitle){TextView back=text("‹   "+title,25,NAVY,true);content.addView(back,new LinearLayout.LayoutParams(-1,dp(48)));back.setOnClickListener(v->showPage(0));content.addView(text(subtitle,12,MUTED,false),new LinearLayout.LayoutParams(-1,dp(33)));}

    private void openSettings(String action){try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}
    private void launchNamed(String name){for(ResolveInfo r:apps)if(r.loadLabel(getPackageManager()).toString().toLowerCase().contains(name.toLowerCase())){openApp(r);return;}showPage(1);}
    private void openApp(ResolveInfo r){Intent i=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);if(i!=null)startActivity(i);}
    @Override public void onBackPressed(){if(currentPage!=0)showPage(0);else super.onBackPressed();}

    private class AuroraWallpaper extends View{
        Paint p=new Paint(3);AuroraWallpaper(){super(MainActivity.this);}
        protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();p.setShader(new LinearGradient(0,0,w,h,new int[]{0xfff4f7ff,0xffdce7ff,0xffeee5ff,0xfff8f6ff},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            wave(c,w,h,.19f,.39f,0x553e8cff,0x223d7aff);wave(c,w,h,.55f,.72f,0x443a74ff,0x225b9dff);wave(c,w,h,.83f,1.02f,0x334d8aff,0x224f5fff);
            p.setShader(new RadialGradient(w*.88f,h*.27f,w*.55f,new int[]{0x445c5cff,0x003b78ff},null,Shader.TileMode.CLAMP));c.drawCircle(w*.88f,h*.27f,w*.55f,p);p.setShader(null);
        }
        void wave(Canvas c,float w,float h,float y1,float y2,int col1,int col2){Path path=new Path();path.moveTo(-w*.2f,h*y1);path.cubicTo(w*.25f,h*(y1-.13f),w*.62f,h*(y1+.16f),w*1.2f,h*(y1-.04f));path.lineTo(w*1.2f,h*y2);path.cubicTo(w*.6f,h*(y2+.13f),w*.25f,h*(y2-.14f),-w*.2f,h*y2);path.close();p.setShader(new LinearGradient(0,h*y1,w,h*y2,col1,col2,Shader.TileMode.CLAMP));c.drawPath(path,p);p.setShader(null);}
    }

    private class Orbit extends View{
        Paint p=new Paint(3);
        float rotation=0,downX,downY,lastX;
        boolean dragging=false,moved=false;
        ArrayList<RectF> hit=new ArrayList<>();
        Orbit(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        protected void onDraw(Canvas c){
            float cx=getWidth()/2f,cy=getHeight()/2f,r=Math.min(getWidth(),getHeight())*.37f;
            hit.clear();
            p.setShader(new RadialGradient(cx,cy,r*1.65f,new int[]{0x66ffffff,0x443d7cff,0x003b70ff},null,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,r*1.65f,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
            p.setShader(new LinearGradient(cx-r,cy-r,cx+r,cy+r,BLUE,PURPLE,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,r,p);p.setStrokeWidth(dp(1));c.drawCircle(cx,cy,r*.73f,p);
            p.setShader(null);p.setStyle(Paint.Style.FILL);
            int n=Math.min(12,apps.size());
            for(int i=0;i<n;i++){
                double a=-Math.PI/2+Math.PI*2*i/Math.max(1,n)+rotation;
                float x=cx+(float)Math.cos(a)*r,y=cy+(float)Math.sin(a)*r,sz=dp(26);
                p.setColor(0xfff8faff);p.setShadowLayer(dp(10),dp(1),dp(5),0x88506bc0);
                c.drawCircle(x,y,sz,p);p.clearShadowLayer();
                Drawable d=apps.get(i).loadIcon(getPackageManager());int z=dp(32);
                d.setBounds((int)x-z/2,(int)y-z/2,(int)x+z/2,(int)y+z/2);d.draw(c);
                hit.add(new RectF(x-sz,y-sz,x+sz,y+sz));
            }
            p.setColor(0xfff9fbff);p.setShadowLayer(dp(14),0,dp(5),0x77536bc0);
            c.drawCircle(cx,cy,dp(48),p);p.clearShadowLayer();
            p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setColor(NAVY);p.setTextSize(dp(14));c.drawText("Ntima",cx,cy+dp(1),p);
            p.setTextSize(dp(9));p.setColor(MUTED);c.drawText("FAVORITOS",cx,cy+dp(17),p);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            switch(e.getAction()){
                case MotionEvent.ACTION_DOWN:
                    downX=lastX=e.getX();downY=e.getY();dragging=false;moved=false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx=e.getX()-downX,dy=e.getY()-downY;
                    if(!dragging && Math.abs(dx)>dp(8) && Math.abs(dx)>Math.abs(dy)){
                        dragging=true;moved=true;
                        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    if(dragging){
                        float step=e.getX()-lastX;
                        rotation+=step/(Math.max(dp(75),Math.min(getWidth(),getHeight())*.37f));
                        lastX=e.getX();invalidate();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                    if(dragging || Math.abs(e.getX()-downX)>dp(12)){
                        float total=e.getX()-downX;
                        rotation+=total/(Math.max(dp(75),Math.min(getWidth(),getHeight())*.37f))*.22f;
                        invalidate();return true;
                    }
                    for(int i=0;i<hit.size();i++){
                        if(hit.get(i).contains(e.getX(),e.getY())){openApp(apps.get(i));return true;}
                    }
                    showPage(1);return true;
                case MotionEvent.ACTION_CANCEL:
                    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                    dragging=false;return true;
            }
            return true;
        }
    }
    private class HandlerClock{}
}