package com.ntimaos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(42, 48, 91);
    private final int muted = Color.rgb(111, 119, 158);
    private final List<ResolveInfo> apps = new ArrayList<>();
    private LinearLayout page;
    private OrbitView orbit;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(239, 240, 255));
        getWindow().setNavigationBarColor(Color.rgb(239, 240, 255));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> result = getPackageManager().queryIntentActivities(query, 0);
        if (result != null) apps.addAll(result);
        showHome();
    }

    private void showHome() {
        FrameLayout frame = new FrameLayout(this);
        frame.addView(new WallpaperView());
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.HORIZONTAL);
        frame.addView(shell);
        setContentView(frame);

        shell.addView(makeRail(), new LinearLayout.LayoutParams(dp(54), -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(13), dp(18), dp(15), dp(22));
        scroll.addView(page);
        shell.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = label("ntimaOS", 20, ink, true);
        top.addView(logo, new LinearLayout.LayoutParams(0, dp(38), 1));
        top.addView(label(new SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(new Date()), 11, muted, false));
        page.addView(top);

        TextView time = label(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()), 48, ink, true);
        time.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(82));
        tp.topMargin = dp(10);
        page.addView(time, tp);
        TextView motto = label("Inspira. Organiza. Conecta.", 12, muted, false);
        motto.setGravity(Gravity.CENTER);
        page.addView(motto);

        TextView search = label("⌕   Pesquisar aplicações", 13, muted, false);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(dp(16), 0, dp(12), 0);
        search.setBackground(neumorph(Color.rgb(248,249,255), dp(22), false));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(46));
        sp.topMargin = dp(17);
        page.addView(search, sp);
        search.setOnClickListener(v -> showApps());

        LinearLayout project = new LinearLayout(this);
        project.setOrientation(LinearLayout.VERTICAL);
        project.setPadding(dp(15), dp(11), dp(12), dp(11));
        project.setBackground(neumorph(Color.argb(210, 248,249,255), dp(17), true));
        TextView tag = label("PROJECTO EM DESTAQUE", 9, muted, true);
        project.addView(tag);
        TextView projectName = label("TUNGAMOYO", 16, ink, true);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, dp(25));
        np.topMargin = dp(3);
        project.addView(projectName, np);
        project.addView(label("Reconstruindo a alma da história", 10, muted, false));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(83));
        pp.topMargin = dp(14);
        page.addView(project, pp);

        TextView section = label("Acesso rápido", 15, ink, true);
        LinearLayout.LayoutParams secp = new LinearLayout.LayoutParams(-1, dp(27));
        secp.topMargin = dp(15);
        page.addView(section, secp);

        orbit = new OrbitView();
        page.addView(orbit, new LinearLayout.LayoutParams(-1, dp(226)));
        TextView hint = label("Desliza ou toca para explorar", 10, muted, false);
        hint.setGravity(Gravity.CENTER);
        page.addView(hint);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(5), dp(5), dp(5), dp(5));
        dock.setBackground(neumorph(Color.argb(220,248,249,255), dp(19), true));
        String[] names = {"Telefone", "Mensagens", "Câmara", "Apps"};
        String[] symbols = {"☎", "✉", "◎", "◉"};
        for (int i=0; i<names.length; i++) {
            final int index = i;
            LinearLayout cell = new LinearLayout(this);
            cell.setGravity(Gravity.CENTER);
            cell.setOrientation(LinearLayout.VERTICAL);
            TextView glyph = label(symbols[i], 17, ink, true);
            glyph.setGravity(Gravity.CENTER);
            cell.addView(glyph);
            TextView caption = label(names[i], 9, muted, true);
            caption.setGravity(Gravity.CENTER);
            cell.addView(caption);
            dock.addView(cell, new LinearLayout.LayoutParams(0, dp(48), 1));
            cell.setOnClickListener(v -> { if (index == 3) showApps(); else launchByName(names[index]); });
        }
        LinearLayout.LayoutParams dpDock = new LinearLayout.LayoutParams(-1, dp(58));
        dpDock.topMargin = dp(13);
        page.addView(dock, dpDock);
    }

    private View makeRail() {
        LinearLayout rail = new LinearLayout(this);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.setPadding(0, dp(15), 0, dp(12));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(Color.argb(105,255,255,255));
        bg.setCornerRadius(dp(25));
        bg.setStroke(dp(1), Color.argb(95,255,255,255));
        rail.setBackground(bg);
        String[] glyphs = {"◉", "⌁", "ᛒ", "◌", "♢"};
        String[] names = {"Rede móvel", "Wi-Fi", "Bluetooth", "Notificações", "Segurança"};
        for (int i=0; i<glyphs.length; i++) {
            final int index = i;
            TextView item = label(glyphs[i], 19, ink, true);
            item.setGravity(Gravity.CENTER);
            rail.addView(item, new LinearLayout.LayoutParams(dp(44), dp(46)));
            item.setOnClickListener(v -> {
                if (index == 0) startActivity(new Intent(Settings.ACTION_DATA_ROAMING_SETTINGS));
                else if (index == 1) startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                else if (index == 2) startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                else if (index == 3) startActivity(new Intent("android.settings.NOTIFICATION_SETTINGS"));
                else startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
            });
        }
        View spacer = new View(this);
        rail.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1));
        TextView battery = label("ϟ", 21, ink, true);
        battery.setGravity(Gravity.CENTER);
        rail.addView(battery, new LinearLayout.LayoutParams(dp(44), dp(42)));
        TextView percent = label("49%", 9, muted, true);
        percent.setGravity(Gravity.CENTER);
        rail.addView(percent);
        return rail;
    }

    private void showApps() {
        FrameLayout frame = new FrameLayout(this);
        frame.addView(new WallpaperView());
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(22), dp(25), dp(22), dp(25));
        scroll.addView(list);
        frame.addView(scroll);
        TextView title = label("Aplicações", 27, ink, true);
        list.addView(title);
        TextView sub = label("Todas as tuas ferramentas num só lugar", 12, muted, false);
        LinearLayout.LayoutParams subp = new LinearLayout.LayoutParams(-1, dp(35));
        list.addView(sub, subp);
        for (ResolveInfo info : apps) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(5), dp(12), dp(5));
            row.setBackground(neumorph(Color.argb(210,250,250,255), dp(15), true));
            Drawable icon = info.loadIcon(getPackageManager());
            TextView name = label(info.loadLabel(getPackageManager()).toString(), 14, ink, false);
            TextView iconText = label("●", 20, muted, true);
            row.addView(iconText, new LinearLayout.LayoutParams(dp(38), dp(42)));
            row.addView(name);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(52));
            rp.bottomMargin = dp(8);
            list.addView(row, rp);
            row.setOnClickListener(v -> openApp(info));
        }
        setContentView(frame);
    }

    private void launchByName(String name) {
        for (ResolveInfo info : apps) {
            String label = info.loadLabel(getPackageManager()).toString().toLowerCase(Locale.ROOT);
            if (label.contains(name.toLowerCase(Locale.ROOT))) { openApp(info); return; }
        }
        showApps();
    }

    private void openApp(ResolveInfo info) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(info.activityInfo.packageName);
        if (launch != null) startActivity(launch);
        else Toast.makeText(this, "Não foi possível abrir esta aplicação.", Toast.LENGTH_SHORT).show();
    }

    private TextView label(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    private android.graphics.drawable.GradientDrawable neumorph(int color, int radius, boolean raised) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(dp(1), Color.argb(115,255,255,255));
        return d;
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private class WallpaperView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        WallpaperView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,
                new int[]{Color.rgb(247,248,255),Color.rgb(224,226,255),Color.rgb(244,239,255)},
                null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            Path a=new Path(); a.moveTo(-w*.2f,h*.28f); a.cubicTo(w*.25f,h*.12f,w*.52f,h*.42f,w*1.2f,h*.18f);
            a.lineTo(w*1.2f,h*.42f); a.cubicTo(w*.55f,h*.64f,w*.25f,h*.34f,-w*.2f,h*.52f); a.close();
            p.setShader(new android.graphics.LinearGradient(0,h*.15f,w,h*.55f,
                new int[]{Color.argb(32,135,145,235),Color.argb(85,177,180,250),Color.argb(20,255,255,255)},
                null,Shader.TileMode.CLAMP));
            c.drawPath(a,p); p.setShader(null);
            Path b=new Path(); b.moveTo(-w*.2f,h*.72f); b.cubicTo(w*.28f,h*.55f,w*.62f,h*.88f,w*1.2f,h*.62f);
            b.lineTo(w*1.2f,h*.9f); b.cubicTo(w*.6f,h*1.08f,w*.25f,h*.75f,-w*.2f,h*.98f); b.close();
            p.setShader(new android.graphics.LinearGradient(0,h*.62f,w,h*.95f,
                new int[]{Color.argb(35,166,174,245),Color.argb(65,190,180,250),Color.argb(18,255,255,255)},
                null,Shader.TileMode.CLAMP));
            c.drawPath(b,p); p.setShader(null);
        }
    }

    private class OrbitView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<float[]> points = new ArrayList<>();
        private float cx,cy,radius,rotation;
        private float downX,downY;
        OrbitView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); cx=getWidth()/2f; cy=getHeight()/2f; radius=Math.min(getWidth(),getHeight())*.37f;
            points.clear();
            p.setShader(new RadialGradient(cx,cy,radius*1.55f,new int[]{Color.argb(170,255,255,255),Color.argb(70,186,190,250),Color.argb(8,255,255,255)},null,Shader.TileMode.CLAMP));
            c.drawCircle(cx,cy,radius*1.5f,p); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1)); p.setColor(Color.argb(105,255,255,255)); c.drawCircle(cx,cy,radius,p); p.setStyle(Paint.Style.FILL);
            int count=Math.min(apps.size(),10);
            for(int i=0;i<count;i++){
                double a=-Math.PI/2+2*Math.PI*i/Math.max(1,count)+rotation;
                float x=cx+(float)Math.cos(a)*radius, y=cy+(float)Math.sin(a)*radius; points.add(new float[]{x,y});
                p.setShadowLayer(dp(5),dp(2),dp(3),Color.argb(35,65,68,130)); p.setColor(Color.argb(235,250,251,255)); c.drawCircle(x,y,dp(21),p); p.clearShadowLayer();
                Drawable d=apps.get(i).loadIcon(getPackageManager()); int s=dp(25); d.setBounds((int)x-s/2,(int)y-s/2,(int)x+s/2,(int)y+s/2); d.draw(c);
            }
            p.setColor(Color.argb(240,250,251,255)); c.drawCircle(cx,cy,dp(43),p);
            p.setTextAlign(Paint.Align.CENTER); p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); p.setTextSize(dp(13)); p.setColor(ink); c.drawText("Ntima",cx,cy+dp(4),p);
            p.setTextSize(dp(8)); p.setColor(muted); c.drawText("FAVORITOS",cx,cy+dp(17),p);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                float dx=e.getX()-downX,dy=e.getY()-downY;
                if(Math.abs(dx)+Math.abs(dy)>dp(18)){rotation+=(dx>0?-.55f:.55f);invalidate();return true;}
                for(int i=0;i<points.size();i++){float x=e.getX()-points.get(i)[0],y=e.getY()-points.get(i)[1];if(x*x+y*y<dp(29)*dp(29)){openApp(apps.get(i));return true;}}
                showApps();return true;
            } return true;
        }
    }
}