package br.com.unicuritiba.escalonador;

/**
 * Parâmetros da simulação. Os valores padrão são os mesmos do Main do
 * repositório do professor (duração 1000, execução 2–12, prioridade 1–5,
 * semente 20261107).
 *
 * EXPLICAÇÃO: esta classe é o "painel de controle" do projeto. Tudo o que
 * pode ser ajustado (gerador, limite, estratégia e pesos) fica aqui em um
 * só lugar. A tela (painel da esquerda) apenas preenche estes campos.
 */
public class Configuracao implements Cloneable {

    // ------------------------------------------------------------------
    // QUANTUM: tempo máximo que um processo fica seguido na CPU.
    // É "static final" (constante) porque a regra é comum a todas as
    // equipes. Para testar outro valor, basta trocar o 4 aqui.
    // ------------------------------------------------------------------
    /** Regra comum da atividade: quantum fixo de 4 unidades de tempo. */
    public static final int QUANTUM = 4;

    // ------------------------------------------------------------------
    // PARÂMETROS DO GERADOR DO PROFESSOR
    // São repassados para o ProcessGenerator quando a simulação começa.
    // duracao: até que instante o gerador cria processos.
    // execucaoMin/Max: faixa sorteada do tempo de CPU de cada processo.
    // prioridadeMin/Max: faixa sorteada da prioridade.
    // perfil: ritmo de chegada (baixa, moderada, alta ou picos).
    // semente: com a mesma semente saem sempre os mesmos processos.
    // ------------------------------------------------------------------
    public int duracao = 1000;
    public int execucaoMin = 2;
    public int execucaoMax = 12;
    public int prioridadeMin = 1;
    public int prioridadeMax = 5;
    public String perfil = "moderate";   // light | moderate | heavy | burst
    public long semente = 20261107L;

    // LIMITE DE ADMITIDOS: quantos processos podem estar DENTRO do sistema
    // (fila de prontos + CPUs). Quem chega com o limite cheio espera na
    // fila externa.
    /** Máximo de processos admitidos ao mesmo tempo (fila de prontos + em execução). */
    public int limiteAdmitidos = 10;

    // Qual número de prioridade é o mais importante. O gerador não define,
    // então adotamos 1 = mais alta e deixamos como opção na tela.
    /** true: prioridade 1 é a mais importante; false: o maior número é o mais importante. */
    public boolean menorNumeroEhMaisPrioritario = true;

    /** Nome da estratégia (ver Estrategias.criar). */
    public String estrategia = "Escore Adaptativo";

    // ------------------------------------------------------------------
    // PESOS DA NOSSA FÓRMULA (Escore Adaptativo):
    //   escore = pesoPrioridade × nível de prioridade
    //          + pesoTempoRestante × tempo que falta
    //          − pesoEnvelhecimento × tempo esperando na fila
    // O menor escore executa primeiro.
    // ------------------------------------------------------------------
    // Pesos da estratégia Escore Adaptativo (podem ser alterados na apresentação)
    public double pesoPrioridade = 3.0;
    public double pesoTempoRestante = 1.0;
    public double pesoEnvelhecimento = 0.5;

    // Se true, a fila externa também usa o escore para decidir quem entra
    // quando abre uma vaga. Se false, entra por ordem de chegada (FIFO).
    /** Escore Adaptativo: usar o escore também para escolher quem sai da fila externa. */
    public boolean admissaoPorEscore = true;

    // Cria uma cópia da configuração (usada para rodar vários cenários
    // sem que um altere o outro).
    @Override
    public Configuracao clone() {
        try {
            return (Configuracao) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    // Converte a prioridade do gerador (1 a 5) em um "nível" usado na fórmula:
    // 0 = mais importante ... 4 = menos importante.
    // Exemplo com prioridade 1 = mais alta: prioridade 1 -> nível 0, prioridade 5 -> nível 4.
    /** Nível de prioridade normalizado: 0 = mais importante, (max-min) = menos importante. */
    public int nivelPrioridade(int prioridade) {
        return menorNumeroEhMaisPrioritario
                ? prioridade - prioridadeMin
                : prioridadeMax - prioridade;
    }
}
