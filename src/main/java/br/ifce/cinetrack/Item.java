package br.ifce.cinetrack;

/** Item exibido nos seletores de usuário, gênero e filme. */
public class Item {
    public final int id;
    public final String nome;

    public Item(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
