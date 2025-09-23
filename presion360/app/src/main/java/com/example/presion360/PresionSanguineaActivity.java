package com.example.presion360;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

public class PresionSanguineaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presion_sanguinea);

        // Aquí puedes añadir más lógica para esta actividad en el futuro
        // Por ejemplo, configurar un botón de "Volver" en la ActionBar:
        // getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    // Opcional: para manejar el botón de "Volver" en la ActionBar
    // @Override
    // public boolean onSupportNavigateUp() {
    //     finish(); // Cierra la actividad actual y vuelve a la anterior
    //     return true;
    // }
}
