package br.com.unicuritiba.escalonador.estrategia;

import java.util.List;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;

/**
 * Estratégia própria da equipe: "Escore Adaptativo".
 *
 * Cada processo pronto recebe um escore (quanto MENOR, mais cedo ele executa):
 *
 *   escore = Pp * nivelPrioridade + Pt * tempoRestante - Pe * esperaAtual
 *
 *   nivelPrioridade : 0 para a prioridade mais importante, até 4 para a menos importante
 *   tempoRestante   : unidades de CPU que faltam (favorece processos curtos, como no SRTF)
 *   esperaAtual     : tempo desde que entrou/voltou para a fila de prontos (envelhecimento,
 *                     impede que processos longos ou pouco prioritários esperem para sempre)
 *
 * Pesos padrão: Pp = 3, Pt = 1, Pe = 0,5. Ou seja, um nível de prioridade "vale" 3 unidades
 * de tempo restante, e cada 2 unidades de espera descontam 1 ponto.
 *
 * Admissão: quando abre vaga, o mesmo escore é aplicado à fila externa, usando o
 * tempo de execução e a espera desde a chegada. Como a espera desconta 0,5 por
 * unidade, a diferença máxima entre dois processos (3*4 + 1*10 = 22 pontos) é
 * compensada por 44 unidades de espera: um processo pode ser "ultrapassado" no
 * máximo por quem chegou até ~44 unidades depois dele. Isso dá preferência a
 * processos curtos e prioritários sem causar inanição. Pode ser desligado
 * (admissão FIFO) em Configuracao.admissaoPorEscore.
 *
 * Desempate (nessa ordem):
 *   1. maior prioridade;
 *   2. menor tempo restante;
 *   3. afinidade: processo que executou por último neste mesmo núcleo;
 *   4. chegada mais antiga;
 *   5. menor número de identificação.
 */
public class EscoreAdaptativo implements Estrategia {

    private final Configuracao cfg;

    public EscoreAdaptativo(Configuracao cfg) {
        this.cfg = cfg;
    }

    @Override
    public String nome() {
        return "Escore Adaptativo";
    }

    @Override
    public double escore(Processo p, int instante) {
        int espera = Math.max(0, instante - p.getEntradaNaFilaProntos());
        return cfg.pesoPrioridade * cfg.nivelPrioridade(p.prioridade)
                + cfg.pesoTempoRestante * p.getRestante()
                - cfg.pesoEnvelhecimento * espera;
    }

    /** Escore de um processo que ainda está na fila externa. */
    @Override
    public double escoreAdmissao(Processo p, int instante) {
        if (!cfg.admissaoPorEscore) return Double.NaN;
        int espera = Math.max(0, instante - p.chegada);
        return cfg.pesoPrioridade * cfg.nivelPrioridade(p.prioridade)
                + cfg.pesoTempoRestante * p.execucao
                - cfg.pesoEnvelhecimento * espera;
    }

    @Override
    public Processo selecionarAdmissao(List<Processo> filaExterna, int instante) {
        if (!cfg.admissaoPorEscore) {
            return filaExterna.isEmpty() ? null : filaExterna.get(0);
        }
        Processo melhor = null;
        double melhorEscore = 0;
        for (Processo p : filaExterna) {
            double e = escoreAdmissao(p, instante);
            if (melhor == null || e < melhorEscore - 1e-9
                    || (Math.abs(e - melhorEscore) <= 1e-9 && p.chegada < melhor.chegada)) {
                melhor = p;
                melhorEscore = e;
            }
        }
        return melhor;
    }

    @Override
    public Processo selecionar(List<Processo> prontos, Nucleo nucleo, int instante) {
        Processo melhor = null;
        double melhorEscore = 0;
        for (Processo p : prontos) {
            double e = escore(p, instante);
            if (melhor == null || compara(p, e, melhor, melhorEscore, nucleo) < 0) {
                melhor = p;
                melhorEscore = e;
            }
        }
        return melhor;
    }

    private int compara(Processo a, double ea, Processo b, double eb, Nucleo nucleo) {
        if (Math.abs(ea - eb) > 1e-9) return Double.compare(ea, eb);
        int c = Integer.compare(cfg.nivelPrioridade(a.prioridade), cfg.nivelPrioridade(b.prioridade));
        if (c != 0) return c;
        c = Integer.compare(a.getRestante(), b.getRestante());
        if (c != 0) return c;
        boolean afA = a.getUltimoNucleo() == nucleo.indice;
        boolean afB = b.getUltimoNucleo() == nucleo.indice;
        if (afA != afB) return afA ? -1 : 1;
        c = Integer.compare(a.chegada, b.chegada);
        if (c != 0) return c;
        return Integer.compare(a.numero, b.numero);
    }
}
