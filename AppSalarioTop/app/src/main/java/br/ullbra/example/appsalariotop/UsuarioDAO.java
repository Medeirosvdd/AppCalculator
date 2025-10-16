package br.ullbra.example.appsalariotop;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private final SQLiteDatabase banco;

    public UsuarioDAO(Context context) {
        Conexao c = new Conexao(context);
        banco = c.getWritableDatabase();
    }

    public long inserir(Usuario u) {
        ContentValues v = new ContentValues();
        v.put("nome", u.getNome());
        v.put("email", u.getEmail());
        v.put("senha", u.getSenha());
        return banco.insert("usuario", null, v);
    }

    public List<Usuario> obterTodos() {
        List<Usuario> lista = new ArrayList<>();
        Cursor cur = banco.query("usuario",
                new String[]{"id","nome","email","senha"},
                null, null, null, null, "nome ASC");
        while (cur.moveToNext()) {
            Usuario u = new Usuario();
            u.setId(cur.getInt(0));
            u.setNome(cur.getString(1));
            u.setEmail(cur.getString(2));
            u.setSenha(cur.getString(3));
            lista.add(u);
        }
        cur.close();
        return lista;
    }

    public void excluir(Usuario u) {
        banco.delete("usuario", "id=?", new String[]{String.valueOf(u.getId())});
    }

    public boolean loginValido(String email, String senha) {
        Cursor c = banco.query("usuario", new String[]{"id"},
                "email=? AND senha=?", new String[]{email, senha},
                null, null, null);
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }

    public boolean emailExiste(String email) {
        Cursor c = banco.query("usuario", new String[]{"id"},
                "email=?", new String[]{email}, null, null, null);
        boolean ok = c.moveToFirst();
        c.close();
        return ok;
    }
}
