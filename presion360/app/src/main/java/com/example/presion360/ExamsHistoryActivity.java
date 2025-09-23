package com.example.presion360;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList; // Temporalmente

public class ExamsHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewExamsHistory;
    private TextView textViewNoExamsHistory;
    // private ExamsHistoryAdapter examsHistoryAdapter; // Descomentar cuando creemos el adapter
    // private List<ExamRecord> examRecordList; // Descomentar para el modelo de datos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exams_history);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getString(R.string.title_activity_exams_history));
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewExamsHistory = findViewById(R.id.recyclerViewExamsHistory);
        textViewNoExamsHistory = findViewById(R.id.textViewNoExamsHistory);

        // Configuración inicial del RecyclerView (se completará más adelante)
        recyclerViewExamsHistory.setLayoutManager(new LinearLayoutManager(this));
        // examRecordList = new ArrayList<>(); // Descomentar
        // examsHistoryAdapter = new ExamsHistoryAdapter(examRecordList, this); // Descomentar
        // recyclerViewExamsHistory.setAdapter(examsHistoryAdapter); // Descomentar

        loadExamsHistory();
    }

    private void loadExamsHistory() {
        // Aquí irá la lógica para cargar el historial de exámenes desde la base de datos.
        // Por ahora, simularemos un estado vacío.
        // if (examRecordList.isEmpty()) { // Descomentar
        if (true) { // Temporalmente para mostrar el TextView
            recyclerViewExamsHistory.setVisibility(View.GONE);
            textViewNoExamsHistory.setVisibility(View.VISIBLE);
        } else {
            recyclerViewExamsHistory.setVisibility(View.VISIBLE);
            textViewNoExamsHistory.setVisibility(View.GONE);
        }
        // examsHistoryAdapter.notifyDataSetChanged(); // Descomentar
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Cierra la actividad actual y regresa a la anterior
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
