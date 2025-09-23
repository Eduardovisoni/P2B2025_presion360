package com.example.presion360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class TermsActivity extends AppCompatActivity {

    private Button buttonAcceptTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);

        buttonAcceptTerms = findViewById(R.id.buttonAcceptTerms);

        buttonAcceptTerms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navegar a MainNavigationActivity
                Intent intent = new Intent(TermsActivity.this, MainNavigationActivity.class); // CAMBIO AQUÍ
                startActivity(intent);
                finish(); // Finalizar TermsActivity para que no se pueda volver
            }
        });
    }
}
