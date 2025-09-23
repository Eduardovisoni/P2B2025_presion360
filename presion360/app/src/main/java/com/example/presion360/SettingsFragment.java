package com.example.presion360;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

// Importación añadida para SessionManager
import com.example.presion360.SessionManager;

public class SettingsFragment extends Fragment {

    private static final String TAG = "SettingsFragment";

    public SettingsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button buttonSendFeedback = view.findViewById(R.id.buttonSendFeedback);
        Button buttonShareApp = view.findViewById(R.id.buttonShareApp);
        // Button buttonAiChat = view.findViewById(R.id.buttonAiChat); // ELIMINADO: Este botón ya no existe en el layout
        Button buttonLogout = view.findViewById(R.id.buttonLogout);

        buttonSendFeedback.setOnClickListener(v -> sendFeedbackEmail());
        buttonShareApp.setOnClickListener(v -> shareApp());
        buttonLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        // Listener para el botón de Chat IA ELIMINADO
        /*
        buttonAiChat.setOnClickListener(v -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), ChatActivity.class); // ChatActivity ya no se usa
                startActivity(intent);
            }
        });
        */
    }

    private void sendFeedbackEmail() {
        if (getContext() == null) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:")); // Solo las apps de correo electrónico deben manejar esto
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.settings_feedback_email)});
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.settings_feedback_subject));

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "No hay ninguna aplicación de correo instalada.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareApp() {
        if (getContext() == null) return;
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.settings_share_app_text));
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, null);
        try {
            startActivity(shareIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "No se puede compartir en este momento.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLogoutConfirmationDialog() {
        if (getContext() == null) return;

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.settings_logout_confirm_title)
                .setMessage(R.string.settings_logout_confirm_message)
                .setPositiveButton(R.string.settings_logout_confirm_yes, (dialog, which) -> {
                    // Limpiar la sesión del usuario usando SessionManager
                    SessionManager.getInstance(requireContext()).clearSession();
                    Log.d(TAG, "Sesión de usuario limpiada.");

                    // Limpiar también el flag IS_LOGGED_IN_KEY si lo estás usando consistentemente
                    // Esto depende de cómo SplashActivity u otras partes verifiquen el estado de login.
                    // SharedPreferences loginStatusPrefs = requireContext().getSharedPreferences("UserLoginStatus", Context.MODE_PRIVATE);
                    // SharedPreferences.Editor editor = loginStatusPrefs.edit();
                    // editor.putBoolean(LoginActivity.IS_LOGGED_IN_KEY, false);
                    // editor.apply();
                    // Log.d(TAG, "IS_LOGGED_IN_KEY marcado como false.");

                    // Navegar a LoginActivity y limpiar el stack de actividades
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finishAffinity(); // Cierra esta actividad y todas las afines en la tarea actual
                    }
                })
                .setNegativeButton(R.string.settings_logout_confirm_no, (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert) // Opcional: añadir un ícono al diálogo
                .show();
    }
}
