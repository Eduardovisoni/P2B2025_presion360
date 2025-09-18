package com.example.presion360;

import android.app.Activity; // Importado para Activity.RESULT_OK
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

// import androidx.annotation.Nullable; // Ya no es necesario
import androidx.activity.result.ActivityResultLauncher; // Importado para ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts; // Importado para ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    // private static final int RC_SIGN_IN = 9001; // Ya no es necesario con ActivityResultLauncher

    private GoogleSignInClient mGoogleSignInClient;
    // private SignInButton signInButton; // Convertido a variable local en onCreate
    private ProgressBar progressBar;

    // Declaración del ActivityResultLauncher
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // signInButton ahora es una variable local
        SignInButton signInButton = findViewById(R.id.signInButton);
        progressBar = findViewById(R.id.progressBar);

        // Inicialización del ActivityResultLauncher
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                        handleSignInResult(task);
                    } else {
                        // Opcional: Manejar cancelación o si el resultado no es OK
                        Log.w(TAG, "Inicio de sesión cancelado o fallido. Código de resultado: " + result.getResultCode());
                        // Toast.makeText(MainActivity.this, "Inicio de sesión cancelado.", Toast.LENGTH_SHORT).show();
                    }
                });

        // Configure Google Sign-In to request ID token
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // Solicita el ID Token
                .requestEmail() // Solicitamos el email del usuario
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        if (signInButton != null) {
            // Uso de Lambda para el OnClickListener
            signInButton.setOnClickListener(v -> signIn());
        } else {
            Log.e(TAG, "El SignInButton no fue encontrado. Verifica el ID 'signInButton' en tu activity_main.xml.");
            Toast.makeText(this, "Error: Botón de inicio de sesión no encontrado.", Toast.LENGTH_LONG).show();
        }
    }

    private void signIn() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        // Usar el launcher para iniciar el intent
        googleSignInLauncher.launch(signInIntent);
    }

    // El método onActivityResult ya no es necesario y ha sido eliminado.

    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            Log.d(TAG, "signInResult:success id=" + account.getId() + ", email=" + account.getEmail());
            // String idToken = account.getIdToken(); // Aquí puedes obtener el ID Token si lo necesitas para Firebase Auth
            // TODO: Enviar idToken a Firebase para autenticar
            Toast.makeText(this, "Inicio de sesión exitoso: " + account.getEmail(), Toast.LENGTH_SHORT).show();
            
            navigateToRegisterActivity();

        } catch (ApiException e) {
            Log.w(TAG, "signInResult:failed code=" + e.getStatusCode() + ", message=" + e.getMessage());
            // Asegurarse de que el progressBar se oculte también en caso de error si aún no se ha hecho
            if (progressBar != null && progressBar.getVisibility() == View.VISIBLE) {
                progressBar.setVisibility(View.GONE);
            }
            Toast.makeText(this, "Error al iniciar sesión. Código: " + e.getStatusCode(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            Log.d(TAG, "Usuario ya autenticado: " + account.getEmail());
             // String idToken = account.getIdToken(); // También disponible aquí si es necesario
            // TODO: Verificar si el perfil está completo antes de decidir a dónde navegar.
            Toast.makeText(this, "Usuario ya autenticado: " + account.getEmail() + ". Completando perfil...", Toast.LENGTH_LONG).show();
            navigateToRegisterActivity();
        }
    }

    private void navigateToRegisterActivity() {
        Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
        startActivity(intent);
        // finish(); // Considera finalizar MainActivity para que el usuario no vuelva aquí con "atrás" desde RegisterActivity
    }
}
