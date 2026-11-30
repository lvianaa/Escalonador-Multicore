package br.com.unicuritiba.escalonador.estrategia;

import java.util.List;

import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;

/**
 * Contrato de uma estratégia de escalonamento.
 *
 * EXPLICAÇÃO: é uma "interface": diz quais métodos toda estratégia precisa ter.
 * O SistemaOperacional só conversa com esta interface, por isso dá para trocar
 * entre a nossa estratégia, o Round Robin e a prioridade estática na tela.
 */
public interface Estrategia {

    String nome();

    /**
     * Escolhe, na fila de prontos, o processo que deve ocupar o núcleo livre.
     * Não remove o processo da fila (o sistema operacional faz isso).
     */
    Processo selecionar(List<Processo> prontos, Nucleo nucleoLivre, int instante);

    /**
     * Escolhe qual processo da fila externa será admitido quando abrir uma vaga.
     * Padrão: ordem de chegada (FIFO).
     */
    default Processo selecionarAdmissao(List<Processo> filaExterna, int instante) {
        return filaExterna.isEmpty() ? null : filaExterna.get(0);
    }

    /** Escore usado para admissão (exibido na fila externa). NaN se a admissão é FIFO. */
    default double escoreAdmissao(Processo p, int instante) {
        return Double.NaN;
    }

    /** Valor usado pela estratégia para ordenar (exibido na interface). NaN se não se aplica. */
    default double escore(Processo p, int instante) {
        return Double.NaN;
    }
}
