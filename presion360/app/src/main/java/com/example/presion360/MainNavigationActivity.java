package com.example.presion360;

import android.content.Context;
import android.content.SharedPreferences;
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

    // Instancias de los fragmentos (se mantienen como final)
    private final ExamsFragment examsFragment = new ExamsFragment();
    private final ChatIAFragment chatIAFragment = new ChatIAFragment();
    private final HistoryFragment historyFragment = new HistoryFragment();
    private final SettingsFragment settingsFragment = new SettingsFragment();

    // Para rastrear el fragmento activo
    private Fragment activeFragment = null;
    private FragmentManager fragmentManager;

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
            // Añadir todos los fragmentos y mostrar el inicial
            Log.d(TAG, "onCreate: savedInstanceState es null, configurando fragmentos por primera vez.");
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.add(R.id.fragment_container, settingsFragment, "4").hide(settingsFragment);
            transaction.add(R.id.fragment_container, historyFragment, "3").hide(historyFragment);
            transaction.add(R.id.fragment_container, chatIAFragment, "2").hide(chatIAFragment);
            transaction.add(R.id.fragment_container, examsFragment, "1"); // El último añadido se muestra por defecto si no se oculta
            transaction.commitNow(); // Usar commitNow si dependemos de que activeFragment se establezca inmediatamente
            activeFragment = examsFragment;
            Log.d(TAG, "onCreate: Fragmentos añadidos. examsFragment es el activo.");
        } else {
            // La actividad se está recreando, los fragmentos ya existen en el fragmentManager (si fueron añadidos con tags)
            // Necesitamos encontrar cuál era el activo o restaurar el estado.
            // Por ahora, para simplificar, si se recrea, podríamos re-seleccionar el item del menú o
            // establecer uno por defecto, y el listener se encargará de mostrarlo.
            // Si no, necesitamos guardar y restaurar la referencia a activeFragment o su tag.
            Log.d(TAG, "onCreate: savedInstanceState NO es null. Buscando fragmentos existentes.");
            // Esto es una simplificación. Una restauración más robusta guardaría el tag del fragmento activo.
            // Por ahora, el listener se encargará de establecer el fragmento correcto basado en el item seleccionado.
            // Si no hay item seleccionado, podríamos necesitar establecer uno por defecto aquí.
            // O, si los fragmentos fueron añadidos con tags, podemos recuperarlos:
            Fragment restoredExams = fragmentManager.findFragmentByTag("1");
            Fragment restoredChat = fragmentManager.findFragmentByTag("2");
            Fragment restoredHistory = fragmentManager.findFragmentByTag("3");
            Fragment restoredSettings = fragmentManager.findFragmentByTag("4");

            // Intentar encontrar el fragmento que estaba visible (esto es más complejo y usualmente se maneja con savedInstanceState)
            // Por ahora, simplemente re-establecemos el listener y la selección del menú manejará cuál mostrar.
            // Lo importante es que los fragmentos ya están en el FragmentManager si se recrea la actividad.
            // Si no se usa setRetainInstance(true) o ViewModel, el estado interno de los fragmentos se perdería
            // de todas formas en la recreación de la actividad, a menos que se guarde en onSaveInstanceState del fragmento.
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
                if (activeFragment != null) {
                    transaction.hide(activeFragment);
                    Log.d(TAG, "onNavigationItemSelected: Ocultando fragmento activo anterior.");
                }
                transaction.show(selectedFragment);
                transaction.commit();
                activeFragment = selectedFragment;
                Log.d(TAG, "onNavigationItemSelected: Mostrando fragmento: " + selectedFragment.getClass().getSimpleName() + ". Ahora es el activo.");
                return true;
            }
            return false;
        });

        // Asegurarse de que el fragmento correcto esté visible al inicio (especialmente si la actividad se recrea)
        // Esto se puede hacer seleccionando un item del menú por defecto si no hay estado guardado.
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_exams); // Seleccionar el fragmento inicial
        } else {
            // Si se está recreando, el BottomNavigationView debería restaurar su item seleccionado,
            // lo que disparará el listener. Si no, podríamos necesitar seleccionar el item por defecto manualmente.
            // bottomNavigationView.setSelectedItemId(bottomNavigationView.getSelectedItemId()); // Re-trigger listener (puede ser redundante)
        }
    }

    // Ya no se necesita el método loadFragment separado con `replace`
    // private void loadFragment(Fragment fragment) {
    //     FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
    //     transaction.replace(R.id.fragment_container, fragment);
    //     transaction.commit();
    // }
}
