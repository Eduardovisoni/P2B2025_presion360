package com.example.presion360;

import android.os.Bundle;
import android.text.TextUtils; // Importado para TextUtils.isEmpty
import android.view.View;
import android.widget.ArrayAdapter; // Importado para ArrayAdapter (si se configura el spinner programáticamente)
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner; // Importado para Spinner
import android.widget.TextView; // Importado para validación de error en Spinner
import android.widget.Toast;
import android.util.Log; // Importado para Log.d

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextNombreCompleto, editTextEdad, editTextPeso, editTextAltura, editTextCondicionMedica;
    private Spinner spinnerSexo; // Cambiado de EditText a Spinner
    private Button buttonGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editTextNombreCompleto = findViewById(R.id.editTextNombreCompleto);
        editTextEdad = findViewById(R.id.editTextEdad);
        spinnerSexo = findViewById(R.id.spinnerSexo); // ID actualizado y tipo de variable
        editTextPeso = findViewById(R.id.editTextPeso);
        editTextAltura = findViewById(R.id.editTextAltura);
        editTextCondicionMedica = findViewById(R.id.editTextCondicionMedica);
        buttonGuardar = findViewById(R.id.buttonGuardar);

        // Opcional: Si quieres configurar el Spinner programáticamente o necesitas un ArrayAdapter personalizado.
        // Como estamos usando android:entries en el XML, esto no es estrictamente necesario
        // a menos que quieras más control (ej. un layout diferente para los ítems del dropdown).
        // ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
        // R.array.sexo_array, android.R.layout.simple_spinner_item);
        // adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // spinnerSexo.setAdapter(adapter);

        buttonGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validarDatos()) {
                    // Obtener datos del Spinner
                    String nombreCompleto = editTextNombreCompleto.getText().toString().trim();
                    String edadStr = editTextEdad.getText().toString().trim();
                    String sexoSeleccionado = spinnerSexo.getSelectedItem().toString();
                    String pesoStr = editTextPeso.getText().toString().trim();
                    String alturaStr = editTextAltura.getText().toString().trim();
                    String condicionMedica = editTextCondicionMedica.getText().toString().trim();

                    // TODO: Convertir edad, peso, altura a los tipos numéricos apropiados
                    // TODO: Guardar los datos en SQLite
                    // TODO: Marcar que el perfil está completo (ej. SharedPreferences)
                    // TODO: Navegar a la pantalla principal y finalizar esta actividad

                    String datosParaMostrar = "Nombre: " + nombreCompleto +
                                            ", Edad: " + edadStr +
                                            ", Sexo: " + sexoSeleccionado +
                                            ", Peso: " + pesoStr +
                                            ", Altura: " + alturaStr +
                                            ", Cond. Médica: " + (TextUtils.isEmpty(condicionMedica) ? "Ninguna" : condicionMedica);

                    Toast.makeText(RegisterActivity.this, "Datos guardados (simulado): " + sexoSeleccionado, Toast.LENGTH_LONG).show();
                    Log.d("RegisterActivity", "Datos: " + datosParaMostrar);


                    // Por ahora, solo finalizamos esta actividad para volver a MainActivity
                    // Esto se cambiará para ir a la pantalla principal de la app
                    finish();
                }
            }
        });
    }

    private boolean validarDatos() {
        String nombre = editTextNombreCompleto.getText().toString().trim();
        String edad = editTextEdad.getText().toString().trim();
        String peso = editTextPeso.getText().toString().trim();
        String altura = editTextAltura.getText().toString().trim();
        int sexoPosicion = spinnerSexo.getSelectedItemPosition();

        if (TextUtils.isEmpty(nombre)) {
            editTextNombreCompleto.setError("El nombre es obligatorio");
            editTextNombreCompleto.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(edad)) {
            editTextEdad.setError("La edad es obligatoria");
            editTextEdad.requestFocus();
            return false;
        }

        // Validación del Spinner
        if (sexoPosicion == 0) { // Asumiendo que el primer ítem es "Selecciona tu sexo"
            // Mostrar error en el Spinner es un poco más complicado,
            // una forma es usar un TextView de error o cambiar el color del texto del spinner.
            // Por simplicidad, usaremos un Toast y un Log por ahora.
            
// Alternativamente, puedes obtener la vista seleccionada y ponerle un error:
            TextView errorText = (TextView)spinnerSexo.getSelectedView();
            if (errorText != null) {
                errorText.setError("Selecciona una opción"); // Esto podría no funcionar bien en todos los temas/versiones
                // errorText.setTextColor(Color.RED); // Otra opción
            }
            Toast.makeText(this, "Por favor, selecciona tu sexo.", Toast.LENGTH_SHORT).show();
            spinnerSexo.requestFocus(); // Intentar poner el foco
            return false;
        }


        if (TextUtils.isEmpty(peso)) {
            editTextPeso.setError("El peso es obligatorio");
            editTextPeso.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(altura)) {
            editTextAltura.setError("La altura es obligatoria");
            editTextAltura.requestFocus();
            return false;
        }
        // Puedes añadir más validaciones (ej. formato de números, rangos razonables, etc.)

        return true;
    }
}
