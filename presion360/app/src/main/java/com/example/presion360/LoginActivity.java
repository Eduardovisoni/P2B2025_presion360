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
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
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

            SharedPreferences loginStatusPrefs = getSharedPreferences("UserLoginStatus", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = loginStatusPrefs.edit();
            editor.putBoolean(IS_LOGGED_IN_KEY, true);
            editor.apply(); 
            Log.d(TAG, "IS_LOGGED_IN_KEY guardado como true.");

            SessionManager.getInstance(getApplicationContext()).saveCurrentUserEmail(email);
            Log.d(TAG, "Email guardado usando SessionManager: " + email);

            String savedEmailCheck1 = SessionManager.getInstance(getApplicationContext()).getCurrentUserEmail();
            Log.d(TAG, "VERIFICACIÓN 1: Email leído desde SessionManager (misma instancia posible): '" + savedEmailCheck1 + "'");

            // --- INICIO DE PRUEBA DE DIAGNÓSTICO ADICIONAL (AHORA COMENTADO) ---
            Log.d(TAG, "--- Iniciando prueba de diagnóstico de SharedPreferences y SessionManager (BLOQUE COMENTADO)---");
            SharedPreferences directPrefsTest = getApplicationContext().getSharedPreferences("Presion360UserSession", Context.MODE_PRIVATE);
            String directEmailReadTest = directPrefsTest.getString("userEmail", "FALLBACK_DIRECT_READ_LOGIN");
            // Log.d(TAG, "DIAGNÓSTICO: Email leído DIRECTAMENTE de SharedPreferences ANTES de resetear SessionManager.instance: '" + directEmailReadTest + "'");

            // Forzar la recreación de la instancia de SessionManager
            // ESTO ES SOLO PARA PROPÓSITOS DE DIAGNÓSTICO, NO HACER EN PRODUCCIÓN HABITUALMENTE
            // com.example.presion360.SessionManager.instance = null; // LÍNEA PROBLEMÁTICA COMENTADA
            // Log.d(TAG, "DIAGNÓSTICO: SessionManager.instance reseteado a null (LÍNEA COMENTADA).");

            // SessionManager newSessionManagerInstance = SessionManager.getInstance(getApplicationContext());
            // String savedEmailCheck2 = newSessionManagerInstance.getCurrentUserEmail();
            // Log.d(TAG, "VERIFICACIÓN 2 (DIAGNÓSTICO): Email leído desde NUEVA instancia de SessionManager (BLOQUE COMENTADO): '" + savedEmailCheck2 + "'");
            
            // if (!email.equals(savedEmailCheck1) || !email.equals(savedEmailCheck2) || !email.equals(directEmailReadTest)) {
            //    Log.e(TAG, "¡¡¡ALERTA DE DIAGNÓSTICO!!! El email no se está leyendo consistentemente DENTRO de LoginActivity después de guardarlo.");
            //    Log.e(TAG, String.format("Original: %s, Check1 (SM): %s, CheckDirect: %s, Check2 (New SM): %s", email, savedEmailCheck1, directEmailReadTest, savedEmailCheck2));
            // }
            // Log.d(TAG, "--- Fin de prueba de diagnóstico --- Intentando navegar a MainNavigationActivity...");
            // --- FIN DE PRUEBA DE DIAGNÓSTICO ADICIONAL ---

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
