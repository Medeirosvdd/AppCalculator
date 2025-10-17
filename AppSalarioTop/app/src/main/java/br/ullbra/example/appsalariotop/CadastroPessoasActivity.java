package br.ullbra.example.appsalariotop;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class CadastroPessoasActivity extends AppCompatActivity {

    private EditText edNome, edEmail, edSenha;
    private Button btCadastrar;
    private SQLiteDatabase banco;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_pessoas);
        setTitle("Cadastro de Usuário");

        edNome = findViewById(R.id.edNome);
        edEmail = findViewById(R.id.edEmail);
        edSenha = findViewById(R.id.edSenha);
        btCadastrar = findViewById(R.id.btCadastrar);

        Conexao conexao = new Conexao(this);
        banco = conexao.getWritableDatabase();

        btCadastrar.setOnClickListener(v -> salvarUsuario());
    }

    private void salvarUsuario() {
        String nome = edNome.getText().toString().trim();
        String email = edEmail.getText().toString().trim();
        String senha = edSenha.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put("nome", nome);
        values.put("email", email);
        values.put("senha", senha);

        try {
            long resultado = banco.insertOrThrow("usuario", null, values);
            if (resultado != -1) {
                Toast.makeText(this, "Usuário cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erro: e-mail já cadastrado!", Toast.LENGTH_SHORT).show();
        }
    }
}
