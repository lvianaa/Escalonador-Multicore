package br.com.unicuritiba.escalonador.estrategia;

import java.util.List;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;

/**
 * Linha de base para comparação: prioridade pura (sem envelhecimento e sem
 * olhar o tempo restante). Empate pela ordem da fila (FIFO).
 */
public class PrioridadeEstatica implements Estrategia {

    private final Configuracao cfg;

    public PrioridadeEstatica(Configuracao cfg) {
        this.cfg = cfg;
    }

    @Override
    public String nome() {
        return "Prioridade estática (base)";
    }

    @Override
    public double escore(Processo p, int instante) {
        return cfg.nivelPrioridade(p.prioridade);
    }

    @Override
    public Processo selecionar(List<Processo> prontos, Nucleo nucleo, int instante) {
        Processo melhor = null;
        for (Processo p : prontos) {
            if (melhor == null
                    || cfg.nivelPrioridade(p.prioridade) < cfg.nivelPrioridade(melhor.prioridade)) {
                melhor = p;
            }
        }
        return melhor;
    }
}
