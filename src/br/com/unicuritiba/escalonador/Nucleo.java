package br.com.unicuritiba.escalonador;

import java.util.ArrayList;
import java.util.List;

/**
 * Um núcleo de processamento (CPU). Executa no máximo um processo por vez.
 *
 * EXPLICAÇÃO: cada CPU guarda qual processo está executando agora, quanto
 * tempo ficou ocupada (para calcular a utilização) e a sua linha do tempo,
 * que é o que aparece no gráfico de Gantt.
 */
public class Nucleo {

    public final int indice;      // 0 = CPU 1, 1 = CPU 2
    public final String nome;

    private Processo atual;       // processo executando agora (null = CPU livre/ociosa)
    private int tempoOcupado;     // unidades de tempo em que executou algo (utilização)

    // Uma posição por instante: qual processo esta CPU executou naquele instante.
    // É a partir disso que o Gantt é desenhado e que a validação confere tudo.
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

    // Coloca um processo na CPU. Se ela já estiver ocupada, é um erro:
    // garante a regra "cada núcleo executa apenas um processo por vez".
    void carregar(Processo p) {
        if (atual != null) {
            throw new IllegalStateException(nome + " já está ocupada com " + atual.id);
        }
        atual = p;
    }

    // Tira o processo da CPU (porque terminou ou porque acabou o quantum).
    Processo liberar() {
        Processo p = atual;
        atual = null;
        return p;
    }

    // Anota na linha do tempo o que a CPU fez neste instante.
    // Se estava ocupada, também soma 1 no tempo ocupado.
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
