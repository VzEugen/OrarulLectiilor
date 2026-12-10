package md.varzari.orarlectiilor;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class Db extends SQLiteOpenHelper {
    public Db(Context context) {
        super(context, "orar_lectii.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE lessons(id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT NOT NULL, teacher TEXT NOT NULL, room TEXT NOT NULL, day TEXT NOT NULL, start_time TEXT NOT NULL)");
        db.execSQL("INSERT INTO lessons(subject,teacher,room,day,start_time) VALUES" +
                "('Programarea Java','Popescu Ana','204','Luni','08:30')," +
                "('Baze de date','Rusu Mihai','105','Luni','10:15')," +
                "('Dezvoltarea aplicațiilor mobile','Ionescu Elena','Lab 3','Marți','12:00')," +
                "('Matematică discretă','Ceban Victor','301','Miercuri','09:00')," +
                "('Rețele de calculatoare','Munteanu Irina','Lab 2','Joi','14:30')," +
                "('Securitatea informației','Balan Sergiu','210','Vineri','11:00')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public Cursor lessons(String query, String day) {
        StringBuilder sql = new StringBuilder("SELECT id,subject,teacher,room,day,start_time FROM lessons WHERE 1=1");
        java.util.ArrayList<String> args = new java.util.ArrayList<>();
        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (subject LIKE ? OR teacher LIKE ? OR room LIKE ?)");
            String q = "%" + query.trim() + "%";
            args.add(q);
            args.add(q);
            args.add(q);
        }
        if (day != null && !day.equals("Toate zilele")) {
            sql.append(" AND day=?");
            args.add(day);
        }
        sql.append(" ORDER BY CASE day WHEN 'Luni' THEN 1 WHEN 'Marți' THEN 2 WHEN 'Miercuri' THEN 3 WHEN 'Joi' THEN 4 WHEN 'Vineri' THEN 5 WHEN 'Sâmbătă' THEN 6 ELSE 7 END, start_time");
        return getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
    }

    public Cursor lesson(int id) {
        return getReadableDatabase().rawQuery("SELECT id,subject,teacher,room,day,start_time FROM lessons WHERE id=?", new String[]{String.valueOf(id)});
    }

    public long saveLesson(int id, String subject, String teacher, String room, String day, String time) {
        ContentValues v = new ContentValues();
        v.put("subject", subject);
        v.put("teacher", teacher);
        v.put("room", room);
        v.put("day", day);
        v.put("start_time", time);
        SQLiteDatabase db = getWritableDatabase();
        return id < 0 ? db.insertOrThrow("lessons", null, v) : db.update("lessons", v, "id=?", new String[]{String.valueOf(id)});
    }

    public boolean deleteLesson(int id) {
        return getWritableDatabase().delete("lessons", "id=?", new String[]{String.valueOf(id)}) > 0;
    }
}
