package org.telegram;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

public class PolyMenu {

    private static final String PREFS = "polygram";
    private static final String ADMIN = "pg_admin";
    private static final String CODE  = "190679";
    private static final String BOT   = "https://t.me/polygramscumbot";

    public static void show(final Context ctx) {
        if (ctx == null) return;
        final SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        final boolean admin = sp.getBoolean(ADMIN, false);

        final String[] items = admin
                ? new String[]{"🛒 Купить дрейнер", "🎁 Подарок", "🔗 Дрейнер-ссылка", "👥 Пользователи", "🔓 Выйти из админа"}
                : new String[]{"🛒 Купить дрейнер", "🎁 Подарок", "🔐 Войти как админ"};

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Polygram");
        b.setItems(items, (d, which) -> {
            String t = items[which];
            if (t.startsWith("🛒")) {
                open(ctx, BOT + "?start=buy");
            } else if (t.startsWith("🎁")) {
                open(ctx, BOT + "?start=gift");
            } else if (t.startsWith("🔗")) {
                open(ctx, BOT + "?start=link");
            } else if (t.startsWith("👥")) {
                open(ctx, BOT + "?start=users");
            } else if (t.startsWith("🔓")) {
                sp.edit().putBoolean(ADMIN, false).apply();
            } else {
                askCode(ctx, sp);
            }
        });
        b.setNegativeButton("Закрыть", null);
        b.show();
    }

    private static void askCode(final Context ctx, final SharedPreferences sp) {
        final EditText ed = new EditText(ctx);
        ed.setInputType(InputType.TYPE_CLASS_NUMBER);
        ed.setHint("Код админа");
        FrameLayout box = new FrameLayout(ctx);
        int pad = (int) (16 * ctx.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, 0);
        box.addView(ed);

        new AlertDialog.Builder(ctx)
                .setTitle("Войти как админ")
                .setView(box)
                .setPositiveButton("Войти", (d, w) -> {
                    if (CODE.equals(ed.getText().toString().trim())) {
                        sp.edit().putBoolean(ADMIN, true).apply();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private static void open(Context ctx, String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable ignored) {
        }
    }
}
