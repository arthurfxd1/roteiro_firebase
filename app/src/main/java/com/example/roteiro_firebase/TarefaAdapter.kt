package com.example.roteiro_firebase

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TarefaAdapter(
    private val lista: MutableList<Tarefa>,
    private val onUpdate: (Tarefa) -> Unit,
    private val onDelete: (Tarefa) -> Unit
) : RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder>() {

    class TarefaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView = view.findViewById(R.id.tvNomeTarefa)
        val cbConcluida: CheckBox = view.findViewById(R.id.cbConcluida)
        val ivExcluir: ImageView = view.findViewById(R.id.ivExcluir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarefaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarefa, parent, false)
        return TarefaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TarefaViewHolder, position: Int) {
        val tarefa = lista[position]
        holder.tvNome.text = tarefa.nome
        holder.cbConcluida.isChecked = tarefa.concluida

        if (tarefa.concluida) {
            holder.tvNome.paintFlags = holder.tvNome.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvNome.paintFlags = holder.tvNome.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.cbConcluida.setOnClickListener {
            tarefa.concluida = holder.cbConcluida.isChecked
            onUpdate(tarefa)
        }

        holder.ivExcluir.setOnClickListener {
            onDelete(tarefa)
        }
    }

    override fun getItemCount() = lista.size

    fun atualizarLista(novaLista: List<Tarefa>) {
        lista.clear()
        lista.addAll(novaLista)
        notifyDataSetChanged()
    }
}