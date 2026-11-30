package br.com.unicuritiba.escalonador.estrategia;

import java.util.List;

import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;

/**
 * Linha de base para comparação: Round Robin clássico.
 * Ignora prioridade e tempo; pega sempre o primeiro da fila de prontos
 * (quem volta do quantum entra no fim da fila).
 */
public class RoundRobinFifo implements Estrategia {

    @Override
    public String nome() {
        return "Round Robin (base)";
    }

    @Override
    public Processo selecionar(List<Processo> prontos, Nucleo nucleo, int instante) {
        // Sempre o primeiro da fila (ordem de chegada na fila de prontos)
        return prontos.isEmpty() ? null : prontos.get(0);
    }
}
