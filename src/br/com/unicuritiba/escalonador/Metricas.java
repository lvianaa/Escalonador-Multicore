package br.com.unicuritiba.escalonador;

import java.util.List;

/** Indicadores de desempenho calculados a partir do estado do sistema. */
public class Metricas {

    // Obrigatórios
    public int gerados;
    public int admitidos;
    public int finalizados;
    public int aguardandoAdmissao;
    public double esperaMedia;          // (conclusão - chegada - execução), média dos finalizados
    public double conclusaoMedia;       // (conclusão - chegada), média dos finalizados
    public double[] utilizacao = new double[SistemaOperacional.NUM_NUCLEOS];
    public int fimGeracao;              // instante em que o gerador para de gerar
    public int instanteFinal;           // relógio atual (ou final, se concluída)
    public int tempoPosGeracao;         // tempo para esvaziar o sistema depois do fim da geração
    public boolean concluida;

    // Complementares
    public double respostaMedia;        // (primeira execução - chegada)
    public double esperaAdmissaoMedia;
    public double esperaProntosMedia;
    public int esperaMaxima;
    public int conclusaoMaxima;
    public int despachos;
    public int preempcoes;
    public int maxFilaExterna;
    public int externaNoFimGeracao;
    public int pendentesNoFimGeracao;
    public double vazao;                // processos finalizados por unidade de tempo

    /** Conclusão média e espera média por nível de prioridade (índice = prioridade). */
    public double[] conclusaoPorPrioridade;
    public double[] esperaPorPrioridade;
    public int[] qtdPorPrioridade;

    public static Metricas calcular(SistemaOperacional so) {
        Metricas m = new Metricas();
        Configuracao cfg = so.getConfiguracao();
        List<Processo> fin = so.getFinalizados();

        m.gerados = so.getTodos().size();
        m.admitidos = so.getTotalAdmitidos();
        m.finalizados = fin.size();
        m.aguardandoAdmissao = so.getTamanhoFilaExterna();
        m.instanteFinal = so.getRelogio();
        m.fimGeracao = cfg.duracao;
        m.concluida = so.isConcluida();
        m.tempoPosGeracao = Math.max(0, m.instanteFinal - m.fimGeracao);
        m.despachos = so.getDespachos();
        m.preempcoes = so.getPreempcoes();
        m.maxFilaExterna = so.getMaxFilaExterna();
        m.externaNoFimGeracao = so.getExternaNoFimGeracao();
        m.pendentesNoFimGeracao = so.getPendentesNoFimGeracao();

        for (int i = 0; i < so.getNucleos().length; i++) {
            m.utilizacao[i] = m.instanteFinal == 0 ? 0
                    : (double) so.getNucleos()[i].getTempoOcupado() / m.instanteFinal;
        }

        int nPrio = cfg.prioridadeMax + 1;
        m.conclusaoPorPrioridade = new double[nPrio];
        m.esperaPorPrioridade = new double[nPrio];
        m.qtdPorPrioridade = new int[nPrio];

        long somaEsp = 0, somaConc = 0, somaResp = 0, somaAdm = 0, somaPr = 0;
        for (Processo p : fin) {
            somaEsp += p.getTempoEspera();
            somaConc += p.getTempoConclusao();
            somaResp += p.getTempoResposta();
            somaAdm += p.getEsperaAdmissao();
            somaPr += p.getEsperaProntos();
            m.esperaMaxima = Math.max(m.esperaMaxima, p.getTempoEspera());
            m.conclusaoMaxima = Math.max(m.conclusaoMaxima, p.getTempoConclusao());
            if (p.prioridade >= 0 && p.prioridade < nPrio) {
                m.conclusaoPorPrioridade[p.prioridade] += p.getTempoConclusao();
                m.esperaPorPrioridade[p.prioridade] += p.getTempoEspera();
                m.qtdPorPrioridade[p.prioridade]++;
            }
        }
        int n = fin.size();
        if (n > 0) {
            m.esperaMedia = (double) somaEsp / n;
            m.conclusaoMedia = (double) somaConc / n;
            m.respostaMedia = (double) somaResp / n;
            m.esperaAdmissaoMedia = (double) somaAdm / n;
            m.esperaProntosMedia = (double) somaPr / n;
        }
        for (int i = 0; i < nPrio; i++) {
            if (m.qtdPorPrioridade[i] > 0) {
                m.conclusaoPorPrioridade[i] /= m.qtdPorPrioridade[i];
                m.esperaPorPrioridade[i] /= m.qtdPorPrioridade[i];
            }
        }
        m.vazao = m.instanteFinal == 0 ? 0 : (double) n / m.instanteFinal;
        return m;
    }
}
