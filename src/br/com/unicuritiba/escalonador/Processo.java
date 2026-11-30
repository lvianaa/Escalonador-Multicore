package br.com.unicuritiba.escalonador;

import br.com.unicuritiba.simulador.ProcessGenerator;

/**
 * Bloco de controle de processo (PCB) do sistema operacional simulado.
 * Envolve o processo criado pelo gerador do professor e guarda os dados
 * que o escalonador e os indicadores precisam.
 *
 * EXPLICAÇÃO: o gerador do professor cria um objeto simples com id, chegada,
 * execução e prioridade. Esta classe "embrulha" esse objeto e acrescenta o
 * que o sistema operacional precisa controlar: em que estado o processo está,
 * quanto falta executar, quanto já usou do quantum, em qual CPU rodou por
 * último e os instantes usados para calcular os indicadores.
 */
public class Processo {

    // Os 4 estados possíveis de um processo no nosso sistema:
    // AGUARDANDO_ADMISSAO = na fila externa | PRONTO = na fila de prontos
    // EXECUTANDO = em uma CPU | FINALIZADO = terminou
    public enum Estado { AGUARDANDO_ADMISSAO, PRONTO, EXECUTANDO, FINALIZADO }

    /** Processo original vindo do gerador (o campo remainingTime é mantido sincronizado). */
    public final ProcessGenerator.Process origem;

    // ---- Dados que vêm do gerador do professor (nunca mudam) ----
    public final String id;
    public final int numero;          // parte numérica do id (P17 -> 17), usada em desempates e cores
    public final int chegada;
    public final int execucao;
    public final int prioridade;

    // ---- Dados de controle (mudam durante a simulação) ----
    private int restante;             // quanto tempo de CPU ainda falta
    Estado estado = Estado.AGUARDANDO_ADMISSAO;

    // Instantes importantes, usados nos indicadores (-1 = ainda não aconteceu)
    int instanteAdmissao = -1;
    int primeiraExecucao = -1;
    int conclusao = -1;

    // Usado no ENVELHECIMENTO: a espera atual na fila é "agora - entradaNaFilaProntos".
    /** Instante em que entrou (ou voltou) para a fila de prontos pela última vez. */
    int entradaNaFilaProntos = -1;

    int esperaAdmissao;   // unidades de tempo na fila externa
    int esperaProntos;    // unidades de tempo na fila de prontos

    int quantumUsado;     // unidades executadas no quantum atual
    int ultimoNucleo = -1; // CPU em que executou por último (usado na AFINIDADE)
    int preempcoes;       // vezes que voltou à fila por fim de quantum

    // Construtor: copia os dados do processo criado pelo gerador do professor.
    public Processo(ProcessGenerator.Process p) {
        this.origem = p;
        this.id = p.id;
        this.numero = extrairNumero(p.id);
        this.chegada = p.arrivalTime;
        this.execucao = p.executionTime;
        this.prioridade = p.priority;
        this.restante = p.remainingTime;
    }

    // Transforma "P17" em 17 (usado no último critério de desempate e nas cores).
    private static int extrairNumero(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return Math.abs(id.hashCode());
        }
    }

    // Chamado pela CPU a cada unidade de tempo: falta 1 a menos e o quantum
    // usado aumenta 1. Também atualiza o objeto original do gerador.
    void executarUmaUnidade() {
        restante--;
        quantumUsado++;
        origem.remainingTime = restante;
    }

    // ---- Métodos de consulta (getters), usados pela tela e pelos indicadores ----
    public int getRestante() { return restante; }
    public Estado getEstado() { return estado; }
    public int getInstanteAdmissao() { return instanteAdmissao; }
    public int getPrimeiraExecucao() { return primeiraExecucao; }
    public int getConclusao() { return conclusao; }
    public int getEntradaNaFilaProntos() { return entradaNaFilaProntos; }
    public int getEsperaAdmissao() { return esperaAdmissao; }
    public int getEsperaProntos() { return esperaProntos; }
    public int getQuantumUsado() { return quantumUsado; }
    public int getUltimoNucleo() { return ultimoNucleo; }
    public int getPreempcoes() { return preempcoes; }

    // ---- Cálculo dos tempos usados nos indicadores ----
    // Exemplo: P6 chegou em 15, precisava de 5 e terminou em 21.
    //   conclusão = 21 - 15 = 6 | espera = 21 - 15 - 5 = 1

    /** Tempo de conclusão (turnaround): finalização - chegada. */
    public int getTempoConclusao() { return conclusao - chegada; }

    /** Tempo de espera total: tudo que não foi execução (fila externa + fila de prontos). */
    public int getTempoEspera() { return conclusao - chegada - execucao; }

    /** Tempo de resposta: primeira vez em CPU - chegada. */
    public int getTempoResposta() { return primeiraExecucao - chegada; }

    // Texto usado quando o processo aparece no log de eventos.
    @Override
    public String toString() {
        return id + " (prio " + prioridade + ", rest " + restante + "/" + execucao + ")";
    }
}
