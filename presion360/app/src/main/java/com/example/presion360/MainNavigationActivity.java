package com.example.presion360;

import android.content.Context;
import android.content.SharedPreferences;
// import android.content.Intent; // No se necesita para la lógica de NAVIGATE_TO_CHAT_AI
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainNavigationActivity extends AppCompatActivity {

    private static final String TAG = "MainNavigationAct";
    private BottomNavigationView bottomNavigationView;

    // Instancias de los fragmentos
    private final ExamsFragment examsFragment = new ExamsFragment();
    private final ChatIAFragment chatIAFragment = new ChatIAFragment(); // Ya no necesita el método displayExamDataForAnalysis
    private final HistoryFragment historyFragment = new HistoryFragment();
    private final SettingsFragment settingsFragment = new SettingsFragment();

    private Fragment activeFragment = null;
    private FragmentManager fragmentManager;

    // private String pendingExamDataForChat = null; // Eliminado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_navigation);

        Log.d(TAG, "onCreate - Intentando leer SharedPreferences...");
        try {
            SharedPreferences directPrefs = getApplicationContext().getSharedPreferences("Presion360UserSession", Context.MODE_PRIVATE);
            String emailFromPrefs = directPrefs.getString("userEmail", "FALLBACK_MAIN_NAV_EMPTY");
            Log.d(TAG, "onCreate - Email leído DIRECTAMENTE de SharedPreferences en MainNavigationActivity: '" + emailFromPrefs + "'");

            String emailFromSessionManager = SessionManager.getInstance(getApplicationContext()).getCurrentUserEmail();
            Log.d(TAG, "onCreate - Email leído via SessionManager en MainNavigationActivity: '" + emailFromSessionManager + "'");

        } catch (Exception e) {
            Log.e(TAG, "onCreate - Error al leer SharedPreferences en MainNavigationActivity: ", e);
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fragmentManager = getSupportFragmentManager();

        if (savedInstanceState == null) {
            Log.d(TAG, "onCreate: savedInstanceState es null, configurando fragmentos por primera vez.");
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.add(R.id.fragment_container, settingsFragment, "4").hide(settingsFragment);
            transaction.add(R.id.fragment_container, historyFragment, "3").hide(historyFragment);
            transaction.add(R.id.fragment_container, chatIAFragment, "2").hide(chatIAFragment);
            transaction.add(R.id.fragment_container, examsFragment, "1");
            transaction.commitNow();
            activeFragment = examsFragment;
            Log.d(TAG, "onCreate: Fragmentos añadidos. examsFragment es el activo.");
        } else {
            Log.d(TAG, "onCreate: savedInstanceState NO es null. Los fragmentos deberían ser restaurados.");
            // La lógica de restauración de activeFragment puede necesitar ser más robusta o basarse en el item seleccionado
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            String tag = null;

            if (itemId == R.id.navigation_exams) {
                selectedFragment = examsFragment;
                tag = "1";
            } else if (itemId == R.id.navigation_chat_ia) {
                selectedFragment = chatIAFragment;
                tag = "2";
            } else if (itemId == R.id.navigation_history) {
                selectedFragment = historyFragment;
                tag = "3";
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = settingsFragment;
                tag = "4";
            }

            if (selectedFragment != null && tag != null) {
                Log.d(TAG, "onNavigationItemSelected: Intentando cambiar a fragmento con tag: " + tag);
                FragmentTransaction transaction = fragmentManager.beginTransaction();
                if (activeFragment != null && activeFragment != selectedFragment) {
                    transaction.hide(activeFragment);
                    Log.d(TAG, "onNavigationItemSelected: Ocultando fragmento activo anterior: " + activeFragment.getClass().getSimpleName());
                }
                transaction.show(selectedFragment);
                transaction.commit();
                activeFragment = selectedFragment;
                Log.d(TAG, "onNavigationItemSelected: Mostrando fragmento: " + selectedFragment.getClass().getSimpleName() + ". Ahora es el activo.");

                // Lógica para pendingExamDataForChat y displayExamDataForAnalysis eliminada
                return true;
            }
            return false;
        });

        // La llamada a processIntentForChatNavigation(getIntent()) eliminada

        if (savedInstanceState == null) { 
            bottomNavigationView.setSelectedItemId(R.id.navigation_exams); 
        } else {
             // Lógica de restauración del item seleccionado si es necesario
            int selectedItemId = bottomNavigationView.getSelectedItemId();
            if (selectedItemId == 0 || fragmentManager.findFragmentById(R.id.fragment_container) == null) {
                 bottomNavigationView.setSelectedItemId(R.id.navigation_exams); 
            }
        }
    }

    /* // El método onNewIntent ya no necesita la lógica de processIntentForChatNavigation
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Log.d(TAG, "onNewIntent: Nuevo intent recibido.");
        // processIntentForChatNavigation(intent); // Eliminado
    }
    */

    /* // El método processIntentForChatNavigation eliminado completamente
    private void processIntentForChatNavigation(Intent intent) {
        // ... 
    }
    */
}
