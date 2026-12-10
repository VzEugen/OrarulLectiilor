package md.varzari.magazinonline;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class LessonDetailsActivity extends Activity {
    private Db db;
    private int id;
    private String subject;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new Db(this);
        id = getIntent().getIntExtra("lesson_id", -1);
        show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null && id >= 0) show();
    }

    private void show() {
        Cursor c = db.lesson(id);
        if (!c.moveToFirst()) {
            c.close();
            finish();
            return;
        }
        subject = c.getString(1);
        String teacher = c.getString(2), room = c.getString(3), day = c.getString(4), time = c.getString(5);
        c.close();
        LinearLayout p = Ui.page(this);
        Ui.section(p, Ui.title(this, "Detalii lecției"));
        Ui.gap(p, 18);
        Ui.section(p, Ui.text(this, subject, 23, true, Ui.TEXT));
        Ui.gap(p, 8);
        Ui.section(p, Ui.text(this, "Profesor", 13, true, Ui.MUTED));
        Ui.section(p, Ui.text(this, teacher, 18, false, Ui.TEXT));
        Ui.gap(p, 8);
        Ui.section(p, Ui.text(this, day + " · " + time, 20, true, Ui.TEAL));
        Ui.section(p, Ui.text(this, "Auditoriu: " + room, 16, false, Ui.MUTED));
        Ui.gap(p, 24);
        Button edit = Ui.button(this, "Editează lecția");
        Ui.addButton(p, edit);
        Button del = Ui.button(this, "Șterge lecția");
        del.setBackground(Ui.round(Ui.RED, Ui.dp(this, 12), Ui.RED));
        del.setTextColor(Ui.BG);
        Ui.addButton(p, del);
        Button back = Ui.button(this, "Înapoi la orar");
        back.setBackground(Ui.round(Ui.SURFACE, Ui.dp(this, 12), Ui.BORDER));
        back.setTextColor(Ui.TEXT);
        Ui.addButton(p, back);
        setContentView(Ui.scroll(this, p));
        edit.setOnClickListener(v -> {
            Intent i = new Intent(this, LessonFormActivity.class);
            i.putExtra("lesson_id", id);
            startActivity(i);
        });
        del.setOnClickListener(v -> Ui.alert(this, "Șterge lecția?", "Lecția «" + subject + "» va fi eliminată din orar.", () -> {
            db.deleteLesson(id);
            Ui.toast(this, "Lecția a fost ștearsă");
            finish();
        }));
        back.setOnClickListener(v -> finish());
    }
}
