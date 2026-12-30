package com.cemil.sanalbot;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    static final int BG = 0xFF090D14;
    static final int SURFACE = 0xFF111923;
    static final int SURFACE_2 = 0xFF172230;
    static final int TXT = 0xFFF2F6FA;
    static final int DIM = 0xFF93A4B8;
    static final int UP = 0xFF32D296;
    static final int DOWN = 0xFFFF6874;
    static final int ACCENT = 0xFFF4C86A;
    static final int BLUE = 0xFF76A7FF;

    static final String[] TABS = {"Piyasa", "Portfoy", "Performans"};

    Bot bot;
    DemoEngine demo;
    Map<String, Double> marks;
    Map<String, Bot.Row> rows;
    int tab;
    boolean onlySignals;
    String marketFilter = "Tümü";

    LinearLayout body;
    LinearLayout bottomNav;
    TextView balanceText;
    TextView statusText;
    TextView openPnlText;
    TextView trialText;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bot = Bot.of(this);
        demo = bot.demo;
        marks = bot.marks;
        rows = bot.rows;

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = column();
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setFitsSystemWindows(true);
        root.setPadding(dp(16), dp(10), dp(16), 0);

        root.addView(buildHeader());

        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalScrollBarEnabled(false);
        body = column();
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setGravity(Gravity.CENTER_VERTICAL);
        bottomNav.setBackground(shape(SURFACE, 18));
        bottomNav.setPadding(dp(5), dp(5), dp(5), dp(5));
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(-1, dp(66));
        navParams.topMargin = dp(8);
        navParams.bottomMargin = dp(8);
        root.addView(bottomNav, navParams);

        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    private View buildHeader() {
        LinearLayout header = column();
        header.setPadding(0, dp(4), 0, dp(12));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout brand = column();
        brand.addView(label("ÇINAR", 11, ACCENT, true));
        brand.addView(label("Piyasa Terminali", 20, TXT, true));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        statusText = label("", 11, DIM, true);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(dp(10), dp(7), dp(10), dp(7));
        statusText.setBackground(shape(SURFACE_2, 18));
        top.addView(statusText);
        header.addView(top);

        LinearLayout hero = column();
        hero.setBackground(gradient(0xFF1A2A3F, 0xFF13202D, 22));
        hero.setPadding(dp(16), dp(15), dp(16), dp(14));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.topMargin = dp(14);

        TextView heroLabel = label("TOPLAM PORTFÖY DEĞERİ", 10, 0xFFAFC0D4, true);
        hero.addView(heroLabel);

        balanceText = label("", 32, TXT, true);
        balanceText.setPadding(0, dp(5), 0, dp(2));
        hero.addView(balanceText);
        openPnlText = label("", 12, DIM, true);
        hero.addView(openPnlText);

        trialText = label("", 11, ACCENT, true);
        trialText.setPadding(0, dp(10), 0, 0);
        hero.addView(trialText);

        header.addView(hero, heroParams);
        return header;
    }

    @Override
    protected void onStart() {
        super.onStart();
        bot.listener = this::render;
        if (bot.prefs().getBoolean("run", false) && !bot.running) {
            BotService.start(this);
        }
        render();
    }

    @Override
    protected void onStop() {
        bot.listener = null;
        super.onStop();
    }

    int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density + 0.5f);
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(t.getTypeface(), bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        t.setIncludeFontPadding(false);
        return t;
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    GradientDrawable gradient(int start, int end, int radius) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{start, end});
        d.setCornerRadius(dp(radius));
        return d;
    }

    Button button(String s, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(TXT);
        b.setTextSize(12);
        b.setTypeface(b.getTypeface(), android.graphics.Typeface.BOLD);
        b.setBackground(shape(SURFACE_2, 12));
        b.setPadding(dp(10), dp(9), dp(10), dp(9));
        b.setMinHeight(dp(42));
        b.setOnClickListener(listener);
        return b;
    }

    void card(String title, String detail, int accent, View.OnClickListener listener) {
        LinearLayout c = column();
        c.setBackground(shape(SURFACE, 16));
        c.setPadding(dp(15), dp(13), dp(15), dp(13));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(this);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(7), dp(7));
        dotParams.rightMargin = dp(9);
        dot.setLayoutParams(dotParams);
        dot.setBackground(shape(accent, 4));
        row.addView(dot);
        row.addView(label(title, 15, TXT, true));
        c.addView(row);

        if (detail != null && !detail.isEmpty()) {
            TextView d = label(detail, 12, DIM, false);
            d.setPadding(0, dp(7), 0, 0);
            d.setLineSpacing(dp(2), 1);
            c.addView(d);
        }
        c.setOnClickListener(listener);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        body.addView(c, p);
    }

    static String num(double n) {
        return String.format(Locale.US, Math.abs(n) >= 100 ? "%,.2f" : Math.abs(n) >= 1 ? "%.4f" : "%.8f", n);
    }

    static String money(double n) {
        return String.format(Locale.US, "%s%,.2f USDT", n >= 0 ? "+" : "", n);
    }

    static String two(double n) {
        return Double.isNaN(n) ? "—" : String.format(Locale.US, "%.2f", n);
    }

    static String percent(double n) {
        return String.format(Locale.US, "%+.2f%%", n);
    }

    static int tone(String s) {
        return "LONG".equals(s) ? UP : "SHORT".equals(s) ? DOWN : DIM;
    }

    void render() {
        double open = 0;
        double margin = 0;
        for (DemoEngine.Position p : demo.positions()) {
            Double m = marks.get(p.symbol);
            if (m != null) open += demo.unrealizedNet(p, m);
            margin += p.margin;
        }

        double usedMargin = margin;
        balanceText.setText(String.format(Locale.US, "%,.2f USDT", demo.balance() + usedMargin + open));
        openPnlText.setText("Açık pozisyon  " + money(open) + "   •   Teminat  " + two(margin) + " USDT");
        long daysLeft = Math.max(0, (Bot.TRIAL_MS - System.currentTimeMillis() + bot.trialStart) / 86400000L);
        trialText.setText(daysLeft + " gün kaldı   •   " +
                (demo.trades() == 0 ? "Henüz işlem yok" : "Başarı %" + two(demo.stats()[0])));

        statusText.setText(bot.running ? "●  CANLI" : "○  BEKLEME");
        statusText.setTextColor(bot.running ? UP : DIM);

        bottomNav.removeAllViews();
        for (int i = 0; i < TABS.length; i++) {
            final int n = i;
            Button b = button(TABS[i], v -> {
                tab = n;
                render();
            });
            b.setTextColor(i == tab ? BG : DIM);
            b.setBackground(shape(i == tab ? ACCENT : SURFACE_2, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(54), 1);
            p.leftMargin = i == 0 ? 0 : dp(3);
            p.rightMargin = i == TABS.length - 1 ? 0 : dp(3);
            bottomNav.addView(b, p);
        }

        body.removeAllViews();
        if (tab == 0) market();
        else if (tab == 1) positions();
        else performance();
    }

    void market() {
        addSectionTitle("Piyasa akışı", bot.running ? "Sinyaller canlı taranıyor" : "Taramayı başlatın");

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        for (String filter : new String[]{"Tümü", "LONG", "SHORT", "BEKLE"}) {
            final String f = filter;
            Button b = button(filter, v -> {
                marketFilter = f;
                render();
            });
            b.setBackground(shape(filter.equals(marketFilter) ? BLUE : SURFACE_2, 18));
            b.setTextColor(filter.equals(marketFilter) ? TXT : DIM);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.rightMargin = dp(6);
            filters.addView(b, p);
        }
        body.addView(filters);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.addView(button(onlySignals ? "Sinyaller" : "Tüm veriler", v -> {
            onlySignals = !onlySignals;
            render();
        }), new LinearLayout.LayoutParams(0, -2, 1));
        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(dp(7), 1));
        tools.addView(gap);
        tools.addView(button("Sinyal ayarları", v -> signalSettings()), new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams toolParams = new LinearLayout.LayoutParams(-1, -2);
        toolParams.topMargin = dp(8);
        body.addView(tools, toolParams);

        Button action = button(bot.running ? "Taramayı duraklat" : "Taramayı başlat", v -> {
            if (bot.running) BotService.stop(this, "Taramayı duraklatıldı.");
            else if (bot.expired()) {
                bot.note = "30 günlük deneme süresi doldu.";
                render();
            } else BotService.start(this);
        });
        action.setBackground(shape(bot.running ? 0xFF6D2E38 : 0xFF1E6B57, 14));
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, dp(48));
        actionParams.topMargin = dp(10);
        body.addView(action, actionParams);

        card("Günün en iyi 5 aday",
                bot.topFiveUpdatedAt == 0
                        ? "İlk tam piyasa taraması bekleniyor"
                        : String.format(Locale.US, "Son güncelleme %1$td.%1$tm %1$tR", bot.topFiveUpdatedAt),
                ACCENT, null);

        for (int i = 0; i < bot.topFive.size(); i++) {
            Bot.Row r = bot.topFive.get(i);
            card((i + 1) + ".  " + r.sym + "  ·  " + r.signal,
                    num(r.price) + "  •  RSI " + two(r.rsi) + "  •  ATR %" + two(r.atr) +
                            "  •  " + r.score() + "/6 teyit",
                    tone(r.signal), v -> detail(r));
        }

        List<Bot.Row> list = new ArrayList<>(rows.values());
        Collections.sort(list, (a, b) -> {
            int rank = Integer.compare(b.score(), a.score());
            if (rank != 0) return rank;
            rank = Double.compare(b.vol, a.vol);
            if (rank != 0) return rank;
            return a.sym.compareTo(b.sym);
        });

        addSectionTitle("İşlem evreni", list.size() + " aktif sembol");
        for (Bot.Row r : list) {
            if (onlySignals && "BEKLE".equals(r.signal)) continue;
            if (!"Tümü".equals(marketFilter) && !r.signal.equals(marketFilter)) continue;
            if (r.score() < bot.minScore || r.vol < bot.minVolume) continue;
            card(r.sym + "  ·  " + r.signal,
                    num(r.price) + "  •  RSI " + two(r.rsi) + "  •  Hacim " + two(r.vol) +
                            "x  •  " + r.score() + "/6",
                    tone(r.signal), v -> detail(r));
        }
        if (list.isEmpty()) card("Piyasa verisi bekleniyor", "Taramayı başlatınca semboller burada görünecek.", DIM, null);
    }

    void addSectionTitle(String title, String subtitle) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(0, dp(15), 0, dp(7));
        l.addView(label(title, 13, TXT, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(label(subtitle, 11, DIM, false));
        body.addView(l);
    }

    void detail(Bot.Row r) {
        new AlertDialog.Builder(this)
                .setTitle(r.sym + "  ·  " + r.signal)
                .setMessage("Fiyat: " + num(r.price) +
                        "\nEMA " + bot.fastEma + " / " + bot.slowEma + ": " + num(r.e9) + " / " + num(r.e21) +
                        "\nEMA 50 / 200: " + num(r.e50) + " / " + num(r.e200) +
                        "\nRSI 14: " + two(r.rsi) +
                        "\nMACD histogram: " + num(r.macd) +
                        "\nATR 14: %" + two(r.atr) +
                        "\nHacim / 20 mum ort.: " + two(r.vol) + "x" +
                        "\n\nTeyit puanı: " + r.score() + "/6\nYalnızca kapanmış mumlar analiz edilir." +
                        "\n\nYatırım tavsiyesi değildir.")
                .setPositiveButton("Kapat", null)
                .show();
    }

    void positions() {
        addSectionTitle("Açık işlemler", demo.openCount() + " / 5 pozisyon");
        if (demo.openCount() == 0) {
            card("Aktif pozisyon yok", "Sinyal koşulları oluştuğunda sanal işlem açılır.", DIM, null);
            return;
        }
        for (DemoEngine.Position p : demo.positions()) {
            Double m = marks.get(p.symbol);
            double pl = m == null ? 0 : demo.unrealizedNet(p, m);
            double pnlPct = m == null ? 0 : (m - p.entry) / p.entry * (p.side.equals("LONG") ? 1 : -1) * 100;
            double d = p.side.equals("LONG") ? 1 : -1;

            LinearLayout c = column();
            c.setBackground(shape(SURFACE, 18));
            c.setPadding(dp(15), dp(14), dp(15), dp(14));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            TextView symbol = label(p.symbol, 17, TXT, true);
            top.addView(symbol, new LinearLayout.LayoutParams(0, -2, 1));

            TextView sideBadge = label(p.side + "  15x", 10, p.side.equals("LONG") ? UP : DOWN, true);
            sideBadge.setBackground(shape(p.side.equals("LONG") ? 0xFF17382E : 0xFF3A2027, 18));
            sideBadge.setPadding(dp(9), dp(5), dp(9), dp(5));
            top.addView(sideBadge);
            c.addView(top);

            LinearLayout pnlRow = new LinearLayout(this);
            pnlRow.setOrientation(LinearLayout.HORIZONTAL);
            pnlRow.setGravity(Gravity.CENTER_VERTICAL);
            pnlRow.setPadding(0, dp(12), 0, dp(10));

            LinearLayout pnlBlock = column();
            pnlBlock.addView(label("NET K/Z", 9, DIM, true));
            TextView pnlValue = label(m == null ? "Fiyat bekleniyor" : money(pl), 20,
                    m == null ? DIM : pl < 0 ? DOWN : UP, true);
            pnlBlock.addView(pnlValue);
            pnlRow.addView(pnlBlock, new LinearLayout.LayoutParams(0, -2, 1));

            TextView pnlPercent = label(m == null ? "—" : percent(pnlPct), 13,
                    m == null ? DIM : pnlPct < 0 ? DOWN : UP, true);
            pnlPercent.setBackground(shape(SURFACE_2, 14));
            pnlPercent.setPadding(dp(9), dp(7), dp(9), dp(7));
            pnlRow.addView(pnlPercent);
            c.addView(pnlRow);

            LinearLayout metrics = new LinearLayout(this);
            metrics.setOrientation(LinearLayout.HORIZONTAL);
            metrics.addView(positionMetric("GİRİŞ", num(p.entry)),
                    new LinearLayout.LayoutParams(0, -2, 1));
            metrics.addView(positionMetric("GÜNCEL", m == null ? "—" : num(m)),
                    new LinearLayout.LayoutParams(0, -2, 1));
            metrics.addView(positionMetric("TEMİNAT", two(p.margin)),
                    new LinearLayout.LayoutParams(0, -2, 1));
            c.addView(metrics);

            View divider = new View(this);
            divider.setBackgroundColor(0x22FFFFFF);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(-1, dp(1));
            dividerParams.topMargin = dp(12);
            dividerParams.bottomMargin = dp(10);
            c.addView(divider, dividerParams);

            TextView risk = label("STOP  " + num(p.entry * (1 - d * DemoEngine.STOP_MOVE)) +
                            "   ·   HEDEF  " + num(p.entry * (1 + d * DemoEngine.TAKE_MOVE)),
                    11, DIM, false);
            c.addView(risk);
            TextView extra = label("Tepe %" + two(p.peakMove * 100) +
                            "  ·  ATR %" + two(p.atrPct) +
                            "  ·  Ters sinyal " + p.oppositeSignalBars + "/2",
                    11, DIM, false);
            extra.setPadding(0, dp(5), 0, 0);
            c.addView(extra);

            TextView close = label("Pozisyonu kapat", 12, ACCENT, true);
            close.setGravity(Gravity.CENTER);
            close.setBackground(shape(0xFF202B38, 12));
            close.setPadding(dp(10), dp(9), dp(10), dp(9));
            LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(-1, -2);
            closeParams.topMargin = dp(12);
            c.addView(close, closeParams);

            c.setOnClickListener(v -> {
                Double now = marks.get(p.symbol);
                if (now != null && bot.running) {
                    confirm(p.symbol + " güncel fiyattan kapatılsın mı?", () -> {
                        demo.close(p, now, "ELLE");
                        bot.save();
                        render();
                    });
                } else {
                    Toast.makeText(this, "Güncel fiyat için taramayı başlatın.", Toast.LENGTH_SHORT).show();
                }
            });

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.topMargin = dp(9);
            body.addView(c, cardParams);
        }
    }

    View positionMetric(String title, String value) {
        LinearLayout m = column();
        m.setPadding(dp(8), dp(8), dp(8), dp(8));
        m.setBackground(shape(SURFACE_2, 11));
        m.addView(label(title, 8, DIM, true));
        m.addView(label(value, 11, TXT, true));
        return m;
    }

    void rate(String label, String side, int limit) {
        int n = 0;
        int w = 0;
        for (DemoEngine.ClosedTrade t : demo.history()) {
            if (side != null && !t.side.equals(side)) continue;
            if (n == limit) break;
            n++;
            if (t.pnl > 0) w++;
        }
        int pct = n == 0 ? 0 : Math.round(100f * w / n);
        card(label,
                n == 0 ? "Kapanmış işlem yok" : w + " kazanan  •  " + (n - w) + " kaybeden",
                n == 0 ? DIM : pct >= 50 ? UP : DOWN, null);
    }

    void performance() {
        addSectionTitle("Performans özeti", demo.trades() + " tamamlanan işlem");
        double[] s = demo.stats();

        LinearLayout kpis = new LinearLayout(this);
        kpis.setOrientation(LinearLayout.HORIZONTAL);
        kpis.addView(kpi("Kazanma", demo.trades() == 0 ? "—" : "%" + two(s[0]), UP),
                new LinearLayout.LayoutParams(0, dp(88), 1));
        kpis.addView(kpi("Net K/Z", money(s[1]), s[1] < 0 ? DOWN : UP),
                new LinearLayout.LayoutParams(0, dp(88), 1));
        kpis.addView(kpi("Kâr faktörü", two(s[2]), BLUE),
                new LinearLayout.LayoutParams(0, dp(88), 1));
        body.addView(kpis);

        card("Son 20 işlem başarısı", "", demo.trades() == 0 ? DIM : UP, null);
        rate("Genel sonuç", null, 300);
        rate("LONG sonuçları", "LONG", 300);
        rate("SHORT sonuçları", "SHORT", 300);

        addSectionTitle("Bakiye eğrisi", "Son 30 gün");
        final List<Double> curve = demo.curve();
        body.addView(new View(this) {
            final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override
            protected void onDraw(Canvas g) {
                if (curve.size() < 2) return;
                double lo = Collections.min(curve);
                double hi = Collections.max(curve);
                double span = Math.max(hi - lo, 1);
                paint.setColor(ACCENT);
                paint.setStrokeWidth(dp(2));
                paint.setStyle(Paint.Style.STROKE);
                float w = getWidth();
                float h = getHeight() - dp(22);
                for (int i = 1; i < curve.size(); i++) {
                    g.drawLine(w * (i - 1) / (curve.size() - 1),
                            dp(11) + (float) (h * (hi - curve.get(i - 1)) / span),
                            w * i / (curve.size() - 1),
                            dp(11) + (float) (h * (hi - curve.get(i)) / span),
                            paint);
                }
            }
        }, new LinearLayout.LayoutParams(-1, dp(140)));

        addSectionTitle("İşlem geçmişi", "Son 30 işlem");
        for (DemoEngine.ClosedTrade t : demo.history().subList(0, Math.min(30, demo.trades()))) {
            card(t.symbol + "  ·  " + t.side,
                    t.reason + "  •  " + num(t.entry) + " → " + num(t.exit) +
                            "\n" + money(t.pnl),
                    t.pnl < 0 ? DOWN : UP, null);
        }
        if (demo.trades() == 0) card("Geçmiş boş", "Kapanan işlemler burada listelenir.", DIM, null);

        Button reset = button("Demoyu sıfırla", v -> confirm(
                "Bakiye, açık pozisyonlar ve işlem geçmişi silinsin mi?",
                () -> {
                    BotService.stop(this, "Demo sıfırlandı.");
                    demo.reset();
                    bot.save();
                    render();
                }));
        reset.setBackground(shape(0xFF2A303A, 14));
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(-1, dp(48));
        resetParams.topMargin = dp(12);
        resetParams.bottomMargin = dp(16);
        body.addView(reset, resetParams);
    }

    View kpi(String title, String value, int accent) {
        LinearLayout c = column();
        c.setBackground(shape(SURFACE, 14));
        c.setPadding(dp(10), dp(10), dp(10), dp(10));
        c.setGravity(Gravity.CENTER);
        c.addView(label(title, 10, DIM, true));
        c.addView(label(value, 16, accent, true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(88), 1);
        p.leftMargin = dp(3);
        p.rightMargin = dp(3);
        c.setLayoutParams(p);
        return c;
    }

    void signalSettings() {
        ScrollView sc = new ScrollView(this);
        LinearLayout box = column();
        sc.addView(box);
        box.setPadding(dp(20), dp(10), dp(20), dp(10));

        EditText fast = input("EMA hızlı", Integer.toString(bot.fastEma));
        box.addView(fast);
        EditText slow = input("EMA yavaş", Integer.toString(bot.slowEma));
        box.addView(slow);
        EditText score = input("Minimum teyit puanı (0-6)", Integer.toString(bot.minScore));
        box.addView(score);
        EditText volume = input("Minimum hacim çarpanı", two(bot.minVolume));
        box.addView(volume);
        EditText longMin = input("LONG RSI alt sınır", two(bot.longRsiMin));
        box.addView(longMin);
        EditText longMax = input("LONG RSI üst sınır", two(bot.longRsiMax));
        box.addView(longMax);
        EditText shortMin = input("SHORT RSI alt sınır", two(bot.shortRsiMin));
        box.addView(shortMin);
        EditText shortMax = input("SHORT RSI üst sınır", two(bot.shortRsiMax));
        box.addView(shortMax);

        new AlertDialog.Builder(this)
                .setTitle("Gelişmiş sinyal ayarları")
                .setView(sc)
                .setPositiveButton("Uygula", (d, w) -> {
                    try {
                        int f = Integer.parseInt(fast.getText().toString().trim());
                        int s = Integer.parseInt(slow.getText().toString().trim());
                        int n = Integer.parseInt(score.getText().toString().trim());
                        double mv = Double.parseDouble(volume.getText().toString().trim());
                        double lm = Double.parseDouble(longMin.getText().toString().trim());
                        double lx = Double.parseDouble(longMax.getText().toString().trim());
                        double sm = Double.parseDouble(shortMin.getText().toString().trim());
                        double sx = Double.parseDouble(shortMax.getText().toString().trim());
                        if (f < 2 || s <= f || n < 0 || n > 6 || mv < 0 ||
                                lm < 0 || lx > 100 || sm < 0 || sx > 100 || lm > lx || sm > sx) {
                            Toast.makeText(this, "Geçersiz aralık.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        bot.fastEma = f;
                        bot.slowEma = s;
                        bot.minScore = n;
                        bot.minVolume = mv;
                        bot.longRsiMin = lm;
                        bot.longRsiMax = lx;
                        bot.shortRsiMin = sm;
                        bot.shortRsiMax = sx;
                        bot.prefs().edit()
                                .putInt("fastEma", f).putInt("slowEma", s).putInt("minScore6", n)
                                .putFloat("minVolume", (float) mv)
                                .putFloat("longRsiMin", (float) lm).putFloat("longRsiMax", (float) lx)
                                .putFloat("shortRsiMin", (float) sm).putFloat("shortRsiMax", (float) sx)
                                .apply();
                        render();
                        Toast.makeText(this, "Ayarlar uygulandı.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Sayısal değer girin.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Vazgeç", null)
                .show();
    }

    EditText input(String label, String value) {
        EditText e = new EditText(this);
        e.setHint(label);
        e.setText(value);
        e.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL |
                InputType.TYPE_NUMBER_FLAG_SIGNED);
        e.setTextColor(TXT);
        e.setHintTextColor(DIM);
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        e.setBackground(shape(SURFACE_2, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(7);
        e.setLayoutParams(p);
        return e;
    }

    void confirm(String question, Runnable yes) {
        new AlertDialog.Builder(this)
                .setMessage(question)
                .setPositiveButton("Evet", (d, w) -> yes.run())
                .setNegativeButton("Vazgeç", null)
                .show();
    }
}
