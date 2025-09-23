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

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Database Info
    private static final String DATABASE_NAME = "presion360.db";
    private static final int DATABASE_VERSION = 1; // Incrementar si cambias el esquema

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PROFILES = "profiles";

    // Users Table Columns
    public static final String COLUMN_USER_ID = "_id"; // Standard convention for primary key
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD_HASH = "password_hash"; // Storing hash, not plain text

    // Profiles Table Columns
    public static final String COLUMN_PROFILE_ID = "_id"; // Standard convention for primary key
    public static final String COLUMN_PROFILE_USER_EMAIL_FK = "user_email"; // Foreign key to users table email
    public static final String COLUMN_PROFILE_NOMBRE_COMPLETO = "nombre_completo";
    public static final String COLUMN_PROFILE_EDAD = "edad";
    public static final String COLUMN_PROFILE_SEXO = "sexo";
    public static final String COLUMN_PROFILE_PESO_KG = "peso_kg";
    public static final String COLUMN_PROFILE_ALTURA_CM = "altura_cm";
    public static final String COLUMN_PROFILE_CONDICION_MEDICA = "condicion_medica";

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


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database tables...");
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PROFILES);
        Log.d(TAG, "Database tables created.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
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
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            Log.e(TAG, "Error inserting user. Email '" + email + "' might already exist or other constraint violation.", e);
        } catch (Exception e) {
            Log.e(TAG, "Generic error inserting user.", e);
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
            if (cursor != null) {
                cursor.close();
            }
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
                } else {
                    Log.e(TAG, "Password hash column not found in users table.");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking user credentials", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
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
        boolean profileExists = false;
        Cursor cursor = null;

        try {
            String query = "SELECT " + COLUMN_PROFILE_ID + " FROM " + TABLE_PROFILES + " WHERE " + COLUMN_PROFILE_USER_EMAIL_FK + " = ?";
            cursor = db.rawQuery(query, new String[]{userEmail});
            if (cursor != null && cursor.moveToFirst()) {
                profileExists = true;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking if profile exists for update", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        try {
            if (profileExists) {
                result = db.update(TABLE_PROFILES, values, COLUMN_PROFILE_USER_EMAIL_FK + " = ?", new String[]{userEmail});
                Log.d(TAG, "Profile updated for user: " + userEmail + ", rows affected: " + result);
                if (result >= 0) result = 1; // Treat 0 rows affected (no change) also as success for update
                else result = -1;
            } else {
                result = db.insertOrThrow(TABLE_PROFILES, null, values);
                Log.d(TAG, "New profile inserted for user: " + userEmail + ", new row ID: " + result);
            }
        } catch (android.database.sqlite.SQLiteConstraintException e) {
             Log.e(TAG, "Error saving profile. Email FK '" + userEmail + "' might already exist in users table or other constraint.", e);
            result = -1;
        } catch (Exception e) {
            Log.e(TAG, "Generic error saving profile data for user: " + userEmail, e);
            result = -1;
        } finally {
            db.close(); 
        }
        return result != -1;
    }

    // Nuevo método para obtener el perfil de usuario por email
    public Cursor getUserProfileByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PROFILES
                + " WHERE " + COLUMN_PROFILE_USER_EMAIL_FK + " = ?";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{email});
            // La base de datos y el cursor deben ser manejados por quien llama al método.
            // No cierres la db ni el cursor aquí si lo vas a devolver.
        } catch (Exception e) {
            Log.e(TAG, "Error fetching user profile by email: " + email, e);
            // Si hay una excepción, el cursor podría ser null o inválido.
            // El llamador debe manejar un cursor null.
            if (cursor != null) {
                cursor.close(); // Cierra el cursor si se abrió pero hubo un error antes de devolverlo
                cursor = null;  // Asegúrate de devolver null en caso de error
            }
            // No es necesario cerrar la db aquí, SQLiteOpenHelper lo maneja,
            // o el llamador si se le pasa la responsabilidad.
        }        
        return cursor; // Devuelve el cursor (o null si hubo error)
    }
}
