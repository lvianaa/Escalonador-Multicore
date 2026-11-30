package br.com.unicuritiba.escalonador.estrategia;

import br.com.unicuritiba.escalonador.Configuracao;

/**
 * Fábrica das estratégias disponíveis.
 *
 * EXPLICAÇÃO: recebe o nome escolhido no combo "Estratégia" da tela e cria o
 * objeto correspondente. Para acrescentar uma estratégia nova: criar a classe,
 * colocar o nome em NOMES e um "case" em criar().
 */
public final class Estrategias {

    public static final String[] NOMES = {
        "Escore Adaptativo",
        "Round Robin (base)",
        "Prioridade estática (base)"
    };

    private Estrategias() { }

    public static Estrategia criar(Configuracao cfg) {
        switch (cfg.estrategia) {
            case "Round Robin (base)":
                return new RoundRobinFifo();
            case "Prioridade estática (base)":
                return new PrioridadeEstatica(cfg);
            case "Escore Adaptativo":
            default:
                return new EscoreAdaptativo(cfg);
        }
    }
}
