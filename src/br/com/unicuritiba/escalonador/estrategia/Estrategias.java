package br.com.unicuritiba.escalonador.estrategia;

import br.com.unicuritiba.escalonador.Configuracao;

/** Fábrica das estratégias disponíveis. */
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
