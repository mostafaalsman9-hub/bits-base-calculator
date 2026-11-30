package com.mano.bits;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#08120A"), CARD = Color.parseColor("#12261A"), LIME = Color.parseColor("#A3E635"), TXT = Color.parseColor("#F0FDF4"), SUB = Color.parseColor("#86A98F"), ON = Color.parseColor("#4D7C0F");
    long val = 0; int base = 10; boolean busy; EditText in, op2, txtIn; TextView outBin, outOct, outDec, outHex, res, bytes; TextView[] cells = new TextView[32]; LinearLayout baseRow;
    static final int[] BASES = {2, 8, 10, 16}; static final String[] BN = {"BIN", "OCT", "DEC", "HEX"};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    EditText input(String hint) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(SUB); e.setTextSize(16); e.setTypeface(Typeface.MONOSPACE); e.setSingleLine(true);
        e.setBackground(bg(Color.parseColor("#0C1A10"), 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); e.setGravity(Gravity.START); return e;
    }
    TextView out(String label) { TextView t = tv("", 15, TXT, false); t.setTypeface(Typeface.MONOSPACE); t.setTextIsSelectable(true); t.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); t.setPadding(dp(12), dp(8), dp(12), dp(8)); t.setBackground(bg(CARD, 10)); return t; }
    void copy(String s) { ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("v", s)); Toast.makeText(this, "تم النسخ", Toast.LENGTH_SHORT).show(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🔢 بايت", 30, LIME, true)); c.addView(tv("حوّل الأنظمة العددية وتحكم في البتات بإيدك", 14, SUB, false));
        baseRow = new LinearLayout(this); c.addView(baseRow, lp(14)); drawBase();
        in = input("0"); c.addView(in, lp(8));
        in.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {}
            public void afterTextChanged(Editable e) { if (busy) return; String s = e.toString().trim().replace("0x", "").replace("0b", "").replace("_", "").replace(" ", ""); try { val = s.isEmpty() ? 0 : Long.parseLong(s, base) & 0xFFFFFFFFL; if (!s.isEmpty() && Long.parseLong(s, base) > 0xFFFFFFFFL) throw new Exception(); in.setTextColor(TXT); show(false); } catch (Exception x) { in.setTextColor(Color.parseColor("#F87171")); } } });
        outBin = out("bin"); outOct = out("oct"); outDec = out("dec"); outHex = out("hex");
        TextView[] os = {outBin, outOct, outDec, outHex}; String[] on = {"BIN", "OCT", "DEC", "HEX"};
        for (int i = 0; i < 4; i++) { final TextView o = os[i]; o.setOnLongClickListener(v -> { String s = o.getText().toString(); copy(s.substring(s.indexOf(' ') + 1).replace(" ", "")); return true; }); c.addView(o, lp(6)); }
        c.addView(tv("اضغط أي بت لتبديله (٣٢ بت). ضغطة طويلة على النتائج للنسخ.", 12, SUB, false), lp(8));
        LinearLayout grid = new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL); grid.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        for (int r = 0; r < 4; r++) { LinearLayout row = new LinearLayout(this); row.setWeightSum(8);
            for (int k = 0; k < 8; k++) { final int bit = 31 - (r * 8 + k); TextView t = tv("0", 16, TXT, true); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(10), 0, dp(10)); cells[bit] = t;
                t.setOnClickListener(v -> { val ^= (1L << bit); show(true); }); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(2), dp(2), dp(2), dp(2)); row.addView(t, p); }
            grid.addView(row); }
        c.addView(grid, lp(6));
        c.addView(tv("العمليات", 16, LIME, true), lp(18)); op2 = input("القيمة الثانية (عشري أو 0xFF)"); c.addView(op2, lp(6));
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false); LinearLayout ops = new LinearLayout(this); hs.addView(ops);
        String[] on2 = {"AND", "OR", "XOR", "NOT", "<<", ">>"};
        for (String o : on2) { TextView t = tv(o, 14, Color.BLACK, true); t.setSingleLine(true); t.setPadding(dp(16), dp(9), dp(16), dp(9)); t.setBackground(bg(LIME, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8)); t.setOnClickListener(v -> apply(o)); ops.addView(t, p); }
        c.addView(hs, lp(8)); res = tv("", 15, TXT, false); res.setTypeface(Typeface.MONOSPACE); res.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); res.setTextIsSelectable(true); c.addView(res, lp(8));
        c.addView(tv("نص ← بايتات UTF-8", 16, LIME, true), lp(20)); txtIn = input("اكتب نصاً (عربي أو إنجليزي)"); c.addView(txtIn, lp(6));
        bytes = tv("", 14, TXT, false); bytes.setTypeface(Typeface.MONOSPACE); bytes.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); bytes.setTextIsSelectable(true); c.addView(bytes, lp(8));
        txtIn.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {}
            public void afterTextChanged(Editable e) { byte[] bs = e.toString().getBytes(StandardCharsets.UTF_8); StringBuilder h = new StringBuilder(), bi = new StringBuilder(); for (byte x : bs) { h.append(String.format("%02X ", x & 0xFF)); bi.append(String.format("%8s", Integer.toBinaryString(x & 0xFF)).replace(' ', '0')).append(' '); }
                bytes.setText(bs.length == 0 ? "" : bs.length + " بايت\nHEX: " + h + "\nBIN: " + bi); } });
        setContentView(sv); show(true);
    }

    void drawBase() { baseRow.removeAllViews(); for (int i = 0; i < 4; i++) { final int k = i; boolean on = base == BASES[i]; TextView t = tv(BN[i], 14, on ? Color.BLACK : TXT, true); t.setPadding(dp(16), dp(8), dp(16), dp(8)); t.setBackground(bg(on ? LIME : CARD, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8)); t.setOnClickListener(v -> { base = BASES[k]; drawBase(); show(true); }); baseRow.addView(t, p); } }

    void show(boolean setInput) {
        if (setInput) { busy = true; in.setText(Long.toString(val, base).toUpperCase(Locale.US)); in.setTextColor(TXT); busy = false; }
        String b = String.format("%32s", Long.toBinaryString(val)).replace(' ', '0'); StringBuilder g = new StringBuilder(); for (int i = 0; i < 32; i += 4) g.append(b, i, i + 4).append(i < 28 ? " " : "");
        outBin.setText("BIN " + g); outOct.setText("OCT " + Long.toOctalString(val)); outDec.setText("DEC " + val + "   (signed " + (int) val + ")"); outHex.setText("HEX " + Long.toHexString(val).toUpperCase(Locale.US));
        for (int i = 0; i < 32; i++) { boolean on = ((val >> i) & 1) == 1; cells[i].setText(on ? "1" : "0"); cells[i].setTextColor(on ? Color.WHITE : SUB); cells[i].setBackground(bg(on ? ON : CARD, 8)); }
    }

    void apply(String o) {
        long y = 0; String s = op2.getText().toString().trim();
        try { if (!s.isEmpty()) y = s.startsWith("0x") || s.startsWith("0X") ? Long.parseLong(s.substring(2), 16) : s.startsWith("0b") ? Long.parseLong(s.substring(2), 2) : Long.parseLong(s); } catch (Exception e) { res.setText("⚠️ القيمة الثانية غير صحيحة"); return; }
        y &= 0xFFFFFFFFL; long r;
        switch (o) { case "AND": r = val & y; break; case "OR": r = val | y; break; case "XOR": r = val ^ y; break; case "NOT": r = ~val; break; case "<<": r = val << (y & 31); break; default: r = val >>> (y & 31); }
        r &= 0xFFFFFFFFL; res.setText(o + " → DEC " + r + " | HEX " + Long.toHexString(r).toUpperCase(Locale.US) + "\n(اضغط لإدراجه كقيمة أساسية)"); final long rr = r; res.setOnClickListener(v -> { val = rr; show(true); });
    }
}
