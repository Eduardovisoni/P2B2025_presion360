package com.example.presion360;

import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

public class SettingsFragment extends Fragment {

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

        // Se elimina la inicialización y el listener de buttonUserProfile
        // Button buttonUserProfile = view.findViewById(R.id.buttonUserProfile);
        Button buttonSendFeedback = view.findViewById(R.id.buttonSendFeedback);
        Button buttonShareApp = view.findViewById(R.id.buttonShareApp);
        Button buttonLogout = view.findViewById(R.id.buttonLogout);

        // Se elimina el OnClickListener de buttonUserProfile
        // buttonUserProfile.setOnClickListener(v -> {
        //     if (getActivity() != null) {
        //         Intent intent = new Intent(getActivity(), UserProfileActivity.class);
        //         startActivity(intent);
        //     }
        // });

        buttonSendFeedback.setOnClickListener(v -> sendFeedbackEmail());
        buttonShareApp.setOnClickListener(v -> shareApp());
        buttonLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void sendFeedbackEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:")); // Solo las apps de correo electrónico deben manejar esto
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.settings_feedback_email)});
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.settings_feedback_subject));

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "No hay ninguna aplicación de correo instalada.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void shareApp() {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.settings_share_app_text));
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, null);
        try {
            startActivity(shareIntent);
        } catch (ActivityNotFoundException e) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "No se puede compartir en este momento.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showLogoutConfirmationDialog() {
        if (getActivity() == null) return;

        new AlertDialog.Builder(getActivity())
                .setTitle(R.string.settings_logout_confirm_title)
                .setMessage(R.string.settings_logout_confirm_message)
                .setPositiveButton(R.string.settings_logout_confirm_yes, (dialog, which) -> {
                    // Navegar a LoginActivity y limpiar el stack de actividades
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish(); // Cierra la actividad contenedora (MainNavigationActivity)
                    }
                })
                .setNegativeButton(R.string.settings_logout_confirm_no, (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert) // Opcional: añadir un ícono al diálogo
                .show();
    }
}
