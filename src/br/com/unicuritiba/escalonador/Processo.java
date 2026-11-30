package br.com.unicuritiba.escalonador;

import br.com.unicuritiba.simulador.ProcessGenerator;

/**
 * Bloco de controle de processo (PCB) do sistema operacional simulado.
 * Envolve o processo criado pelo gerador do professor e guarda os dados
 * que o escalonador e os indicadores precisam.
 */
public class Processo {

    public enum Estado { AGUARDANDO_ADMISSAO, PRONTO, EXECUTANDO, FINALIZADO }

    /** Processo original vindo do gerador (o campo remainingTime é mantido sincronizado). */
    public final ProcessGenerator.Process origem;

    public final String id;
    public final int numero;          // parte numérica do id (P17 -> 17), usada em desempates e cores
    public final int chegada;
    public final int execucao;
    public final int prioridade;

    private int restante;
    Estado estado = Estado.AGUARDANDO_ADMISSAO;

    int instanteAdmissao = -1;
    int primeiraExecucao = -1;
    int conclusao = -1;

    /** Instante em que entrou (ou voltou) para a fila de prontos pela última vez. */
    int entradaNaFilaProntos = -1;

    int esperaAdmissao;   // unidades de tempo na fila externa
    int esperaProntos;    // unidades de tempo na fila de prontos

    int quantumUsado;     // unidades executadas no quantum atual
    int ultimoNucleo = -1;
    int preempcoes;       // vezes que voltou à fila por fim de quantum

    public Processo(ProcessGenerator.Process p) {
        this.origem = p;
        this.id = p.id;
        this.numero = extrairNumero(p.id);
        this.chegada = p.arrivalTime;
        this.execucao = p.executionTime;
        this.prioridade = p.priority;
        this.restante = p.remainingTime;
    }

    private static int extrairNumero(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return Math.abs(id.hashCode());
        }
    }

    void executarUmaUnidade() {
        restante--;
        quantumUsado++;
        origem.remainingTime = restante;
    }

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

    /** Tempo de conclusão (turnaround): finalização - chegada. */
    public int getTempoConclusao() { return conclusao - chegada; }

    /** Tempo de espera total: tudo que não foi execução (fila externa + fila de prontos). */
    public int getTempoEspera() { return conclusao - chegada - execucao; }

    /** Tempo de resposta: primeira vez em CPU - chegada. */
    public int getTempoResposta() { return primeiraExecucao - chegada; }

    @Override
    public String toString() {
        return id + " (prio " + prioridade + ", rest " + restante + "/" + execucao + ")";
    }
}
