package com.ntimaos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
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
    private final int ink = Color.rgb(52, 58, 103);
    private final int muted = Color.rgb(117, 122, 157);
    private final List<ResolveInfo> apps = new ArrayList<>();
    private OrbitView orbit;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(238,240,255));
        getWindow().setNavigationBarColor(Color.rgb(238,240,255));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> result = getPackageManager().queryIntentActivities(query, 0);
        if (result != null) apps.addAll(result);
        showHome();
    }

    private void showHome() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(24));
        page.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(247,248,255), Color.rgb(222,225,255), Color.rgb(241,239,255)}));
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = label("ntimaOS", 19, ink, true);
        top.addView(logo, new LinearLayout.LayoutParams(0, dp(42), 1));
        top.addView(label(new SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(new Date()), 12, muted, false));
        page.addView(top);

        TextView clock = label(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()), 54, ink, true);
        clock.setGravity(Gravity.CENTER);
        page.addView(clock, new LinearLayout.LayoutParams(-1, dp(96)));
        TextView motto = label("Inspira. Organiza. Conecta.", 14, muted, false);
        motto.setGravity(Gravity.CENTER);
        page.addView(motto);

        TextView search = label("⌕     Pesquisar aplicações", 15, muted, false);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(dp(18), 0, dp(18), 0);
        android.graphics.drawable.GradientDrawable searchBg = new android.graphics.drawable.GradientDrawable();
        searchBg.setColor(Color.argb(190,255,255,255));
        searchBg.setCornerRadius(dp(24));
        searchBg.setStroke(dp(1), Color.WHITE);
        search.setBackground(searchBg);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(50));
        sp.topMargin = dp(22);
        page.addView(search, sp);
        search.setOnClickListener(v -> showApps());

        TextView section = label("As tuas aplicações", 17, ink, true);
        LinearLayout.LayoutParams secp = new LinearLayout.LayoutParams(-1, dp(32));
        secp.topMargin = dp(22);
        page.addView(section, secp);

        orbit = new OrbitView();
        page.addView(orbit, new LinearLayout.LayoutParams(-1, dp(300)));
        TextView hint = label("Toca num ícone para abrir", 12, muted, false);
        hint.setGravity(Gravity.CENTER);
        page.addView(hint);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        android.graphics.drawable.GradientDrawable dockBg = new android.graphics.drawable.GradientDrawable();
        dockBg.setColor(Color.argb(180,255,255,255));
        dockBg.setCornerRadius(dp(26));
        dock.setBackground(dockBg);
        String[] names = {"Apps", "Wi-Fi", "Som", "Definições"};
        for (String name : names) {
            TextView item = label(name, 12, ink, true);
            item.setGravity(Gravity.CENTER);
            dock.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> {
                if (name.equals("Apps")) showApps();
                else if (name.equals("Wi-Fi")) startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                else if (name.equals("Som")) startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS));
                else startActivity(new Intent(Settings.ACTION_SETTINGS));
            });
        }
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, dp(64));
        dp.topMargin = dp(20);
        page.addView(dock, dp);
    }

    private void showApps() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(24), dp(20), dp(24));
        list.setBackgroundColor(Color.rgb(239,241,255));
        list.addView(label("Aplicações", 26, ink, true));
        for (ResolveInfo info : apps) {
            TextView row = label("◉   " + info.loadLabel(getPackageManager()), 16, ink, false);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), 0, dp(12), 0);
            list.addView(row, new LinearLayout.LayoutParams(-1, dp(54)));
            row.setOnClickListener(v -> openApp(info));
        }
        scroll.addView(list);
        setContentView(scroll);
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

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class OrbitView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<float[]> points = new ArrayList<>();
        private float cx, cy, radius;
        OrbitView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            cx = getWidth()/2f; cy = getHeight()/2f;
            radius = Math.min(getWidth(), getHeight()) * 0.34f;
            points.clear();
            p.setShader(new RadialGradient(cx, cy, radius*1.5f,
                new int[]{Color.WHITE, Color.rgb(226,228,255), Color.rgb(207,211,250)}, null, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, radius*1.42f, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1)); p.setColor(Color.argb(120,255,255,255));
            c.drawCircle(cx, cy, radius, p); p.setStyle(Paint.Style.FILL);
            int count = Math.min(apps.size(), 12);
            for (int i=0; i<count; i++) {
                double a = -Math.PI/2 + 2*Math.PI*i/Math.max(1,count);
                float x = cx + (float)Math.cos(a)*radius;
                float y = cy + (float)Math.sin(a)*radius;
                points.add(new float[]{x,y});
                p.setColor(Color.argb(225,255,255,255)); c.drawCircle(x,y,dp(25),p);
                Drawable icon = apps.get(i).loadIcon(getPackageManager());
                int s = dp(29); icon.setBounds((int)x-s/2,(int)y-s/2,(int)x+s/2,(int)y+s/2); icon.draw(c);
            }
            p.setColor(Color.WHITE); c.drawCircle(cx,cy,dp(51),p);
            p.setTextAlign(Paint.Align.CENTER); p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            p.setTextSize(dp(14)); p.setColor(ink); c.drawText("Ntima",cx,cy+dp(5),p);
            p.setTextSize(dp(9)); p.setColor(muted); c.drawText("APPS",cx,cy+dp(20),p);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction()==MotionEvent.ACTION_UP) {
                for (int i=0;i<points.size();i++) {
                    float dx=e.getX()-points.get(i)[0], dy=e.getY()-points.get(i)[1];
                    if (dx*dx+dy*dy < dp(34)*dp(34)) { openApp(apps.get(i)); return true; }
                }
                showApps(); return true;
            }
            return true;
        }
    }
}