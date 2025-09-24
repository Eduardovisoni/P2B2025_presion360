package com.example.presion360;

import android.content.Context;
// import android.content.Intent; // No longer needed
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
// import android.widget.Button; // No longer needed
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExamHistoryAdapter extends RecyclerView.Adapter<ExamHistoryAdapter.ViewHolder> {

    private List<ExamRecord> examRecords;
    private Context context;
    private SimpleDateFormat dateTimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public ExamHistoryAdapter(List<ExamRecord> examRecords, Context context) {
        this.examRecords = examRecords;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exam_history_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExamRecord record = examRecords.get(position);

        String category = record.getCategory();
        if (category == null || category.isEmpty()) {
            category = "Resultado no disponible"; // Valor por defecto
        }

        holder.textViewExamCategory.setText(category);

        int categoryColor = Color.BLACK;
        if (category.contains("Hipotensión")) {
            categoryColor = Color.BLUE;
        } else if (category.equalsIgnoreCase("Normal")) {
            categoryColor = Color.parseColor("#4CAF50");
        } else if (category.equalsIgnoreCase("Elevada")) {
            categoryColor = Color.parseColor("#FFEB3B");
        } else if (category.contains("Hipertensión Nivel 1")) {
            categoryColor = Color.parseColor("#FF9800");
        } else if (category.contains("Hipertensión Nivel 2")) {
            categoryColor = Color.parseColor("#F44336");
        } else if (category.contains("Crisis Hipertensiva")) {
            categoryColor = Color.parseColor("#B71C1C");
        }
        holder.textViewExamCategory.setTextColor(categoryColor);

        String actualTimestamp = dateTimeFormatter.format(new Date(record.getTimestamp()));
        holder.textViewExamActualTimestamp.setText(actualTimestamp);

        String values = String.format(Locale.getDefault(),
                "Sistólica: %d mmHg, Diastólica: %d mmHg, Pulso: %d bpm",
                record.getSystolic(), record.getDiastolic(), record.getPulse());
        holder.textViewExamValues.setText(values);

        String notes = record.getNotes();
        if (notes != null && !notes.isEmpty()) {
            holder.textViewExamNotes.setText(context.getString(R.string.notes_prefix) + " " + notes);
            holder.textViewExamNotes.setVisibility(View.VISIBLE);
        } else {
            holder.textViewExamNotes.setVisibility(View.GONE);
            // notes = ""; // No es necesario si no se usa en lambda
        }

        // OnClickListener para buttonAnalyzeWithAI eliminado
    }

    @Override
    public int getItemCount() {
        return examRecords.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewExamCategory;
        TextView textViewExamActualTimestamp;
        TextView textViewExamValues;
        TextView textViewExamNotes;
        // Button buttonAnalyzeWithAI; // Eliminado

        ViewHolder(View itemView) {
            super(itemView);
            textViewExamCategory = itemView.findViewById(R.id.textViewExamCategory);
            textViewExamActualTimestamp = itemView.findViewById(R.id.textViewExamActualTimestamp);
            textViewExamValues = itemView.findViewById(R.id.textViewExamValues);
            textViewExamNotes = itemView.findViewById(R.id.textViewExamNotes);
            // buttonAnalyzeWithAI = itemView.findViewById(R.id.buttonAnalyzeWithAI); // Eliminado
        }
    }

    public void updateData(List<ExamRecord> newRecords) {
        this.examRecords.clear();
        if (newRecords != null) {
            this.examRecords.addAll(newRecords);
        }
        notifyDataSetChanged();
    }
}
