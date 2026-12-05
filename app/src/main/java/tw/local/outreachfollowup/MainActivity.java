package tw.local.outreachfollowup;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String[] PLATFORMS = {
            "Instagram", "LinkedIn", "Facebook", "Email", "WhatsApp", "LINE", "TikTok", "Other"};
    private JSONArray contacts;
    private LinearLayout page;

    /** Keeps the screens and date picker in English whatever the phone language is. */
    @Override
    protected void attachBaseContext(Context base) {
        Locale.setDefault(Locale.US);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(Locale.US);
        super.attachBaseContext(base.createConfigurationContext(config));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        page = column();
        page.setPadding(dp(16), dp(16), dp(16), dp(32));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        ReminderReceiver.schedule(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        contacts = Store.load(this);
        render();
    }

    private void render() {
        page.removeAllViews();
        page.addView(text("Outreach Follow Up", 24, true));
        page.addView(button("+ Add contact", v -> edit(-1)));
        section("Follow up today", true, "Nobody to follow up today.");
        section("Coming up", false, "Nothing scheduled yet.");
    }

    private void section(String title, boolean due, String empty) {
        TextView heading = text(title, 18, true);
        heading.setPadding(0, dp(20), 0, dp(4));
        page.addView(heading);
        List<Integer> rows = new ArrayList<>();
        for (int i = 0; i < contacts.length(); i++) {
            if (Store.isDue(contacts.optJSONObject(i)) == due) rows.add(i);
        }
        rows.sort((a, b) -> contacts.optJSONObject(a).optString("date")
                .compareTo(contacts.optJSONObject(b).optString("date")));
        if (rows.isEmpty()) page.addView(text(empty, 14, false));
        for (int i : rows) page.addView(card(i, due));
    }

    private View card(int index, boolean due) {
        JSONObject o = contacts.optJSONObject(index);
        boolean replied = o.optBoolean("replied");
        LinearLayout card = column();
        card.setPadding(dp(12), dp(12), dp(12), dp(8));
        card.setBackgroundColor(Color.parseColor(due ? "#FDEBE4" : "#F0F2F5"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        card.addView(text(o.optString("name"), 17, true));
        card.addView(text(o.optString("platform") + " · " + (replied ? "✅ Replied" : "⏳ No reply yet"), 14, false));
        card.addView(text((due ? "Due: " : "Next: ") + o.optString("date"), 14, due));
        if (!o.optString("note").isEmpty()) card.addView(text(o.optString("note"), 14, false));

        card.addView(button(replied ? "Mark as no reply" : "Mark as replied",
                v -> change(o, "replied", !replied)));
        for (int days : new int[]{3, 7}) {
            card.addView(button("Followed up, again in " + days + " days", v -> {
                put(o, "replied", false);
                change(o, "date", LocalDate.now().plusDays(days).toString());
            }));
        }
        card.addView(button("Copy follow-up message", v -> {
            String message = "Hi " + o.optString("name") + (replied
                    ? ", thanks for getting back to me! Do you have any questions I can help with?"
                    : ", just following up on my last message. Would love to hear your thoughts when you have a moment. Thanks!");
            getSystemService(ClipboardManager.class)
                    .setPrimaryClip(ClipData.newPlainText("Follow-up", message));
            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
        }));
        card.addView(button("Edit", v -> edit(index)));
        card.addView(button("Delete", v -> new AlertDialog.Builder(this)
                .setMessage("Delete " + o.optString("name") + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> {
                    contacts.remove(index);
                    saveAndRender();
                }).show()));
        return card;
    }

    /** index -1 adds a new contact. */
    private void edit(int index) {
        JSONObject old = index < 0 ? new JSONObject() : contacts.optJSONObject(index);
        LinearLayout form = column();
        form.setPadding(dp(20), dp(8), dp(20), 0);

        EditText name = input("Name", old.optString("name"));
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        Spinner platform = new Spinner(this);
        platform.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, PLATFORMS));
        for (int i = 0; i < PLATFORMS.length; i++) {
            if (PLATFORMS[i].equals(old.optString("platform"))) platform.setSelection(i);
        }
        CheckBox replied = new CheckBox(this);
        replied.setText("They replied");
        replied.setChecked(old.optBoolean("replied"));
        EditText note = input("Notes (optional)", old.optString("note"));
        LocalDate[] date = {index < 0 ? LocalDate.now().plusDays(3) : LocalDate.parse(old.optString("date"))};
        Button pick = button("Next follow-up: " + date[0], null);
        pick.setOnClickListener(v -> new DatePickerDialog(this, (view, y, m, d) -> {
            date[0] = LocalDate.of(y, m + 1, d);
            pick.setText("Next follow-up: " + date[0]);
        }, date[0].getYear(), date[0].getMonthValue() - 1, date[0].getDayOfMonth()).show());

        for (View v : new View[]{name, platform, replied, note, pick}) form.addView(v);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(index < 0 ? "Add contact" : "Edit contact")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();
        dialog.show();
        // Set after show() so an empty name keeps the dialog open.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) {
                name.setError("Enter a name");
                return;
            }
            put(old, "name", n);
            put(old, "platform", platform.getSelectedItem().toString());
            put(old, "replied", replied.isChecked());
            put(old, "note", note.getText().toString().trim());
            put(old, "date", date[0].toString());
            if (index < 0) contacts.put(old);
            saveAndRender();
            dialog.dismiss();
        });
    }

    private void change(JSONObject o, String key, Object value) {
        put(o, key, value);
        saveAndRender();
    }

    private static void put(JSONObject o, String key, Object value) {
        try {
            o.put(key, value);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private void saveAndRender() {
        Store.save(this, contacts);
        render();
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor("#1D1D1B"));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(action);
        return b;
    }

    private EditText input(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        return e;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
