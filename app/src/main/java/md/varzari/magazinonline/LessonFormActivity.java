package md.varzari.magazinonline;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

import java.util.Locale;

public class LessonFormActivity extends Activity {
    private Db db;
    private int id = -1;
    private EditText subject, teacher, room;
    private Spinner day;
    private TextView timeValue;
    private String time = "08:00";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new Db(this);
        id = getIntent().getIntExtra("lesson_id", -1);
        build();
        if (id >= 0) load();
    }

    private void build() {
        LinearLayout p = Ui.page(this);
        Ui.section(p, Ui.title(this, id < 0 ? "Lecție nouă" : "Editează lecția"));
        Ui.label(p, "DISCIPLINĂ");
        subject = Ui.input(this, "Ex.: Programarea Java", InputType.TYPE_CLASS_TEXT);
        p.addView(subject);
        Ui.label(p, "PROFESOR");
        teacher = Ui.input(this, "Numele profesorului", InputType.TYPE_CLASS_TEXT);
        p.addView(teacher);
        Ui.label(p, "ZIUA SĂPTĂMÂNII");
        day = new Spinner(this);
        String[] days = {"Luni", "Marți", "Miercuri", "Joi", "Vineri", "Sâmbătă"};
        day.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, days) {
            private TextView style(TextView v, boolean drop) {
                v.setTextColor(Ui.TEXT);
                v.setTextSize(16);
                v.setPadding(Ui.dp(LessonFormActivity.this, 14), Ui.dp(LessonFormActivity.this, 10), Ui.dp(LessonFormActivity.this, 14), Ui.dp(LessonFormActivity.this, 10));
                if (drop) v.setBackgroundColor(Ui.SURFACE);
                return v;
            }

            @Override
            public View getView(int p, View c, android.view.ViewGroup g) {
                return style((TextView) super.getView(p, c, g), false);
            }

            @Override
            public View getDropDownView(int p, View c, android.view.ViewGroup g) {
                return style((TextView) super.getDropDownView(p, c, g), true);
            }
        });
        day.setPopupBackgroundDrawable(Ui.round(Ui.SURFACE, Ui.dp(this, 10), Ui.BORDER));
        day.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.TEXT));
        p.addView(day, new LinearLayout.LayoutParams(-1, Ui.dp(this, 48)));
        Ui.label(p, "ORA ÎNCEPERII");
        timeValue = Ui.text(this, time, 18, true, Ui.TEAL);
        p.addView(timeValue);
        Button pick = Ui.button(this, "Alege ora");
        pick.setBackground(Ui.round(Ui.SURFACE, Ui.dp(this, 12), Ui.BORDER));
        pick.setTextColor(Ui.TEXT);
        Ui.addButton(p, pick);
        pick.setOnClickListener(v -> {
            String[] a = time.split(":");
            new TimePickerDialog(this, R.style.AppDialogTheme, (view, h, m) -> {
                time = String.format(Locale.ROOT, "%02d:%02d", h, m);
                timeValue.setText(time);
            }, Integer.parseInt(a[0]), Integer.parseInt(a[1]), true).show();
        });
        Ui.label(p, "AUDITORIU");
        room = Ui.input(this, "Ex.: 204", InputType.TYPE_CLASS_TEXT);
        p.addView(room);
        Ui.gap(p, 10);
        Button save = Ui.button(this, "Salvează lecția");
        Ui.addButton(p, save);
        Button cancel = Ui.button(this, "Renunță");
        cancel.setBackground(Ui.round(Ui.SURFACE, Ui.dp(this, 12), Ui.BORDER));
        cancel.setTextColor(Ui.TEXT);
        Ui.addButton(p, cancel);
        setContentView(Ui.scroll(this, p));
        save.setOnClickListener(v -> save());
        cancel.setOnClickListener(v -> finish());
    }

    private void load() {
        Cursor c = db.lesson(id);
        if (c.moveToFirst()) {
            subject.setText(c.getString(1));
            teacher.setText(c.getString(2));
            room.setText(c.getString(3));
            String d = c.getString(4);
            for (int i = 0; i < day.getCount(); i++)
                if (day.getItemAtPosition(i).toString().equals(d)) day.setSelection(i);
            time = c.getString(5);
            timeValue.setText(time);
        }
        c.close();
    }

    private void save() {
        String s = subject.getText().toString().trim(), t = teacher.getText().toString().trim(), r = room.getText().toString().trim();
        if (s.isEmpty()) {
            subject.setError("Introduceți disciplina");
            return;
        }
        if (t.isEmpty()) {
            teacher.setError("Introduceți profesorul");
            return;
        }
        if (r.isEmpty()) {
            room.setError("Introduceți sala");
            return;
        }
        db.saveLesson(id, s, t, r, String.valueOf(day.getSelectedItem()), time);
        Ui.toast(this, id < 0 ? "Lecție adăugată" : "Modificări salvate");
        setResult(RESULT_OK, new Intent());
        finish();
    }
}
