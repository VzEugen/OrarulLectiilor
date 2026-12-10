package md.varzari.magazinonline;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;

public class CatalogActivity extends Activity {
    private Db db;
    private EditText search;
    private Spinner day;
    private ListView list;
    private TextView summary;
    private final ArrayList<Integer> ids = new ArrayList<>();
    private final ArrayList<String[]> rows = new ArrayList<>();
    private BaseAdapter adapter;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new Db(this);
        build();
    }

    private void build() {
        LinearLayout page = Ui.page(this);
        Ui.section(page, Ui.title(this, "Orarul lecțiilor"));
        Ui.section(page, Ui.text(this, "Programul săptămânal, într-un singur loc.", 15, false, Ui.MUTED));
        search = Ui.input(this, "Caută disciplina, profesorul sau sala", InputType.TYPE_CLASS_TEXT);
        page.addView(search);
        day = new Spinner(this);
        String[] days = {"Toate zilele", "Luni", "Marți", "Miercuri", "Joi", "Vineri", "Sâmbătă"};
        day.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, days) {
            private TextView style(TextView v, boolean drop) {
                v.setTextColor(Ui.TEXT);
                v.setTextSize(16);
                v.setPadding(Ui.dp(CatalogActivity.this, 14), Ui.dp(CatalogActivity.this, 10), Ui.dp(CatalogActivity.this, 14), Ui.dp(CatalogActivity.this, 10));
                if (drop) v.setBackgroundColor(Ui.SURFACE);
                return v;
            }

            @Override
            public View getView(int p, View c, android.view.ViewGroup parent) {
                return style((TextView) super.getView(p, c, parent), false);
            }

            @Override
            public View getDropDownView(int p, View c, android.view.ViewGroup parent) {
                return style((TextView) super.getDropDownView(p, c, parent), true);
            }
        });
        day.setPopupBackgroundDrawable(Ui.round(Ui.SURFACE, Ui.dp(this, 10), Ui.BORDER));
        day.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.TEXT));
        page.addView(day, new LinearLayout.LayoutParams(-1, Ui.dp(this, 48)));
        Ui.gap(page, 10);
        summary = Ui.text(this, "", 13, true, Ui.TEAL);
        page.addView(summary);
        list = new ListView(this);
        list.setDividerHeight(0);
        list.setBackgroundColor(Ui.BG);
        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return rows.size();
            }

            @Override
            public Object getItem(int p) {
                return rows.get(p);
            }

            @Override
            public long getItemId(int p) {
                return ids.get(p);
            }

            @Override
            public View getView(int p, View old, android.view.ViewGroup parent) {
                LinearLayout outer = new LinearLayout(CatalogActivity.this);
                outer.setOrientation(1);
                outer.setPadding(0, 0, 0, Ui.dp(CatalogActivity.this, 9));
                String[] r = rows.get(p);
                if (p == 0 || !rows.get(p - 1)[2].equals(r[2])) {
                    TextView heading = Ui.text(CatalogActivity.this, r[2].toUpperCase(java.util.Locale.ROOT), 13, true, Ui.TEAL);
                    heading.setPadding(Ui.dp(CatalogActivity.this, 2), Ui.dp(CatalogActivity.this, 12), 0, Ui.dp(CatalogActivity.this, 7));
                    outer.addView(heading, new LinearLayout.LayoutParams(-1, -2));
                }
                LinearLayout card = new LinearLayout(CatalogActivity.this);
                card.setOrientation(1);
                card.setPadding(Ui.dp(CatalogActivity.this, 15), Ui.dp(CatalogActivity.this, 12), Ui.dp(CatalogActivity.this, 15), Ui.dp(CatalogActivity.this, 12));
                card.setBackground(Ui.round(Ui.SURFACE, Ui.dp(CatalogActivity.this, 14), Ui.BORDER));
                card.addView(Ui.text(CatalogActivity.this, r[0], 16, true, Ui.TEXT));
                card.addView(Ui.text(CatalogActivity.this, r[1] + "  ·  " + r[3] + "  ·  Sala " + r[4], 13, false, Ui.MUTED));
                outer.addView(card, new LinearLayout.LayoutParams(-1, -2));
                return outer;
            }
        };
        list.setAdapter(adapter);
        page.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        Button add = Ui.button(this, "＋  Adaugă lecție");
        Ui.addButton(page, add);
        setContentView(Ui.scroll(this, page));
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            public void onTextChanged(CharSequence s, int st, int before, int count) {
                load();
            }

            public void afterTextChanged(android.text.Editable e) {
            }
        });
        day.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                load();
            }

            public void onNothingSelected(AdapterView<?> p) {
            }
        });
        list.setOnItemClickListener((p, v, pos, id) -> {
            Intent i = new Intent(this, LessonDetailsActivity.class);
            i.putExtra("lesson_id", ids.get(pos));
            startActivity(i);
        });
        add.setOnClickListener(v -> startActivity(new Intent(this, LessonFormActivity.class)));
        load();
    }

    private void load() {
        if (list == null) return;
        ids.clear();
        rows.clear();
        Cursor c = db.lessons(search.getText().toString(), String.valueOf(day.getSelectedItem()));
        while (c.moveToNext()) {
            ids.add(c.getInt(0));
            rows.add(new String[]{c.getString(1), c.getString(2), c.getString(4), c.getString(5), c.getString(3)});
        }
        c.close();
        adapter.notifyDataSetChanged();
        summary.setText(ids.size() + (ids.size() == 1 ? " lecție găsită" : " lecții găsite"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null && list != null) load();
    }
}
