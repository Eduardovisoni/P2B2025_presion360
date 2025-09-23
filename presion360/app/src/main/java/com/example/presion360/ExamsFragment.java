package com.example.presion360;

import android.content.Intent; // NUEVA IMPORTACIÓN
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button; // NUEVA IMPORTACIÓN

public class ExamsFragment extends Fragment {

    public ExamsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_exams, container, false);

        Button buttonExamPresionSanguinea = view.findViewById(R.id.buttonExamPresionSanguinea);
        Button buttonExamPresionArterialPulsatil = view.findViewById(R.id.buttonExamPresionArterialPulsatil);
        Button buttonExamRitmoCardiaco = view.findViewById(R.id.buttonExamRitmoCardiaco);
        Button buttonExamRitmoRespiratorio = view.findViewById(R.id.buttonExamRitmoRespiratorio);

        buttonExamPresionSanguinea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), PresionSanguineaActivity.class);
                    startActivity(intent);
                }
            }
        });

        buttonExamPresionArterialPulsatil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), PresionArterialPulsatilActivity.class);
                    startActivity(intent);
                }
            }
        });

        buttonExamRitmoCardiaco.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), RitmoCardiacoActivity.class);
                    startActivity(intent);
                }
            }
        });

        buttonExamRitmoRespiratorio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), RitmoRespiratorioActivity.class);
                    startActivity(intent);
                }
            }
        });

        return view;
    }
}
