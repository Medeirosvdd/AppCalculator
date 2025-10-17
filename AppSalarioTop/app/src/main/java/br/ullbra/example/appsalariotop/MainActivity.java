package br.ullbra.example.appsalariotop;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editTextText, editTextTextPassword;
    private Button btLogar, btCadastrar;
    private SQLiteDatabase banco;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextText = findViewById(R.id.editTextText);
        editTextTextPassword = findViewById(R.id.editTextTextPassword);
        btLogar = findViewById(R.id.btLogar);
        btCadastrar = findViewById(R.id.btCadastrar);

        Conexao conexao = new Conexao(this);
        banco = conexao.getReadableDatabase();

        btLogar.setOnClickListener(v -> abrirLogin());
        btCadastrar.setOnClickListener(v -> abrirCadastro());
    }

    public void abrirLogin() {
        String email = editTextText.getText().toString().trim();
        String senha = editTextTextPassword.getText().toString().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = banco.rawQuery(
                "SELECT * FROM usuario WHERE email = ? AND senha = ?",
                new String[]{email, senha});

        if (cursor.moveToFirst()) {
            Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, CalculadoraActivity.class);
            intent.putExtra("email", email); // passa o e-mail para validação na Calculadora
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Usuário ou senha inválidos!", Toast.LENGTH_SHORT).show();
        }

        cursor.close();
    }

    public void abrirCadastro() {
        Intent intent = new Intent(this, CadastroPessoasActivity.class);
        startActivity(intent);
    }
}
