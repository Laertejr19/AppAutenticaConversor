package com.example.projetofinalconversor;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class ConversorUnidadeActivity extends AppCompatActivity {

    private Spinner spnCategoria, spnOrigem, spnDestino;
    private EditText etValor;
    private Button btnConverter;
    private TextView tvResultado;

    private final String[] categorias = {"Temperatura", "Comprimento", "Bits/Bytes"};
    private final String[] temp = {"Celsius", "Fahrenheit", "Kelvin"};
    private final String[] comprimento = {"Metro", "Centimetro", "Kilometro", "Polegada", "Pé"};
    private final String[] datasize = {"bit", "byte", "KB", "MB", "GB"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversor_unidade);

        spnCategoria = findViewById(R.id.spnCategoria);
        spnOrigem = findViewById(R.id.spnOrigem);
        spnDestino = findViewById(R.id.spnDestino);
        etValor = findViewById(R.id.etValorConv);
        btnConverter = findViewById(R.id.btnConverterConv);
        tvResultado = findViewById(R.id.tvResultadoConv);

        ArrayAdapter<String> adapterCat = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoria.setAdapter(adapterCat);

        spnCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnConverter.setOnClickListener(v -> {
            String valorStr = etValor.getText().toString().trim();
            if (valorStr.isEmpty()) {
                Toast.makeText(ConversorUnidadeActivity.this, "Informe um valor", Toast.LENGTH_SHORT).show();
                return;
            }
            double valor;
            try {
                valor = Double.parseDouble(valorStr);
            } catch (NumberFormatException e) {
                Toast.makeText(ConversorUnidadeActivity.this, "Valor inválido", Toast.LENGTH_SHORT).show();
                return;
            }

            int cat = spnCategoria.getSelectedItemPosition();
            String origem = (String) spnOrigem.getSelectedItem();
            String destino = (String) spnDestino.getSelectedItem();

            double resultado = 0;
            switch (cat) {
                case 0:
                    resultado = converterTemperatura(valor, origem, destino);
                    break;
                case 1:
                    resultado = converterComprimento(valor, origem, destino);
                    break;
                case 2:
                    resultado = converterDataSize(valor, origem, destino);
                    break;
            }
            DecimalFormat df = new DecimalFormat("#.######");
            tvResultado.setText("Resultado: " + df.format(resultado) + " " + destino);
        });

        // define spinners iniciais
        updateUnitSpinners(0);
    }

    private void updateUnitSpinners(int categoriaPos) {
        String[] arr;
        if (categoriaPos == 0) arr = temp;
        else if (categoriaPos == 1) arr = comprimento;
        else arr = datasize;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arr);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnOrigem.setAdapter(adapter);
        spnDestino.setAdapter(adapter);
    }

    // Conversões
    private double converterTemperatura(double valor, String origem, String destino) {
        double c;
        if (origem.equals("Celsius")) c = valor;
        else if (origem.equals("Fahrenheit")) c = (valor - 32) * 5.0/9.0;
        else c = valor - 273.15; // Kelvin -> C

        if (destino.equals("Celsius")) return c;
        else if (destino.equals("Fahrenheit")) return c * 9.0/5.0 + 32;
        else return c + 273.15; // Kelvin
    }

    private double converterComprimento(double valor, String origem, String destino) {
        // converte tudo para metros
        double m;
        switch (origem) {
            case "Metro": m = valor; break;
            case "Centimetro": m = valor / 100.0; break;
            case "Kilometro": m = valor * 1000.0; break;
            case "Polegada": m = valor * 0.0254; break;
            case "Pé": m = valor * 0.3048; break;
            default: m = valor; break;
        }
        // metros -> destino
        switch (destino) {
            case "Metro": return m;
            case "Centimetro": return m * 100.0;
            case "Kilometro": return m / 1000.0;
            case "Polegada": return m / 0.0254;
            case "Pé": return m / 0.3048;
            default: return m;
        }
    }

    private double converterDataSize(double valor, String origem, String destino) {
        // vamos usar base em bytes (1 byte = 8 bits)
        double bytes;
        switch (origem) {
            case "bit": bytes = valor / 8.0; break;
            case "byte": bytes = valor; break;
            case "KB": bytes = valor * 1024.0; break;
            case "MB": bytes = valor * 1024.0 * 1024.0; break;
            case "GB": bytes = valor * 1024.0 * 1024.0 * 1024.0; break;
            default: bytes = valor; break;
        }
        switch (destino) {
            case "bit": return bytes * 8.0;
            case "byte": return bytes;
            case "KB": return bytes / 1024.0;
            case "MB": return bytes / (1024.0 * 1024.0);
            case "GB": return bytes / (1024.0 * 1024.0 * 1024.0);
            default: return bytes;
        }
    }
}