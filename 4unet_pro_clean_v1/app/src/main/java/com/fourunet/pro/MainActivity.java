package com.fourunet.pro;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int REQ_FILE = 20;

    LinearLayout root;
    LinearLayout content;
    LinearLayout nav;
    String activeTab = "home";
    int selectedAmount = 50;

    final int purple = Color.rgb(109, 75, 179);
    final int purpleLight = Color.rgb(200, 179, 255);
    final int bg = Color.rgb(17, 16, 22);
    final int card = Color.rgb(30, 27, 41);
    final int card2 = Color.rgb(40, 35, 55);
    final int text = Color.rgb(244, 241, 255);
    final int muted = Color.rgb(185, 179, 201);
    final int green = Color.rgb(66, 245, 138);
    final int orange = Color.rgb(255, 189, 89);
    final int red = Color.rgb(255, 99, 122);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppStore.ensureDefaultCategories(this);
        requestPermissionsIfNeeded();
        buildLayout();
        showHome();
    }

    private void requestPermissionsIfNeeded() {
        ArrayList<String> perms = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) perms.add(Manifest.permission.RECEIVE_SMS);
        if (checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) perms.add(Manifest.permission.READ_SMS);
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) perms.add(Manifest.permission.SEND_SMS);
        if (!perms.isEmpty()) requestPermissions(perms.toArray(new String[0]), 10);
    }

    private void buildLayout() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        setContentView(root);

        root.addView(header(), new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(card);
        nav.setPadding(dp(4), dp(6), dp(4), dp(6));
        root.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        rebuildNav();
    }

    private View header() {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.VERTICAL);
        h.setPadding(dp(16), dp(24), dp(16), dp(14));
        h.setBackgroundColor(purple);

        TextView title = tv("4U NET Pro", 22, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        h.addView(title);

        TextView sub = tv("بيع الكروت تلقائيًا حسب رسائل الإيداع", 12, Color.argb(220, 255,255,255), false);
        sub.setGravity(Gravity.CENTER);
        h.addView(sub);
        return h;
    }

    private void rebuildNav() {
        nav.removeAllViews();
        nav.addView(navButton("الرئيسية", "home", "⌂", v -> showHome()));
        nav.addView(navButton("الفئات", "categories", "▦", v -> showCategories()));
        nav.addView(navButton("استيراد", "import", "⇧", v -> showImport()));
        nav.addView(navButton("السجلات", "logs", "☰", v -> showLogs()));
        nav.addView(navButton("الإعدادات", "settings", "⚙", v -> showSettings()));
    }

    private Button navButton(String label, String key, String icon, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(icon + "\n" + label);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setTextColor(key.equals(activeTab) ? purpleLight : muted);
        b.setBackground(round(key.equals(activeTab) ? Color.rgb(48, 42, 66) : card, dp(16), Color.TRANSPARENT, 0));
        b.setOnClickListener(listener);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(58), 1));
        return b;
    }

    private void setTab(String key) { activeTab = key; rebuildNav(); }
    private void clear() { content.removeAllViews(); }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable round(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radius);
        if (strokeWidth > 0) gd.setStroke(strokeWidth, strokeColor);
        return gd;
    }

    private TextView tv(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private LinearLayout cardBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.setBackground(round(card, dp(18), Color.argb(35, 255,255,255), dp(1)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(12));
        box.setLayoutParams(lp);
        return box;
    }

    private TextView title(String s) {
        TextView t = tv(s, 20, text, true);
        t.setPadding(0, 0, 0, dp(12));
        return t;
    }

    private TextView small(String s) {
        TextView t = tv(s, 13, muted, false);
        t.setLineSpacing(2, 1.1f);
        return t;
    }

    private TextView badge(String s, int color) {
        TextView b = tv(s, 12, color, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(10), dp(5), dp(10), dp(5));
        b.setBackground(round(Color.argb(24, Color.red(color), Color.green(color), Color.blue(color)), dp(18), color, dp(1)));
        return b;
    }

    private Button action(String label, int bgColor, int fgColor, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(fgColor);
        b.setTypeface(null, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(round(bgColor, dp(16), Color.TRANSPARENT, 0));
        b.setOnClickListener(listener);
        return b;
    }

    private void showHome() {
        setTab("home");
        clear();

        LinearLayout status = cardBox();
        status.addView(tv("واجهة For You", 20, text, true));
        status.addView(small(AppStore.isAutoSendEnabled(this) ? "النظام يعمل تلقائيًا ويستقبل رسائل Jawali / Jaib / ONE Cash." : "الإرسال التلقائي متوقف من الإعدادات."));
        content.addView(status);

        LinearLayout row1 = new LinearLayout(this); row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(stat("متاح", String.valueOf(AppStore.totalAvailable(this))), new LinearLayout.LayoutParams(0, -2, 1));
        row1.addView(stat("مباع", String.valueOf(AppStore.totalSold(this))), new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(row1);

        LinearLayout row2 = new LinearLayout(this); row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(stat("عمليات", String.valueOf(AppStore.loadLogs(this).size())), new LinearLayout.LayoutParams(0, -2, 1));
        row2.addView(stat("فئات", String.valueOf(AppStore.loadCategories(this).size())), new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(row2);

        content.addView(title("الفئات السريعة"));
        for (CategoryItem c : AppStore.loadCategories(this)) {
            content.addView(categorySummary(c));
        }
    }

    private View stat(String label, String value) {
        LinearLayout box = cardBox();
        TextView l = tv(label, 12, muted, false); l.setGravity(Gravity.CENTER);
        TextView v = tv(value, 28, text, true); v.setGravity(Gravity.CENTER);
        box.addView(l); box.addView(v);
        return box;
    }

    private View categorySummary(CategoryItem c) {
        LinearLayout box = cardBox();
        LinearLayout top = new LinearLayout(this); top.setOrientation(LinearLayout.HORIZONTAL);
        top.addView(badge(String.valueOf(c.amount), purpleLight), new LinearLayout.LayoutParams(-2, -2));
        TextView name = tv(c.name, 17, text, true);
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        box.addView(top);
        box.addView(small("المتاح: " + AppStore.availableCount(this, c.amount) + " | المباع: " + AppStore.soldCount(this, c.amount)));
        return box;
    }

    private void showCategories() {
        setTab("categories");
        clear();
        content.addView(title("إدارة الفئات"));

        LinearLayout add = cardBox();
        add.addView(tv("إضافة فئة جديدة", 17, text, true));
        add.addView(small("أي فئة تضيفها ستظهر مع الفئات الأساسية وتصبح قابلة للإدارة."));
        add.addView(action("إضافة فئة", purple, Color.WHITE, v -> showCategoryDialog(null)));
        content.addView(add);

        for (CategoryItem c : AppStore.loadCategories(this)) {
            LinearLayout box = cardBox();
            box.addView(tv(c.name + " - " + c.amount + " ريال", 18, text, true));
            box.addView(small("الحالة: " + (c.active ? "مفعلة" : "موقفة") + "\nالمتاح: " + AppStore.availableCount(this, c.amount) + " | المباع: " + AppStore.soldCount(this, c.amount)));

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.addView(action("عرض الكروت", card2, text, v -> showCardsForCategory(c)), new LinearLayout.LayoutParams(0, -2, 1));
            actions.addView(action("تعديل", purple, Color.WHITE, v -> showCategoryDialog(c)), new LinearLayout.LayoutParams(0, -2, 1));
            box.addView(actions);

            Button del = action("حذف الفئة", Color.rgb(82,30,42), Color.WHITE, v -> confirmDeleteCategory(c));
            box.addView(del);
            content.addView(box);
        }
    }

    private void showCategoryDialog(CategoryItem category) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(8), dp(8), dp(8), dp(8));

        EditText amount = new EditText(this);
        amount.setHint("قيمة الفئة مثل 100");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER);
        amount.setText(category == null ? "" : String.valueOf(category.amount));

        EditText name = new EditText(this);
        name.setHint("اسم الفئة");
        name.setInputType(InputType.TYPE_CLASS_TEXT);
        name.setText(category == null ? "" : category.name);

        CheckBox active = new CheckBox(this);
        active.setText("الفئة مفعلة");
        active.setChecked(category == null || category.active);

        layout.addView(amount);
        layout.addView(name);
        layout.addView(active);

        new AlertDialog.Builder(this)
                .setTitle(category == null ? "إضافة فئة" : "تعديل فئة")
                .setView(layout)
                .setPositiveButton("حفظ", (d, w) -> {
                    int a = 0;
                    try { a = Integer.parseInt(amount.getText().toString().trim()); } catch (Exception ignored) {}
                    if (a <= 0) { toast("أدخل فئة صحيحة"); return; }
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) n = "فئة " + a;
                    if (category == null) {
                        boolean ok = AppStore.addCategory(this, a);
                        if (!ok) toast("الفئة موجودة مسبقًا");
                    } else {
                        AppStore.updateCategory(this, category, a, n, active.isChecked());
                    }
                    showCategories();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void confirmDeleteCategory(CategoryItem c) {
        new AlertDialog.Builder(this)
                .setTitle("حذف الفئة")
                .setMessage("سيتم حذف الفئة من القائمة فقط، ولن يتم حذف الكروت المخزنة إلا إذا حذفتها يدويًا.")
                .setPositiveButton("حذف", (d,w) -> { AppStore.deleteCategory(this, c); showCategories(); })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void showCardsForCategory(CategoryItem c) {
        setTab("categories");
        clear();
        content.addView(title("كروت " + c.name));

        LinearLayout tools = cardBox();
        tools.addView(tv("إدارة كروت الفئة", 17, text, true));
        tools.addView(action("إضافة كروت يدويًا", purple, Color.WHITE, v -> { selectedAmount = c.amount; showManualAddDialog(); }));
        tools.addView(action("استيراد TXT لهذه الفئة", card2, text, v -> { selectedAmount = c.amount; openTxtFile(); }));
        content.addView(tools);

        ArrayList<CardItem> list = AppStore.cardsByAmount(this, c.amount);
        if (list.isEmpty()) {
            LinearLayout empty = cardBox();
            empty.addView(small("لا توجد كروت في هذه الفئة."));
            content.addView(empty);
            return;
        }

        for (CardItem item : list) {
            LinearLayout box = cardBox();
            box.addView(badge(item.sold ? "مباع" : "متاح", item.sold ? orange : green));
            box.addView(tv(item.code, 17, text, true));
            if (item.sold) box.addView(small("أرسل إلى: " + item.buyerPhone + "\nالوقت: " + item.soldAt));
            LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.addView(action("تعديل", purple, Color.WHITE, v -> showCardEditDialog(item)), new LinearLayout.LayoutParams(0, -2, 1));
            actions.addView(action("حذف", Color.rgb(82,30,42), Color.WHITE, v -> { AppStore.deleteCard(this, item.id); showCardsForCategory(c); }), new LinearLayout.LayoutParams(0, -2, 1));
            box.addView(actions);
            content.addView(box);
        }
    }

    private void showCardEditDialog(CardItem card) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        EditText amount = new EditText(this); amount.setInputType(InputType.TYPE_CLASS_NUMBER); amount.setText(String.valueOf(card.amount));
        EditText code = new EditText(this); code.setInputType(InputType.TYPE_CLASS_TEXT); code.setText(card.code);
        CheckBox sold = new CheckBox(this); sold.setText("مباع"); sold.setChecked(card.sold);
        layout.addView(amount); layout.addView(code); layout.addView(sold);

        new AlertDialog.Builder(this)
                .setTitle("تعديل كرت")
                .setView(layout)
                .setPositiveButton("حفظ", (d,w) -> {
                    int a = 0;
                    try { a = Integer.parseInt(amount.getText().toString().trim()); } catch(Exception ignored) {}
                    if (a <= 0 || code.getText().toString().trim().isEmpty()) { toast("بيانات غير صحيحة"); return; }
                    AppStore.updateCard(this, card, a, code.getText().toString().trim(), sold.isChecked());
                    showCategories();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void showImport() {
        setTab("import");
        clear();
        content.addView(title("استيراد الكروت"));

        LinearLayout picker = cardBox();
        picker.addView(tv("اختر الفئة", 17, text, true));
        ArrayList<CategoryItem> cats = AppStore.loadCategories(this);
        String[] labels = new String[cats.size()];
        for (int i = 0; i < cats.size(); i++) labels[i] = String.valueOf(cats.get(i).amount);
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { selectedAmount = Integer.parseInt(labels[pos]); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        picker.addView(spinner);
        content.addView(picker);

        LinearLayout ops = cardBox();
        ops.addView(tv("إضافة الكروت", 17, text, true));
        ops.addView(small("كل سطر في ملف TXT يساوي كرت واحد. يتم تجاهل المكرر والفارغ."));
        ops.addView(action("استيراد من ملف TXT", purple, Color.WHITE, v -> openTxtFile()));
        ops.addView(action("إضافة يدوية", card2, text, v -> showManualAddDialog()));
        content.addView(ops);
    }

    private void showLogs() {
        setTab("logs");
        clear();
        content.addView(title("السجلات والتقارير"));

        LinearLayout report = cardBox();
        report.addView(tv("تقرير PDF", 17, text, true));
        report.addView(small("سيضاف تصدير PDF مفصل في التحديث القادم V2. حاليًا يمكنك متابعة كل العمليات هنا."));
        content.addView(report);

        ArrayList<OperationLog> logs = AppStore.loadLogs(this);
        if (logs.isEmpty()) {
            LinearLayout empty = cardBox();
            empty.addView(small("لا توجد عمليات حتى الآن."));
            content.addView(empty);
            return;
        }

        for (OperationLog log : logs) {
            LinearLayout box = cardBox();
            int color = log.status.contains("تم") ? green : (log.status.contains("معلق") ? orange : red);
            box.addView(badge(log.status, color));
            box.addView(tv(log.amount + " ريال", 18, text, true));
            box.addView(small("الدفع: " + log.provider + "\nالرقم: " + (log.customerPhone.isEmpty() ? "-" : log.customerPhone) + "\nالاسم: " + (log.customerName.isEmpty() ? "-" : log.customerName) + "\nالكرت: " + (log.cardCode.isEmpty() ? "-" : log.cardCode) + "\nالوقت: " + log.createdAt + "\nملاحظة: " + log.message));
            content.addView(box);
        }
    }

    private void showSettings() {
        setTab("settings");
        clear();
        content.addView(title("الإعدادات"));

        LinearLayout auto = cardBox();
        Switch sw = new Switch(this);
        sw.setText("تشغيل الإرسال التلقائي");
        sw.setTextColor(text);
        sw.setTextSize(17);
        sw.setTypeface(null, Typeface.BOLD);
        sw.setChecked(AppStore.isAutoSendEnabled(this));
        sw.setOnCheckedChangeListener((b, enabled) -> AppStore.setAutoSendEnabled(this, enabled));
        auto.addView(sw);
        auto.addView(small("الرسائل الموثوقة: Jawali / Jaib / ONE Cash."));
        content.addView(auto);

        LinearLayout trusted = cardBox();
        trusted.addView(tv("الأسماء الموثوقة لوَن كاش", 17, text, true));
        trusted.addView(small("أضف الاسم كما يظهر في ONE Cash مع رقم الإرسال. المطابقة تكون على الاسم الثلاثي."));
        trusted.addView(action("إدارة الأسماء الموثوقة", purple, Color.WHITE, v -> showTrustedContacts()));
        content.addView(trusted);

        LinearLayout danger = cardBox();
        danger.addView(tv("حذف البيانات", 17, text, true));
        danger.addView(action("حذف كل البيانات", Color.rgb(82,30,42), Color.WHITE, v -> new AlertDialog.Builder(this)
                .setTitle("تأكيد")
                .setMessage("هل تريد حذف كل البيانات؟")
                .setPositiveButton("نعم", (d,w) -> { AppStore.clearAll(this); showHome(); })
                .setNegativeButton("إلغاء", null)
                .show()));
        content.addView(danger);
    }

    private void showTrustedContacts() {
        setTab("settings");
        clear();
        content.addView(title("الأسماء الموثوقة"));

        LinearLayout add = cardBox();
        add.addView(action("إضافة اسم موثوق", purple, Color.WHITE, v -> showTrustedDialog()));
        add.addView(small("بعد اعتماد الاسم مرة واحدة، أي تحويل لاحق بنفس الاسم الثلاثي سيتم اعتماده تلقائيًا."));
        content.addView(add);

        ArrayList<TrustedContact> list = AppStore.loadTrustedContacts(this);
        for (TrustedContact contact : list) {
            LinearLayout box = cardBox();
            box.addView(tv(contact.fullName, 18, text, true));
            box.addView(small("الاسم الثلاثي: " + contact.tripleName + "\nرقم الإرسال: " + contact.phone));
            box.addView(action("حذف", Color.rgb(82,30,42), Color.WHITE, v -> { AppStore.deleteTrustedContact(this, contact.id); showTrustedContacts(); }));
            content.addView(box);
        }
    }

    private void showTrustedDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        EditText name = new EditText(this); name.setHint("الاسم كما يظهر في ONE Cash");
        EditText phone = new EditText(this); phone.setHint("رقم الإرسال"); phone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(name); layout.addView(phone);
        new AlertDialog.Builder(this)
                .setTitle("إضافة اسم موثوق")
                .setView(layout)
                .setPositiveButton("حفظ", (d,w) -> {
                    if (name.getText().toString().trim().isEmpty() || phone.getText().toString().trim().isEmpty()) { toast("الاسم والرقم مطلوبان"); return; }
                    AppStore.addTrustedContact(this, name.getText().toString().trim(), phone.getText().toString().trim());
                    showTrustedContacts();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void showManualAddDialog() {
        EditText input = new EditText(this);
        input.setMinLines(7);
        input.setGravity(Gravity.TOP | Gravity.RIGHT);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint("كل سطر = كرت واحد");
        new AlertDialog.Builder(this)
                .setTitle("إضافة كروت فئة " + selectedAmount)
                .setView(input)
                .setPositiveButton("حفظ", (d,w) -> {
                    ArrayList<String> lines = new ArrayList<>();
                    for (String line : input.getText().toString().split("\\r?\\n")) lines.add(line);
                    int added = AppStore.importCards(this, selectedAmount, lines, "manual");
                    toast("تمت إضافة " + added + " كرت");
                    showHome();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void openTxtFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("text/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQ_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE && resultCode == RESULT_OK && data != null) {
            importFromUri(data.getData());
        }
    }

    private void importFromUri(Uri uri) {
        ArrayList<String> lines = new ArrayList<>();
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
            reader.close();
            int added = AppStore.importCards(this, selectedAmount, lines, getFileName(uri));
            toast("تم استيراد " + added + " كرت");
            showHome();
        } catch (Exception e) {
            toast("فشل قراءة الملف: " + e.getMessage());
        }
    }

    private String getFileName(Uri uri) {
        String result = "txt";
        try {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) result = cursor.getString(idx);
                cursor.close();
            }
        } catch(Exception ignored) {}
        return result;
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
