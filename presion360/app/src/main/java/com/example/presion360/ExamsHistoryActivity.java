package com.example.presion360;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ExamsHistoryActivity extends AppCompatActivity {

    private static final String TAG = "ExamsHistoryActivity";

    private RecyclerView recyclerViewExamsHistory;
    private TextView textViewNoExamsHistory;
    private ExamHistoryAdapter examsHistoryAdapter;
    private List<ExamRecord> examRecordList;
    private DatabaseHelper dbHelper;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate INICIADO");
        setContentView(R.layout.activity_exams_history);

        dbHelper = new DatabaseHelper(this);
        // Obtener el email del usuario actual desde SessionManager
        if (getApplicationContext() != null) {
            this.currentUserEmail = SessionManager.getInstance(getApplicationContext()).getCurrentUserEmail();
            Log.d(TAG, "onCreate - currentUserEmail recuperado via SessionManager: '" + this.currentUserEmail + "'");
        } else {
            Log.e(TAG, "onCreate - getApplicationContext() es null. No se pudo inicializar SessionManager.");
            this.currentUserEmail = ""; // Fallback
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(getString(R.string.title_activity_exams_history));
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewExamsHistory = findViewById(R.id.recyclerViewExamsHistory);
        textViewNoExamsHistory = findViewById(R.id.textViewNoExamsHistory);

        recyclerViewExamsHistory.setLayoutManager(new LinearLayoutManager(this));
        examRecordList = new ArrayList<>();
        examsHistoryAdapter = new ExamHistoryAdapter(examRecordList, this);
        recyclerViewExamsHistory.setAdapter(examsHistoryAdapter);

        Log.d(TAG, "onCreate FINALIZADO.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume INICIADO. Verificando y cargando historial para email: '" + this.currentUserEmail + "'");

        if (TextUtils.isEmpty(this.currentUserEmail)) {
            // Re-intentar obtener el email si estaba vacío
            if (getApplicationContext() != null) {
                 this.currentUserEmail = SessionManager.getInstance(getApplicationContext()).getCurrentUserEmail();
                 Log.w(TAG, "onResume - currentUserEmail estaba vacío, re-obtenido a: '" + this.currentUserEmail + "'");
            }
        }

        if (TextUtils.isEmpty(this.currentUserEmail)) {
            Log.e(TAG, "onResume - currentUserEmail SIGUE VACÍO. Mostrando error de usuario no identificado.");
            Toast.makeText(this, "Error al cargar el historial: Usuario no identificado.", Toast.LENGTH_LONG).show();
            textViewNoExamsHistory.setText("Error: Usuario no identificado.");
            textViewNoExamsHistory.setVisibility(View.VISIBLE);
            recyclerViewExamsHistory.setVisibility(View.GONE);
        } else {
            Log.d(TAG, "onResume - currentUserEmail es '" + this.currentUserEmail + "'. Procediendo a cargar historial de exámenes.");
            loadExamsHistory();
        }
    }

    private void loadExamsHistory() {
        Log.d(TAG, "loadExamsHistory INICIADO. Email del usuario para la consulta: '" + this.currentUserEmail + "'");

        if (dbHelper == null || TextUtils.isEmpty(this.currentUserEmail)) {
            Log.e(TAG, "loadExamsHistory - dbHelper es null o currentUserEmail está vacío. No se puede cargar.");
            examRecordList.clear();
            if (examsHistoryAdapter != null) examsHistoryAdapter.updateData(examRecordList);
            textViewNoExamsHistory.setText(TextUtils.isEmpty(this.currentUserEmail) ? "Error: Usuario no identificado." : "Error interno al cargar historial.");
            textViewNoExamsHistory.setVisibility(View.VISIBLE);
            recyclerViewExamsHistory.setVisibility(View.GONE);
            return;
        }

        List<ExamRecord> records = dbHelper.getExamRecordsForUser(this.currentUserEmail);

        if (records != null && !records.isEmpty()) {
            Log.d(TAG, "Registros de exámenes encontrados: " + records.size());
            // examRecordList.clear(); // updateData ya limpia la lista
            // examRecordList.addAll(records);
            if (examsHistoryAdapter != null) examsHistoryAdapter.updateData(records); // Usar updateData con la nueva lista
            recyclerViewExamsHistory.setVisibility(View.VISIBLE);
            textViewNoExamsHistory.setVisibility(View.GONE);
        } else {
            Log.d(TAG, records == null ? "Lista de registros es NULL." : "No se encontraron registros de exámenes (lista vacía).");
            // examRecordList.clear(); // updateData ya limpia la lista
            if (examsHistoryAdapter != null) examsHistoryAdapter.updateData(new ArrayList<>()); // Pasar lista vacía a updateData
            recyclerViewExamsHistory.setVisibility(View.GONE);
            textViewNoExamsHistory.setText(getString(R.string.no_exams_history_available));
            textViewNoExamsHistory.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
