package com.example.roteiro_firebase

// classe para representar uma tarefa no banco de dados
class Tarefa {
    var id: String? = null
    var nome: String? = null
    var concluida: Boolean = false

    // o firebase precisa de um construtor vazio
    constructor()

    constructor(id: String?, nome: String?, concluida: Boolean) {
        this.id = id
        this.nome = nome
        this.concluida = concluida
    }
}