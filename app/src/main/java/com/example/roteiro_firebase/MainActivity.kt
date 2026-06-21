package com.example.roteiro_firebase

import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.roteiro_firebase.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var edtEmail: EditText
    private lateinit var edtSenha: EditText
    private lateinit var edtNota: EditText
    private lateinit var rvTarefas: RecyclerView
    private lateinit var layoutLogin: View
    private lateinit var layoutTarefas: View
    private lateinit var adapter: TarefaAdapter
    private val listaTarefas = mutableListOf<Tarefa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        edtEmail = findViewById(R.id.edtEmail)
        edtSenha = findViewById(R.id.edtSenha)
        edtNota = findViewById(R.id.edtNota)
        rvTarefas = findViewById(R.id.rvTarefas)
        layoutLogin = findViewById(R.id.layoutLogin)
        layoutTarefas = findViewById(R.id.layoutTarefas)

        configurarRecyclerView()

// Inicialização nativa via propriedades delegadas do Kotlin
        auth = Firebase.auth
        database = Firebase.database
        configurarAcoesAuth()
        configurarEscritaDatabase()

        if (auth.currentUser != null) {
            irParaTarefas()
        }
    }

    private fun irParaTarefas() {
        layoutLogin.visibility = View.GONE
        layoutTarefas.visibility = View.VISIBLE
        escutarDadosNoBanco()
    }

    private fun configurarRecyclerView() {
        adapter = TarefaAdapter(
            listaTarefas,
            onUpdate = { tarefa -> atualizarTarefa(tarefa) },
            onDelete = { tarefa -> excluirTarefa(tarefa) }
        )
        rvTarefas.layoutManager = LinearLayoutManager(this)
        rvTarefas.adapter = adapter
    }

    private fun configurarAcoesAuth() {
        findViewById<Button>(R.id.btnCadastrar).setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val senha = edtSenha.text.toString().trim()
            if (email.isEmpty() || senha.isEmpty()) return@setOnClickListener
            if (senha.length < 6) {
                Toast.makeText(this, "senha deve ter pelo menos 6 digitos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
// API NATIVA DE CRIPTOGRAFIA E CRIAÇÃO DE USUÁRIOS
            auth.createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "sucesso! uid: ${auth.currentUser?.uid}",
                            Toast.LENGTH_SHORT
                        ).show()
                        irParaTarefas()
                    } else {
                        Toast.makeText(this, "erro: ${task.exception?.message}", Toast.LENGTH_LONG)
                            .show()
                    }
                }
        }
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val senha = edtSenha.text.toString().trim()
            if (email.isEmpty() || senha.isEmpty()) return@setOnClickListener
            auth.signInWithEmailAndPassword(email, senha).addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "login ok: ${auth.currentUser?.email}", Toast.LENGTH_SHORT)
                        .show()
                    irParaTarefas()
                } else {
                    Toast.makeText(this, "erro no login", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun configurarEscritaDatabase() {
        findViewById<Button>(R.id.btnSalvarNota).setOnClickListener {
            val usuarioAtual = auth.currentUser
            val textoNota = edtNota.text.toString().trim()
// Bloqueio de Segurança Local preventivo
            if (usuarioAtual == null) {
                Toast.makeText(this, "faca login primeiro!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (textoNota.isEmpty()) return@setOnClickListener
// Monta o caminho estrutural na nuvem JSON: /usuarios/{UID_DO_USUARIO}/nota_pessoal
            val nodeTarefas = database.getReference("usuarios").child(usuarioAtual.uid).child("tarefas")
            val idTarefa = nodeTarefas.push().key ?: return@setOnClickListener
            val novaTarefa = Tarefa(id = idTarefa, nome = textoNota, concluida = false)

            nodeTarefas.child(idTarefa).setValue(novaTarefa)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "sincronizado em tempo real com a nuvem!",
                        Toast.LENGTH_SHORT
                    ).show()
                    edtNota.text.clear()
                }
        }
    }

    private fun escutarDadosNoBanco() {
        val uid = auth.currentUser?.uid ?: return
        database.getReference("usuarios").child(uid).child("tarefas")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val listaTemp = mutableListOf<Tarefa>()
                    for (item in snapshot.children) {
                        val t = item.getValue(Tarefa::class.java)
                        if (t != null) {
                            listaTemp.add(t)
                        }
                    }
                    adapter.atualizarLista(listaTemp)
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun atualizarTarefa(tarefa: Tarefa) {
        val uid = auth.currentUser?.uid ?: return
        val id = tarefa.id ?: return
        database.getReference("usuarios").child(uid).child("tarefas").child(id)
            .child("concluida").setValue(tarefa.concluida)
    }

    private fun excluirTarefa(tarefa: Tarefa) {
        val uid = auth.currentUser?.uid ?: return
        val id = tarefa.id ?: return
        database.getReference("usuarios").child(uid).child("tarefas").child(id)
            .removeValue()
    }
}
