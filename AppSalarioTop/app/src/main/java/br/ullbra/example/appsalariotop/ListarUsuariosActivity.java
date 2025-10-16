package br.ullbra.example.appsalariotop;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ListarUsuariosActivity extends AppCompatActivity {

    private ListView listview;
    private UsuarioDAO dao;
    private List<Usuario> usuarios;
    private final List<Usuario> usuariosFiltrados = new ArrayList<>();
    private ArrayAdapter<Usuario> adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar_usuario);
        setTitle("Usuários");

        listview = findViewById(R.id.lvUsuarios);
        dao = new UsuarioDAO(this);
        usuarios = dao.obterTodos();
        usuariosFiltrados.addAll(usuarios);

        adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, usuariosFiltrados);
        listview.setAdapter(adaptador);

        registerForContextMenu(listview);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        MenuItem searchItem = menu.findItem(R.id.app_bar_search);
        androidx.appcompat.widget.SearchView sv =
                (androidx.appcompat.widget.SearchView) searchItem.getActionView();
        sv.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            public boolean onQueryTextSubmit(String q) { return false; }
            public boolean onQueryTextChange(String t) { procuraUsuario(t); return true; }
        });
        return true;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_contexto, menu);
    }

    private void procuraUsuario(String nome) {
        usuariosFiltrados.clear();
        for (Usuario u : usuarios) {
            if (u.getNome().toLowerCase().contains(nome.toLowerCase())) {
                usuariosFiltrados.add(u);
            }
        }
        adaptador.notifyDataSetChanged();
    }

    public void cadastrar(MenuItem item) {
        startActivity(new Intent(this, MainActivity.class));
    }

    public void excluir(MenuItem item) {
        AdapterView.AdapterContextMenuInfo mi =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        final Usuario u = usuariosFiltrados.get(mi.position);

        new AlertDialog.Builder(this)
                .setTitle("Atenção")
                .setMessage("Excluir " + u.getNome() + "?")
                .setNegativeButton("Não", null)
                .setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dao.excluir(u);
                        usuarios = dao.obterTodos();
                        usuariosFiltrados.clear();
                        usuariosFiltrados.addAll(usuarios);
                        adaptador.notifyDataSetChanged();
                    }
                }).show();
    }

    public void atualizar(MenuItem item) {
        AdapterView.AdapterContextMenuInfo mi =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        final Usuario u = usuariosFiltrados.get(mi.position);
        Intent it = new Intent(this, MainActivity.class);
        it.putExtra("usuario", u);
        startActivity(it);
    }

    @Override
    protected void onResume() {
        super.onResume();
        usuarios = dao.obterTodos();
        usuariosFiltrados.clear();
        usuariosFiltrados.addAll(usuarios);
        if (adaptador != null) adaptador.notifyDataSetChanged();
    }
}
