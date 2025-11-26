package com.example.horastrabalhadas;


import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText[] entradas = new EditText[5];
    private EditText[] saidas = new EditText[5];

    private Button btnCalcular, btnLimpar;

    private TextView tvResultado, tvCompensacao, tvHorasExtras, tvStatus;

    // Constantes para calculos

    private static final double HORAS_DIARIAS_PADRAO = 8.0;
    private static final double HORAS_SEMANAIS_PADRAO = 44.00;

    private static  final double HORAS_SABADO  = 4.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inicializarComponentes();
        configurarBotoes();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

  //  @Override
   // public boolean onOptionsItemSelected(MenuItem item) {
      //  int id = item.getItemId();

      //  if (id == R.id.menu_exportar_pdf) {
       //     exportarParaPDF();
          //  return true;
       // } else if (id == R.id.menu_enviar_email) {
         //   enviarPorEmail();
         //   return true;
     //   }

      //  return super.onOptionsItemSelected(item);
   // }

    private void inicializarComponentes() {
        // Inicializar arrays de EditText
        entradas[0] = findViewById(R.id.etSegundaEntrada);
        saidas[0] = findViewById(R.id.etSegundaSaida);
        entradas[1] = findViewById(R.id.etTercaEntrada);
        saidas[1] = findViewById(R.id.etTercaSaida);
        entradas[2] = findViewById(R.id.etQuartaEntrada);
        saidas[2] = findViewById(R.id.etQuartaSaida);
        entradas[3] = findViewById(R.id.etQuintaEntrada);
        saidas[3] = findViewById(R.id.etQuintaSaida);
        entradas[4] = findViewById(R.id.etSextaEntrada);
        saidas[4] = findViewById(R.id.etSextaSaida);

        btnCalcular = findViewById(R.id.btnCalcular);
        btnLimpar = findViewById(R.id.btnLimpar);
        tvResultado = findViewById(R.id.tvResultado);
        tvCompensacao = findViewById(R.id.tvCompensacao);
        tvHorasExtras = findViewById(R.id.tvHorasExtras);  // NOVO TEXTVIEW
        tvStatus = findViewById(R.id.tvStatus);

    }

    private void configurarBotoes() {
        btnCalcular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcularHorasTrabalhadas();
            }
        });

        btnLimpar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limparCampos();
            }
        });
    }

    private void calcularHorasTrabalhadas() {
        double totalHorasSemana = 0;
        int diasPreenchidos = 0; // CORREÇÃO: Nome da variável

        // Calcular horas trabalhadas de segunda a sexta
        for (int i = 0; i < 5; i++) {
            String entradaStr = entradas[i].getText().toString();
            String saidaStr = saidas[i].getText().toString();

            if (!entradaStr.isEmpty() && !saidaStr.isEmpty()) {
                try {
                    double horasDia = calcularHorasDia(entradaStr, saidaStr);
                    totalHorasSemana += horasDia;
                    diasPreenchidos++; // CORREÇÃO: Nome da variável
                } catch (ParseException e) {
                    tvResultado.setText("Erro: Formato de hora inválido no dia " + (i + 1));
                    return;
                }
            }
        }

        if (diasPreenchidos == 0) {
            tvResultado.setText("Preencha pelo menos um dia de trabalho");
            return;
        }

        // CORREÇÃO: Multiplicação em vez de soma
        double horasNormaisSemana = diasPreenchidos * HORAS_DIARIAS_PADRAO;
        double horasExtrasOuFaltantes = totalHorasSemana - horasNormaisSemana;

        // Se trabalhou horas extras na semana, elas compensam o sábado
        double horasCompensadas = Math.max(0, horasExtrasOuFaltantes);
        double horasFaltantesParaSabado = HORAS_SABADO - horasCompensadas;

        // Horas extras totais (acima das 44 horas semanais)
        double horasExtrasTotais = Math.max(0, totalHorasSemana - HORAS_SEMANAIS_PADRAO);

        // Exibir resultado
        exibirResultados(totalHorasSemana, horasCompensadas, horasFaltantesParaSabado, horasExtrasTotais);
    }

    private double calcularHorasDia(String entradaStr, String saidaStr) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.getDefault());

        Date entrada = format.parse(entradaStr);
        Date saida = format.parse(saidaStr);

        if (entrada == null || saida == null) {
            throw new ParseException("Erro ao converter horas", 0);
        }

        // Calcular diferença em milissegundos e converter para horas
        long diferencaMs = saida.getTime() - entrada.getTime();
        double horas = (double) diferencaMs / (1000 * 60 * 60);

        // Subtrair 1 hora para o almoço se o dia tiver mais de 6 horas
        if (horas > 6) {
            horas -= 1;
        }

        return Math.max(horas, 0); // Garantir que não retorne valor negativo
    }

    private void exibirResultados(double totalHorasSemana, double horasCompensadas,
                                  double horasFaltantesParaSabado, double horasExtrasTotais) {
        // Formatar resultados
        String resultado = String.format(Locale.getDefault(),
                "Total de horas na semana: %.2f horas", totalHorasSemana);

        String compensacao = String.format(Locale.getDefault(),
                "Horas compensadas para sábado: %.2f horas", horasCompensadas);

        String horasExtras = String.format(Locale.getDefault(),
                "Horas faltantes para sábado: %.2f horas", Math.max(0, horasFaltantesParaSabado));

        // Determinar status do sábado
        String status;
        if (horasFaltantesParaSabado <= 0) {
            status = "✅ Status: Você NÃO precisa trabalhar no sábado!";

            // Se compensou mais que o necessário, mostrar horas extras
            if (horasCompensadas > HORAS_SABADO) {
                double extras = horasCompensadas - HORAS_SABADO;
                horasExtras = String.format(Locale.getDefault(),
                        "Horas extras acumuladas: +%.2f horas", extras);
            }
        } else {
            status = String.format(Locale.getDefault(),
                    "⚠️ Status: Você precisa trabalhar %.2f horas no sábado",
                    Math.max(0, horasFaltantesParaSabado));
        }

        // Mostrar horas extras totais (acima das 44h)
        if (horasExtrasTotais > 0) {
            String extraTotal = String.format(Locale.getDefault(),
                    "\nHoras extras totais (acima das 44h): +%.2f horas", horasExtrasTotais);
            horasExtras += extraTotal;
        }

        // Atualizar TextViews
        tvResultado.setText(resultado);
        tvCompensacao.setText(compensacao);
        tvHorasExtras.setText(horasExtras);
        tvStatus.setText(status);
    }

    private void limparCampos() {
        // Limpar todos os EditTexts
        for (int i = 0; i < 5; i++) {
            entradas[i].setText("");
            saidas[i].setText("");
        }

        // Limpar resultados
        tvResultado.setText("Preencha os horários e clique em calcular");
        tvCompensacao.setText("");
        tvHorasExtras.setText("");
        tvStatus.setText("");

        Toast.makeText(this, "Campos limpos!", Toast.LENGTH_SHORT).show();
    }

    private void exportarParaPDF() {
        Toast.makeText(this, "Funcionalidade de PDF em desenvolvimento", Toast.LENGTH_SHORT).show();
    }

    private void enviarPorEmail() {
        Toast.makeText(this, "Funcionalidade de Email em desenvolvimento", Toast.LENGTH_SHORT).show();
    }
}