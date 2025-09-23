package com.example.presion360;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log; // Asegúrate de que esta importación esté presente

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity"; // Usaremos este TAG para los logs

    public static final String IS_LOGGED_IN_KEY = "IsUserLoggedIn";

    private EditText editTextEmailLogin, editTextPasswordLogin;
    private TextInputLayout textFieldEmailLogin, textFieldPasswordLogin;
    private Button buttonLogin;
    private TextView textViewGoToRegister;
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

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intentarAcceso();
            }
        });

        textViewGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    private void intentarAcceso() {
        textFieldEmailLogin.setError(null);
        textFieldPasswordLogin.setError(null);

        String email = editTextEmailLogin.getText().toString().trim();
        String password = editTextPasswordLogin.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            textFieldEmailLogin.setError("El correo electrónico es obligatorio.");
            editTextEmailLogin.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            textFieldEmailLogin.setError("Ingrese un correo electrónico válido.");
            editTextEmailLogin.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            textFieldPasswordLogin.setError("La contraseña es obligatoria.");
            editTextPasswordLogin.requestFocus();
            return;
        }

        Log.d(TAG, "Intentando acceso con email: " + email); // Log del intento
        if (dbHelper.checkUserCredentials(email, password)) {
            Log.d(TAG, "Credenciales válidas para: " + email); // Log de credenciales válidas

            SharedPreferences sharedPreferences = getSharedPreferences(AppPreferences.PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(IS_LOGGED_IN_KEY, true);

            Log.d(TAG, "Guardando en SharedPreferences: PREFS_NAME=" + AppPreferences.PREFS_NAME + ", KEY_USER_EMAIL=" + AppPreferences.KEY_USER_EMAIL + ", Valor Email=" + email);
            editor.putString(AppPreferences.KEY_USER_EMAIL, email);
            editor.apply();

            // Verificar si se guardó correctamente (opcional pero útil para depurar)
            String savedEmail = sharedPreferences.getString(AppPreferences.KEY_USER_EMAIL, null);
            if (savedEmail != null && savedEmail.equals(email)) {
                Log.d(TAG, "Email guardado y verificado en SharedPreferences: " + savedEmail);
            } else {
                Log.e(TAG, "Error: Email NO guardado o NO coincide en SharedPreferences. Guardado: " + savedEmail + ", Esperado: " + email);
            }

            Toast.makeText(this, "Acceso concedido. ¡Bienvenido/a de nuevo!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(LoginActivity.this, MainNavigationActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Correo electrónico o contraseña incorrectos. Por favor, verifique sus datos.", Toast.LENGTH_LONG).show();
            editTextPasswordLogin.setText("");
            editTextPasswordLogin.requestFocus();
            Log.w(TAG, "Intento de acceso fallido para el correo: " + email);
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
