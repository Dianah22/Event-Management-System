package com.example.macambule2333603;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventManager.db";
    private static final int DATABASE_VERSION = 26; // Incremented for missing methods

    // Table: Users
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_SURNAME = "surname";
    public static final String COL_GENDER = "gender";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_ROLE = "role";
    public static final String COL_STUDENT_ID = "student_id";

    // Table: Events
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_NAME = "name";
    public static final String COL_EVENT_DATE = "date";
    public static final String COL_EVENT_LOCATION = "location";
    public static final String COL_EVENT_DESCRIPTION = "description";
    public static final String COL_EVENT_VIDEO = "video_name";
    public static final String COL_EVENT_IMAGE = "image_name";

    // Table: Registrations
    public static final String TABLE_REGISTRATIONS = "registrations";
    public static final String COL_REG_ID = "id";
    public static final String COL_REG_USER_ID = "user_id";
    public static final String COL_REG_EVENT_ID = "event_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST_NAME + " TEXT, " +
                COL_SURNAME + " TEXT, " +
                COL_GENDER + " TEXT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT, " +
                COL_ROLE + " TEXT, " +
                COL_STUDENT_ID + " TEXT)";

        String createEventsTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EVENT_NAME + " TEXT, " +
                COL_EVENT_DATE + " TEXT, " +
                COL_EVENT_LOCATION + " TEXT, " +
                COL_EVENT_DESCRIPTION + " TEXT, " +
                COL_EVENT_VIDEO + " TEXT, " +
                COL_EVENT_IMAGE + " TEXT)";

        String createRegistrationsTable = "CREATE TABLE " + TABLE_REGISTRATIONS + " (" +
                COL_REG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_REG_USER_ID + " INTEGER, " +
                COL_REG_EVENT_ID + " INTEGER, " +
                "FOREIGN KEY(" + COL_REG_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), " +
                "FOREIGN KEY(" + COL_REG_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COL_EVENT_ID + "))";

        db.execSQL(createUsersTable);
        db.execSQL(createEventsTable);
        db.execSQL(createRegistrationsTable);

        // Seed Users
        db.execSQL("INSERT INTO " + TABLE_USERS + " (first_name, surname, gender, email, password, role) VALUES ('Admin', 'User', 'Female', 'admin@botho.ac.bw', 'admin123', 'Administrator')");
        db.execSQL("INSERT INTO " + TABLE_USERS + " (first_name, surname, gender, email, password, role, student_id) VALUES ('John', 'Doe', 'Male', 'john@botho.ac.bw', 'student123', 'Student', '2333603')");

        // Seed Events
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Cultural Event (Passed)', '10/05/2026', 'Botho Hall', 'vid4', 'culture')");
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Pageantry Event (Passed)', '12/05/2026', 'Main Stage', 'vid2', 'pageant')");
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Carnival Event (Passed)', '15/05/2026', 'Sports Ground', 'vid5', 'carnival')");
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Inauguration Event (Future)', '18/05/2027', 'Auditorium', 'vid3', 'inauguration')");
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Prayer Event (Future)', '20/05/2027', 'Chapel', 'vid1', 'prayer')");
        db.execSQL("INSERT INTO " + TABLE_EVENTS + " (name, date, location, video_name, image_name) VALUES ('Basketball Event (Future)', '22/05/2027', 'Indoor Court', 'vid6', 'basketball')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REGISTRATIONS);
        onCreate(db);
    }

    public long registerUser(String fName, String sName, String gender, String email, String pass, String role, String sId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FIRST_NAME, fName);
        cv.put(COL_SURNAME, sName);
        cv.put(COL_GENDER, gender);
        cv.put(COL_EMAIL, email);
        cv.put(COL_PASSWORD, pass);
        cv.put(COL_ROLE, role);
        cv.put(COL_STUDENT_ID, sId);
        return db.insert(TABLE_USERS, null, cv);
    }

    public Cursor loginUser(String email, String pass, String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, null, COL_EMAIL + "=? AND " + COL_PASSWORD + "=? AND " + COL_ROLE + "=?", new String[]{email, pass, role}, null, null, null);
    }

    public Cursor getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, null, COL_USER_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
    }

    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, null, COL_ROLE + "=?", new String[]{"Student"}, null, null, null);
    }

    public boolean updateProfile(int id, String fName, String sName, String gender, String email, String sId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FIRST_NAME, fName);
        cv.put(COL_SURNAME, sName);
        cv.put(COL_GENDER, gender);
        cv.put(COL_EMAIL, email);
        cv.put(COL_STUDENT_ID, sId);
        return db.update(TABLE_USERS, cv, COL_USER_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_REGISTRATIONS, COL_REG_USER_ID + "=?", new String[]{String.valueOf(id)});
        return db.delete(TABLE_USERS, COL_USER_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public long insertEvent(String name, String date, String location, String description, String videoName, String imageName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_EVENT_NAME, name);
        cv.put(COL_EVENT_DATE, date);
        cv.put(COL_EVENT_LOCATION, location);
        cv.put(COL_EVENT_DESCRIPTION, description);
        cv.put(COL_EVENT_VIDEO, videoName);
        cv.put(COL_EVENT_IMAGE, imageName);
        return db.insert(TABLE_EVENTS, null, cv);
    }

    public Cursor getAllEvents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EVENTS, null);
    }

    public Cursor searchEvents(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_NAME + " LIKE ?", new String[]{"%" + query + "%"});
    }

    public Cursor getEventById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_EVENTS, null, COL_EVENT_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
    }

    public boolean updateEvent(int id, String name, String date, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_EVENT_NAME, name);
        cv.put(COL_EVENT_DATE, date);
        cv.put(COL_EVENT_LOCATION, location);
        return db.update(TABLE_EVENTS, cv, COL_EVENT_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteEvent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public long registerForEvent(int userId, String eventName) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, new String[]{COL_EVENT_ID}, COL_EVENT_NAME + "=?", new String[]{eventName}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int eventId = cursor.getInt(0);
            cursor.close();
            Cursor checkCursor = db.query(TABLE_REGISTRATIONS, null, COL_REG_USER_ID + "=? AND " + COL_REG_EVENT_ID + "=?", 
                    new String[]{String.valueOf(userId), String.valueOf(eventId)}, null, null, null);
            int count = checkCursor.getCount();
            checkCursor.close();
            if (count > 0) return -2;
            ContentValues cv = new ContentValues();
            cv.put(COL_REG_USER_ID, userId);
            cv.put(COL_REG_EVENT_ID, eventId);
            return db.insert(TABLE_REGISTRATIONS, null, cv);
        }
        return -1;
    }

    public Cursor getRegisteredEvents(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.* FROM " + TABLE_EVENTS + " e INNER JOIN " + TABLE_REGISTRATIONS + " r ON e." + COL_EVENT_ID + " = r." + COL_REG_EVENT_ID + " WHERE r." + COL_REG_USER_ID + " = ?";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }

    public boolean withdrawFromEvent(int userId, int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_REGISTRATIONS, COL_REG_USER_ID + "=? AND " + COL_REG_EVENT_ID + "=?", new String[]{String.valueOf(userId), String.valueOf(eventId)}) > 0;
    }
}
