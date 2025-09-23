package com.example.presion360;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Database Info
    private static final String DATABASE_NAME = "presion360.db";
    private static final int DATABASE_VERSION = 2; // Incrementado por nuevas tablas de chat

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PROFILES = "profiles";
    public static final String TABLE_CHAT_SESSIONS = "chat_sessions"; // Nueva tabla
    public static final String TABLE_CHAT_MESSAGES = "chat_messages"; // Nueva tabla

    // Users Table Columns
    public static final String COLUMN_USER_ID = "_id";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD_HASH = "password_hash";

    // Profiles Table Columns
    public static final String COLUMN_PROFILE_ID = "_id";
    public static final String COLUMN_PROFILE_USER_EMAIL_FK = "user_email";
    public static final String COLUMN_PROFILE_NOMBRE_COMPLETO = "nombre_completo";
    public static final String COLUMN_PROFILE_EDAD = "edad";
    public static final String COLUMN_PROFILE_SEXO = "sexo";
    public static final String COLUMN_PROFILE_PESO_KG = "peso_kg";
    public static final String COLUMN_PROFILE_ALTURA_CM = "altura_cm";
    public static final String COLUMN_PROFILE_CONDICION_MEDICA = "condicion_medica";

    // Chat Sessions Table Columns (NUEVO)
    public static final String COLUMN_CHAT_SESSION_ID = "_id";
    public static final String COLUMN_CHAT_SESSION_USER_EMAIL_FK = "user_email"; // FK a users.email
    public static final String COLUMN_CHAT_SESSION_START_TIMESTAMP = "start_timestamp";
    public static final String COLUMN_CHAT_SESSION_PREVIEW = "preview_text"; // Primera pregunta o resumen

    // Chat Messages Table Columns (NUEVO)
    public static final String COLUMN_CHAT_MESSAGE_ID = "_id";
    public static final String COLUMN_CHAT_MESSAGE_SESSION_ID_FK = "session_id"; // FK a chat_sessions._id
    public static final String COLUMN_CHAT_MESSAGE_TEXT = "message_text";
    public static final String COLUMN_CHAT_MESSAGE_IS_USER = "is_user_message"; // 1 para usuario, 0 para bot
    public static final String COLUMN_CHAT_MESSAGE_TIMESTAMP = "message_timestamp";

    // Create Table Users Statement
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL,"
            + COLUMN_USER_PASSWORD_HASH + " TEXT NOT NULL"
            + ")";

    // Create Table Profiles Statement
    private static final String CREATE_TABLE_PROFILES = "CREATE TABLE " + TABLE_PROFILES + "("
            + COLUMN_PROFILE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_PROFILE_USER_EMAIL_FK + " TEXT NOT NULL UNIQUE,"
            + COLUMN_PROFILE_NOMBRE_COMPLETO + " TEXT,"
            + COLUMN_PROFILE_EDAD + " INTEGER,"
            + COLUMN_PROFILE_SEXO + " TEXT,"
            + COLUMN_PROFILE_PESO_KG + " REAL,"
            + COLUMN_PROFILE_ALTURA_CM + " INTEGER,"
            + COLUMN_PROFILE_CONDICION_MEDICA + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_PROFILE_USER_EMAIL_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_EMAIL + ")"
            + ")";

    // Create Table Chat Sessions Statement (NUEVO)
    private static final String CREATE_TABLE_CHAT_SESSIONS = "CREATE TABLE " + TABLE_CHAT_SESSIONS + "("
            + COLUMN_CHAT_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_CHAT_SESSION_USER_EMAIL_FK + " TEXT NOT NULL,"
            + COLUMN_CHAT_SESSION_START_TIMESTAMP + " INTEGER NOT NULL,"
            + COLUMN_CHAT_SESSION_PREVIEW + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_CHAT_SESSION_USER_EMAIL_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_EMAIL + ")"
            + ")";

    // Create Table Chat Messages Statement (NUEVO)
    private static final String CREATE_TABLE_CHAT_MESSAGES = "CREATE TABLE " + TABLE_CHAT_MESSAGES + "("
            + COLUMN_CHAT_MESSAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_CHAT_MESSAGE_SESSION_ID_FK + " INTEGER NOT NULL,"
            + COLUMN_CHAT_MESSAGE_TEXT + " TEXT NOT NULL,"
            + COLUMN_CHAT_MESSAGE_IS_USER + " INTEGER NOT NULL,"
            + COLUMN_CHAT_MESSAGE_TIMESTAMP + " INTEGER NOT NULL,"
            + "FOREIGN KEY(" + COLUMN_CHAT_MESSAGE_SESSION_ID_FK + ") REFERENCES " + TABLE_CHAT_SESSIONS + "(" + COLUMN_CHAT_SESSION_ID + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database tables...");
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PROFILES);
        db.execSQL(CREATE_TABLE_CHAT_SESSIONS); // Crear nueva tabla
        db.execSQL(CREATE_TABLE_CHAT_MESSAGES); // Crear nueva tabla
        Log.d(TAG, "Database tables created.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        // Si actualizas, aquí deberías manejar la migración de datos si es necesario.
        // Por simplicidad, aquí solo se eliminan y recrean.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHAT_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHAT_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private String simpleHash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return text;
        }
    }

    public boolean addUser(String email, String password) {
        if (checkUserExists(email)) {
            Log.w(TAG, "addUser: User with email " + email + " already exists.");
            return false;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD_HASH, simpleHash(password));
        long result = -1;
        try {
            result = db.insertOrThrow(TABLE_USERS, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting user.", e);
        } finally {
            db.close();
        }
        return result != -1;
    }

    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;
        try {
            String query = "SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_EMAIL + " = ?";
            cursor = db.rawQuery(query, new String[]{email});
            if (cursor != null && cursor.moveToFirst()) {
                exists = true;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking if user exists", e);
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return exists;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean isValid = false;
        try {
            String query = "SELECT " + COLUMN_USER_PASSWORD_HASH + " FROM " + TABLE_USERS + " WHERE " + COLUMN_USER_EMAIL + " = ?";
            cursor = db.rawQuery(query, new String[]{email});
            if (cursor != null && cursor.moveToFirst()) {
                int passwordHashColumnIndex = cursor.getColumnIndex(COLUMN_USER_PASSWORD_HASH);
                if(passwordHashColumnIndex != -1) {
                    String storedPasswordHash = cursor.getString(passwordHashColumnIndex);
                    if (simpleHash(password).equals(storedPasswordHash)) {
                        isValid = true;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking user credentials", e);
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return isValid;
    }

    public boolean addOrUpdateProfile(String userEmail, String nombreCompleto, int edad, String sexo, double pesoKg, int alturaCm, String condicionMedica) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PROFILE_USER_EMAIL_FK, userEmail);
        values.put(COLUMN_PROFILE_NOMBRE_COMPLETO, nombreCompleto);
        values.put(COLUMN_PROFILE_EDAD, edad);
        values.put(COLUMN_PROFILE_SEXO, sexo);
        values.put(COLUMN_PROFILE_PESO_KG, pesoKg);
        values.put(COLUMN_PROFILE_ALTURA_CM, alturaCm);
        values.put(COLUMN_PROFILE_CONDICION_MEDICA, condicionMedica);
        long result = -1;
        // ... (resto del método sin cambios, solo para brevedad)
        Cursor cursor = null;
        boolean profileExists = false;
        try {
            String query = "SELECT " + COLUMN_PROFILE_ID + " FROM " + TABLE_PROFILES + " WHERE " + COLUMN_PROFILE_USER_EMAIL_FK + " = ?";
            cursor = db.rawQuery(query, new String[]{userEmail});
            if (cursor != null && cursor.moveToFirst()) profileExists = true;
        } catch (Exception e) { Log.e(TAG, "Error checking profile for addOrUpdate", e); } finally { if (cursor != null) cursor.close(); }

        try {
            if (profileExists) {
                result = db.update(TABLE_PROFILES, values, COLUMN_PROFILE_USER_EMAIL_FK + " = ?", new String[]{userEmail});
            } else {
                result = db.insertOrThrow(TABLE_PROFILES, null, values);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in addOrUpdateProfile", e);
            result = -1;
        } finally {
            db.close();
        }
        return result != -1;
    }

    public Cursor getUserProfileByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PROFILES
                + " WHERE " + COLUMN_PROFILE_USER_EMAIL_FK + " = ?";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{email});
        } catch (Exception e) {
            Log.e(TAG, "Error fetching user profile by email: " + email, e);
            if (cursor != null) { cursor.close(); cursor = null; }
        }
        return cursor;
    }

    // --- Métodos para Chat History (NUEVO) ---

    public long startNewChatSession(String userEmail, String firstMessagePreview) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CHAT_SESSION_USER_EMAIL_FK, userEmail);
        values.put(COLUMN_CHAT_SESSION_START_TIMESTAMP, System.currentTimeMillis());
        values.put(COLUMN_CHAT_SESSION_PREVIEW, firstMessagePreview);
        long sessionId = -1;
        try {
            sessionId = db.insertOrThrow(TABLE_CHAT_SESSIONS, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error starting new chat session for user: " + userEmail, e);
        } finally {
            db.close();
        }
        return sessionId;
    }

    public boolean addChatMessageToSession(long sessionId, String messageText, boolean isUserMessage, long timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CHAT_MESSAGE_SESSION_ID_FK, sessionId);
        values.put(COLUMN_CHAT_MESSAGE_TEXT, messageText);
        values.put(COLUMN_CHAT_MESSAGE_IS_USER, isUserMessage ? 1 : 0);
        values.put(COLUMN_CHAT_MESSAGE_TIMESTAMP, timestamp);
        long messageId = -1;
        try {
            messageId = db.insertOrThrow(TABLE_CHAT_MESSAGES, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error adding chat message to session: " + sessionId, e);
        } finally {
            db.close();
        }
        return messageId != -1;
    }

    public List<ChatSessionSummary> getChatSessionsForUser(String userEmail) {
        List<ChatSessionSummary> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT " + COLUMN_CHAT_SESSION_ID + ", "
                    + COLUMN_CHAT_SESSION_PREVIEW + ", "
                    + COLUMN_CHAT_SESSION_START_TIMESTAMP
                    + " FROM " + TABLE_CHAT_SESSIONS
                    + " WHERE " + COLUMN_CHAT_SESSION_USER_EMAIL_FK + " = ?"
                    + " ORDER BY " + COLUMN_CHAT_SESSION_START_TIMESTAMP + " DESC";
            cursor = db.rawQuery(query, new String[]{userEmail});

            if (cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CHAT_SESSION_ID));
                    String preview = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHAT_SESSION_PREVIEW));
                    long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CHAT_SESSION_START_TIMESTAMP));
                    sessions.add(new ChatSessionSummary(id, preview, timestamp));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting chat sessions for user: " + userEmail, e);
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return sessions;
    }

    public List<ChatMessage> getMessagesForSession(long sessionId) {
        List<ChatMessage> messages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT " + COLUMN_CHAT_MESSAGE_TEXT + ", "
                    + COLUMN_CHAT_MESSAGE_IS_USER + ", "
                    + COLUMN_CHAT_MESSAGE_TIMESTAMP
                    + " FROM " + TABLE_CHAT_MESSAGES
                    + " WHERE " + COLUMN_CHAT_MESSAGE_SESSION_ID_FK + " = ?"
                    + " ORDER BY " + COLUMN_CHAT_MESSAGE_TIMESTAMP + " ASC";
            cursor = db.rawQuery(query, new String[]{String.valueOf(sessionId)});

            if (cursor.moveToFirst()) {
                do {
                    String text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHAT_MESSAGE_TEXT));
                    boolean isUser = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHAT_MESSAGE_IS_USER)) == 1;
                    long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CHAT_MESSAGE_TIMESTAMP));
                    // El constructor de ChatMessage que tenemos toma (String message, boolean isUserMessage)
                    // y calcula el timestamp internamente. Para recrear desde DB, necesitamos un constructor diferente
                    // o un setter para el timestamp. Por ahora, crearé uno con el timestamp de DB.
                    messages.add(new ChatMessage(text, isUser, timestamp)); // Necesita nuevo constructor o setter
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting messages for session: " + sessionId, e);
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return messages;
    }
}
