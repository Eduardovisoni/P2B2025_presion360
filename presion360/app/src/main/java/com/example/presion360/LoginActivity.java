package com.example.presion360;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    // Ya no se usa IS_LOGGED_IN_KEY directamente aquí, se usarán las de RegisterActivity
    // public static final String IS_LOGGED_IN_KEY = "IsUserLoggedIn"; 

    private EditText editTextEmailLogin, editTextPasswordLogin;
    private TextInputLayout textFieldEmailLogin, textFieldPasswordLogin;
    private Button buttonLogin;
    private TextView textViewGoToRegister;
    private CheckBox checkBoxRememberMe; // Añadido para "Recordarme"
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        dbHelper = new DatabaseHelper(this);

        textFieldEmailLogin = findViewById(R.id.textFieldEmailLogin);
        editTextEmailLogin = findViewById(R.id.editTextEmailLogin);
        textFieldPasswordLogin = findViewById(R.id.textFieldPasswordLogin);
        editTextPasswordLogin = findViewById(R.id.editTextPasswordLogin);
        buttonLogin = findViewById(R.id.buttonLogin);
        textViewGoToRegister = findViewById(R.id.textViewGoToRegister);
        checkBoxRememberMe = findViewById(R.id.checkBoxRememberMe); // Referencia al CheckBox

        buttonLogin.setOnClickListener(v -> intentarAcceso());
        textViewGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
        });
    }

    private void intentarAcceso() {
        textFieldEmailLogin.setError(null);
        textFieldPasswordLogin.setError(null);
        String email = editTextEmailLogin.getText().toString().trim();
        String password = editTextPasswordLogin.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            textFieldEmailLogin.setError(TextUtils.isEmpty(email) ? "El correo es obligatorio." : "Correo inválido.");
            editTextEmailLogin.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            textFieldPasswordLogin.setError("La contraseña es obligatoria.");
            editTextPasswordLogin.requestFocus();
            return;
        }

        Log.d(TAG, "Intentando acceso con email: " + email);
        if (dbHelper.checkUserCredentials(email, password)) {
            Log.d(TAG, "Credenciales válidas para: " + email);

            // Guardar el email en SessionManager (como ya se hacía)
            SessionManager.getInstance(getApplicationContext()).saveCurrentUserEmail(email);
            Log.d(TAG, "Email guardado usando SessionManager: " + email);

            // Usar SharedPreferences consistentes con RegisterActivity
            SharedPreferences sharedPreferences = getSharedPreferences(RegisterActivity.SESSION_PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(RegisterActivity.KEY_IS_LOGGED_IN, true);
            
            if (checkBoxRememberMe.isChecked()) {
                editor.putBoolean(RegisterActivity.KEY_SHOULD_REMEMBER_ME, true);
                Log.d(TAG, RegisterActivity.KEY_SHOULD_REMEMBER_ME + " guardado como true.");
            } else {
                editor.putBoolean(RegisterActivity.KEY_SHOULD_REMEMBER_ME, false);
                Log.d(TAG, RegisterActivity.KEY_SHOULD_REMEMBER_ME + " guardado como false.");
            }
            editor.apply(); 
            Log.d(TAG, RegisterActivity.KEY_IS_LOGGED_IN + " guardado como true en " + RegisterActivity.SESSION_PREFS_NAME);

            Toast.makeText(this, "Acceso concedido. ¡Bienvenido/a!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(LoginActivity.this, MainNavigationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Correo o contraseña incorrectos.", Toast.LENGTH_LONG).show();
            editTextPasswordLogin.setText("");
            editTextPasswordLogin.requestFocus();
            Log.w(TAG, "Intento de acceso fallido para: " + email);
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
