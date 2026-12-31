package com.apksahl.nisba;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

/** حاسبة النسبة المئوية — APKSahl. خمسة أوضاع: نسبة من عدد، كم في المئة، زيادة، نقصان، ونسبة التغير. */
public class MainActivity extends Activity {
    private Ui u;
    private final int c1 = 0xFF1F5FA8, c2 = 0xFF3F9BE0;
    private int mode = 0;
    private TextView[] chips = new TextView[5];
    private TextView l1, l2, big, sub, hint;
    private EditText e1, e2;
    private LinearLayout out, res;
    private final TextView[] vals = new TextView[3];
    private final String[] names = {"نسبة من عدد", "كم في المئة؟", "زيادة بنسبة", "نقصان بنسبة", "نسبة التغيّر"};
    private final String[] h1 = {"النسبة (%)", "العدد الجزئي", "العدد الأصلي", "العدد الأصلي", "القيمة القديمة"};
    private final String[] h2 = {"العدد الكلي", "العدد الكلي (من)", "نسبة الزيادة (%)", "نسبة النقصان (%)", "القيمة الجديدة"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة النسبة المئوية", "خمس حاسبات في تطبيق واحد: نسبة من عدد، كم في المئة، زيادة، نقصان، ونسبة التغيّر.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("اختر نوع الحساب", 16, u.ink, true));
        // صفان من الأقراص
        for (int rowIx = 0; rowIx < 2; rowIx++) {
            LinearLayout r = u.row();
            r.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
            for (int i = rowIx == 0 ? 0 : 3; i < (rowIx == 0 ? 3 : 5); i++) {
                final int idx = i;
                chips[i] = u.chip(names[i], i == 0, c1);
                chips[i].setTextSize(13);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMarginEnd(i % 3 == 2 ? 0 : u.dp(6));
                r.addView(chips[i], lp);
                chips[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { mode = idx; sync(); } });
            }
            card.addView(r, u.match(10));
        }
        l1 = u.label(h1[0]);
        card.addView(l1, u.match(14));
        e1 = u.input(h1[0], true);
        card.addView(e1, u.match(4));
        l2 = u.label(h2[0]);
        card.addView(l2, u.match(10));
        e2 = u.input(h2[0], true);
        card.addView(e2, u.match(4));
        hint = u.tv("مثال: 15% من 200 = 30", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("احسب", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF0E2238, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("النتيجة", 13, 0xFF9CCBF5, true));
        big = u.tv("", 30, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF6D58E, true);
        out.addView(sub, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("خطوات الحل", 16, u.ink, true));
        res.addView(u.divider());
        for (int i = 0; i < 3; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            vals[i] = u.tv("—", 14, u.ink, false);
            r.addView(vals[i]);
            res.addView(r);
            if (i == 1) res.addView(u.divider());
        }
        res.setVisibility(View.GONE);
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void sync() {
        for (int i = 0; i < 5; i++) {
            boolean on = i == mode;
            chips[i].setTextColor(on ? 0xFFFFFFFF : u.ink);
            chips[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
            chips[i].setBackground(on ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        }
        l1.setText(h1[mode]); e1.setHint(h1[mode]);
        l2.setText(h2[mode]); e2.setHint(h2[mode]);
        hint.setTextColor(u.muted); hint.setText("حوّل الأرقام كما تشاء — التطبيق يقبل ٠١٢٣ والفاصلة أو النقطة.");
        out.setVisibility(View.GONE); res.setVisibility(View.GONE);
    }

    private void calc() {
        double a = Ui.parse(e1.getText().toString()), b = Ui.parse(e2.getText().toString());
        if (Double.isNaN(a) || Double.isNaN(b)) { hint.setText("أدخل الرقمين أولاً."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        hint.setTextColor(u.muted);
        switch (mode) {
            case 0: { // نسبة من عدد
                double r = a / 100 * b;
                big.setText(Ui.num(r, 2));
                sub.setText(Ui.num(a, 2) + "% × " + Ui.num(b, 2) + " = " + Ui.num(r, 2));
                vals[0].setText("النسبة بالنظام العشري: " + a + "% = " + Ui.num(a / 100, 4));
                vals[1].setText("" + Ui.num(a, 2) + " ÷ 100 × " + Ui.num(b, 2));
                vals[2].setText("الباقي بعد أخذ النسبة: " + Ui.num(b - r, 2));
                break; }
            case 1: { // كم في المئة
                if (b == 0) { hint.setText("لا يمكن القسمة على صفر."); hint.setTextColor(u.bad); return; }
                double r = a / b * 100;
                big.setText(Ui.num(r, 2) + "%");
                sub.setText(Ui.num(a, 2) + " يمثّل " + Ui.num(r, 2) + "% من " + Ui.num(b, 2));
                vals[0].setText(Ui.num(a, 2) + " ÷ " + Ui.num(b, 2) + " × 100");
                vals[1].setText("الكسر العشري: " + Ui.num(a / b, 4));
                vals[2].setText("المتبقي حتى 100%: " + Ui.num(100 - r, 2) + "%");
                break; }
            case 2: { // زيادة
                double inc = a * b / 100, r = a + inc;
                big.setText(Ui.num(r, 2));
                sub.setText("مقدار الزيادة: " + Ui.num(inc, 2));
                vals[0].setText(Ui.num(a, 2) + " × (1 + " + Ui.num(b, 2) + " ÷ 100)");
                vals[1].setText("مقدار الزيادة = " + Ui.num(a, 2) + " × " + Ui.num(b, 2) + "% = " + Ui.num(inc, 2));
                vals[2].setText("القيمة بعد الزيادة = " + Ui.num(a, 2) + " + " + Ui.num(inc, 2) + " = " + Ui.num(r, 2));
                break; }
            case 3: { // نقصان
                double dec = a * b / 100, r = a - dec;
                big.setText(Ui.num(r, 2));
                sub.setText("مقدار النقصان: " + Ui.num(dec, 2));
                vals[0].setText(Ui.num(a, 2) + " × (1 − " + Ui.num(b, 2) + " ÷ 100)");
                vals[1].setText("مقدار النقصان = " + Ui.num(a, 2) + " × " + Ui.num(b, 2) + "% = " + Ui.num(dec, 2));
                vals[2].setText("القيمة بعد النقصان = " + Ui.num(a, 2) + " − " + Ui.num(dec, 2) + " = " + Ui.num(r, 2));
                break; }
            default: { // نسبة التغير
                if (a == 0) { hint.setText("القيمة القديمة لا يمكن أن تكون صفراً."); hint.setTextColor(u.bad); return; }
                double diff = b - a, pct = diff / a * 100;
                boolean up = diff >= 0;
                big.setText((up ? "+" : "") + Ui.num(pct, 2) + "%");
                sub.setText(up ? "ارتفاع بمقدار " + Ui.num(Math.abs(diff), 2) : "انخفاض بمقدار " + Ui.num(Math.abs(diff), 2));
                vals[0].setText("الفرق = " + Ui.num(b, 2) + " − " + Ui.num(a, 2) + " = " + Ui.num(diff, 2));
                vals[1].setText("نسبة التغيّر = (" + Ui.num(diff, 2) + " ÷ " + Ui.num(a, 2) + ") × 100");
                vals[2].setText("معامل التغيّر = " + Ui.num(b / a, 4) + " مرة من القيمة القديمة");
                break; }
        }
        out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
    }
}
