package br.com.unicuritiba.escalonador;

import java.util.ArrayList;
import java.util.List;

/** Um núcleo de processamento (CPU). Executa no máximo um processo por vez. */
public class Nucleo {

    public final int indice;      // 0 = CPU 1, 1 = CPU 2
    public final String nome;

    private Processo atual;
    private int tempoOcupado;

    /** Linha do tempo: para cada instante t, o número do processo executado (0 = ocioso). */
    private final List<Integer> linhaDoTempo = new ArrayList<>();
    private final List<String> idsLinhaDoTempo = new ArrayList<>();

    public Nucleo(int indice) {
        this.indice = indice;
        this.nome = "CPU " + (indice + 1);
    }

    public boolean isLivre() { return atual == null; }
    public Processo getAtual() { return atual; }
    public int getTempoOcupado() { return tempoOcupado; }
    public List<Integer> getLinhaDoTempo() { return linhaDoTempo; }
    public List<String> getIdsLinhaDoTempo() { return idsLinhaDoTempo; }

    void carregar(Processo p) {
        if (atual != null) {
            throw new IllegalStateException(nome + " já está ocupada com " + atual.id);
        }
        atual = p;
    }

    Processo liberar() {
        Processo p = atual;
        atual = null;
        return p;
    }

    void registrarInstante() {
        if (atual == null) {
            linhaDoTempo.add(0);
            idsLinhaDoTempo.add(null);
        } else {
            linhaDoTempo.add(atual.numero);
            idsLinhaDoTempo.add(atual.id);
            tempoOcupado++;
        }
    }
}
