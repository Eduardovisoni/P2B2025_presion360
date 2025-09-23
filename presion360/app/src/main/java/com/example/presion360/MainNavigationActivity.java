package com.example.presion360;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainNavigationActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    private final ExamsFragment examsFragment = new ExamsFragment();
    private final ChatIAFragment chatIAFragment = new ChatIAFragment();
    private final HistoryFragment historyFragment = new HistoryFragment();
    private final SettingsFragment settingsFragment = new SettingsFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_navigation);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Load the default fragment
        loadFragment(examsFragment);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.navigation_exams) {
                    selectedFragment = examsFragment;
                } else if (itemId == R.id.navigation_chat_ia) {
                    selectedFragment = chatIAFragment;
                } else if (itemId == R.id.navigation_history) {
                    selectedFragment = historyFragment;
                } else if (itemId == R.id.navigation_settings) {
                    selectedFragment = settingsFragment;
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                    return true;
                }
                return false;
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        // transaction.addToBackStack(null); // Optional: if you want to add fragment to back stack
        transaction.commit();
    }
}
