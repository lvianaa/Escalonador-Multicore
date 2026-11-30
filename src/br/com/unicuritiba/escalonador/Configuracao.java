package br.com.unicuritiba.escalonador;

/**
 * Parâmetros da simulação. Os valores padrão são os mesmos do Main do
 * repositório do professor (duração 1000, execução 2–12, prioridade 1–5,
 * semente 20261107).
 */
public class Configuracao implements Cloneable {

    /** Regra comum da atividade: quantum fixo de 4 unidades de tempo. */
    public static final int QUANTUM = 4;

    public int duracao = 1000;
    public int execucaoMin = 2;
    public int execucaoMax = 12;
    public int prioridadeMin = 1;
    public int prioridadeMax = 5;
    public String perfil = "moderate";   // light | moderate | heavy | burst
    public long semente = 20261107L;

    /** Máximo de processos admitidos ao mesmo tempo (fila de prontos + em execução). */
    public int limiteAdmitidos = 10;

    /** true: prioridade 1 é a mais importante; false: o maior número é o mais importante. */
    public boolean menorNumeroEhMaisPrioritario = true;

    /** Nome da estratégia (ver Estrategias.criar). */
    public String estrategia = "Escore Adaptativo";

    // Pesos da estratégia Escore Adaptativo (podem ser alterados na apresentação)
    public double pesoPrioridade = 3.0;
    public double pesoTempoRestante = 1.0;
    public double pesoEnvelhecimento = 0.5;

    /** Escore Adaptativo: usar o escore também para escolher quem sai da fila externa. */
    public boolean admissaoPorEscore = true;

    @Override
    public Configuracao clone() {
        try {
            return (Configuracao) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /** Nível de prioridade normalizado: 0 = mais importante, (max-min) = menos importante. */
    public int nivelPrioridade(int prioridade) {
        return menorNumeroEhMaisPrioritario
                ? prioridade - prioridadeMin
                : prioridadeMax - prioridade;
    }
}
