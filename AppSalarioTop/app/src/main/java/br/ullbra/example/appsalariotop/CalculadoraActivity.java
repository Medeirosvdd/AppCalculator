package br.ullbra.example.appsalariotop;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class CalculadoraActivity extends AppCompatActivity {

    private EditText edtNome, edtSalarioBruto, edtFilhos;
    private RadioButton rbMasculino, rbFeminino;
    private TextView txtResultado;
    private Button btnCalcular, btnNovo;
    private SQLiteDatabase banco;
    private String usuarioLogadoEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calcular);

        edtNome = findViewById(R.id.edtNome);
        edtSalarioBruto = findViewById(R.id.edtSalarioBruto);
        edtFilhos = findViewById(R.id.edtFilhos);
        rbMasculino = findViewById(R.id.rbMasculino);
        rbFeminino = findViewById(R.id.rbFeminino);
        txtResultado = findViewById(R.id.txtResultado);
        btnCalcular = findViewById(R.id.btnCalcular);
        btnNovo = findViewById(R.id.btnNovo);

        Conexao conexao = new Conexao(this);
        banco = conexao.getReadableDatabase();

        // Recebe o email do usuário logado
        usuarioLogadoEmail = getIntent().getStringExtra("email");
        if (!validarUsuario(usuarioLogadoEmail)) {
            Toast.makeText(this, "Usuário não autenticado!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        btnCalcular.setOnClickListener(v -> calcular());
        btnNovo.setOnClickListener(v -> limpar());
    }

    private boolean validarUsuario(String email) {
        if (email == null || email.isEmpty()) return false;
        Cursor c = banco.rawQuery("SELECT * FROM usuario WHERE email = ?", new String[]{email});
        boolean existe = c.moveToFirst();
        c.close();
        return existe;
    }

    private void calcular() {
        String nome = edtNome.getText().toString().trim();
        String salarioStr = edtSalarioBruto.getText().toString().trim();
        String filhosStr = edtFilhos.getText().toString().trim();

        if (nome.isEmpty() || salarioStr.isEmpty() || filhosStr.isEmpty() || (!rbMasculino.isChecked() && !rbFeminino.isChecked())) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        double salarioBruto = Double.parseDouble(salarioStr);
        int filhos = Integer.parseInt(filhosStr);

        double descontoINSS = calcularINSS(salarioBruto);
        double descontoIR = calcularIR(salarioBruto);
        double salarioFamilia = salarioBruto <= 1212 ? 56.47 * filhos : 0;
        double salarioLiquido = salarioBruto - descontoINSS - descontoIR + salarioFamilia;

        String tratamento = rbMasculino.isChecked() ? "Sr. " : "Sra. ";
        StringBuilder resultado = new StringBuilder();

        resultado.append(tratamento).append(nome).append("\n\n");
        resultado.append(String.format("Salário Bruto: R$ %.2f\n", salarioBruto));
        resultado.append(String.format("Desconto INSS: R$ %.2f\n", descontoINSS));
        resultado.append(String.format("Desconto IR: R$ %.2f\n", descontoIR));
        if (salarioFamilia > 0)
            resultado.append(String.format("Salário-Família: R$ %.2f\n", salarioFamilia));
        resultado.append(String.format("\nSalário Líquido: R$ %.2f", salarioLiquido));

        txtResultado.setText(resultado.toString());
    }

    private double calcularINSS(double salario) {
        if (salario <= 1212.00) return salario * 0.075;
        else if (salario <= 2427.35) return salario * 0.09;
        else if (salario <= 3641.03) return salario * 0.12;
        else return salario * 0.14;
    }

    private double calcularIR(double salario) {
        if (salario <= 1903.98) return 0;
        else if (salario <= 2826.65) return salario * 0.075;
        else if (salario <= 3751.05) return salario * 0.15;
        else if (salario <= 4664.68) return salario * 0.225;
        else return salario * 0.275;
    }

    private void limpar() {
        edtNome.setText("");
        edtSalarioBruto.setText("");
        edtFilhos.setText("");
        rbMasculino.setChecked(false);
        rbFeminino.setChecked(false);
        txtResultado.setText("");
    }
}
