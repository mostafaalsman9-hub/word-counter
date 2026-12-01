package com.mano.wordcount;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0C1305"), CARD = Color.parseColor("#1A2509"), ACC = Color.parseColor("#A3E635"),
            TXT = Color.parseColor("#F4FFE0"), SUB = Color.parseColor("#9DB27A"), BAR = Color.parseColor("#2C3C12"), GRN = Color.parseColor("#4ADE80");
    SharedPreferences sp; EditText in, goal; TextView[] vals = new TextView[6]; TextView gl; LinearLayout barBox; View fill, rest;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🔤 عداد الكلمات", 28, ACC, true));
        c.addView(tv("اكتب أو الصق مقالك أو تقريرك وشوف الأرقام فوراً", 14, SUB, false));
        in = new EditText(this); in.setHint("اكتب أو الصق النص هنا"); in.setHintTextColor(SUB); in.setTextColor(TXT); in.setTextSize(16); in.setMinLines(7); in.setGravity(Gravity.TOP | Gravity.START); in.setPadding(dp(12), dp(12), dp(12), dp(12)); in.setBackground(bg(CARD, 14));
        in.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE); in.setText(sp.getString("t", "")); c.addView(in, lp(14));
        TextView clr = tv("مسح النص", 13, ACC, true); clr.setPadding(0, dp(8), 0, dp(4)); clr.setOnClickListener(v -> in.setText("")); c.addView(clr);
        String[] lb = {"كلمات", "حروف (بمسافات)", "حروف (بدون مسافات)", "جمل", "فقرات", "وقت القراءة"};
        LinearLayout row = null;
        for (int i = 0; i < 6; i++) {
            if (i % 2 == 0) { row = new LinearLayout(this); c.addView(row, lp(8)); }
            LinearLayout k = new LinearLayout(this); k.setOrientation(LinearLayout.VERTICAL); k.setPadding(dp(12), dp(10), dp(12), dp(10)); k.setBackground(bg(CARD, 12));
            k.addView(tv(lb[i], 12, SUB, false)); vals[i] = tv("0", 22, TXT, true); k.addView(vals[i]);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); row.addView(k, p);
        }
        LinearLayout g = new LinearLayout(this); g.setGravity(Gravity.CENTER_VERTICAL); g.setPadding(dp(12), dp(8), dp(12), dp(8)); g.setBackground(bg(CARD, 12));
        g.addView(tv("هدف عدد الكلمات:", 14, TXT, true));
        goal = new EditText(this); goal.setInputType(InputType.TYPE_CLASS_NUMBER); goal.setHint("مثلاً 500"); goal.setHintTextColor(SUB); goal.setTextColor(TXT); goal.setText(sp.getString("g", "")); goal.setGravity(Gravity.CENTER);
        g.addView(goal, new LinearLayout.LayoutParams(dp(110), -2)); c.addView(g, lp(12));
        barBox = new LinearLayout(this); barBox.setBackground(bg(BAR, 6)); fill = new View(this); fill.setBackground(bg(ACC, 6)); rest = new View(this);
        barBox.addView(fill, new LinearLayout.LayoutParams(0, dp(10), 0)); barBox.addView(rest, new LinearLayout.LayoutParams(0, dp(10), 100)); c.addView(barBox, lp(10));
        gl = tv("", 14, TXT, true); c.addView(gl, lp(6));
        c.addView(tv("العد بيقسم الكلمات بالمسافات والأسطر. وقت القراءة تقدير على سرعة 200 كلمة في الدقيقة.", 11, SUB, false), lp(14));
        TextWatcher w = new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b2, int c2) {} public void onTextChanged(CharSequence s, int a, int b2, int c2) {} public void afterTextChanged(Editable e) { upd(); } };
        in.addTextChangedListener(w); goal.addTextChangedListener(w);
        setContentView(sv); upd();
    }

    @Override protected void onPause() { super.onPause(); sp.edit().putString("t", in.getText().toString()).putString("g", goal.getText().toString()).apply(); }

    void upd() {
        String s = in.getText().toString(); String t = s.trim();
        int words = t.isEmpty() ? 0 : t.split("\\s+").length;
        int chars = s.length(), nos = s.replaceAll("\\s", "").length();
        int sent = t.isEmpty() ? 0 : t.split("[.!?؟…]+\\s*").length; if (!t.isEmpty() && sent == 0) sent = 1;
        int paras = t.isEmpty() ? 0 : t.split("\\n\\s*\\n|\\n").length;
        int mins = words == 0 ? 0 : Math.max(1, (int) Math.ceil(words / 200.0));
        vals[0].setText(String.valueOf(words)); vals[1].setText(String.valueOf(chars)); vals[2].setText(String.valueOf(nos)); vals[3].setText(String.valueOf(sent)); vals[4].setText(String.valueOf(paras)); vals[5].setText(words == 0 ? "-" : mins + " د");
        int gv = 0; try { gv = Integer.parseInt(goal.getText().toString().trim()); } catch (Exception e) {}
        if (gv <= 0) { barBox.setVisibility(View.GONE); gl.setText(""); return; }
        barBox.setVisibility(View.VISIBLE); int pct = Math.min(100, words * 100 / gv);
        ((LinearLayout.LayoutParams) fill.getLayoutParams()).weight = pct; ((LinearLayout.LayoutParams) rest.getLayoutParams()).weight = 100 - pct; barBox.requestLayout();
        gl.setText(words >= gv ? "وصلت للهدف 🎉 (" + words + " من " + gv + ")" : "فاضل " + (gv - words) + " كلمة (" + pct + "%)"); gl.setTextColor(words >= gv ? GRN : TXT);
    }
}
