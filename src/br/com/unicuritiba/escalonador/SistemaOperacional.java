package br.com.unicuritiba.escalonador;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import br.com.unicuritiba.escalonador.estrategia.Estrategia;
import br.com.unicuritiba.escalonador.estrategia.Estrategias;
import br.com.unicuritiba.simulador.ProcessGenerator;

/**
 * Sistema operacional simulado com dois núcleos.
 *
 * Cada chamada a {@link #passo()} avança o relógio em 1 unidade de tempo:
 *   1. recebe do gerador os processos que chegaram no instante t (fila externa);
 *   2. admite processos enquanto houver vaga (limite de admitidos);
 *   3. cada núcleo livre pede à estratégia o próximo processo da fila de prontos;
 *   4. os dois núcleos executam 1 unidade em paralelo;
 *   5. ao fim da unidade: processo com tempo restante 0 é finalizado e libera o
 *      núcleo; processo que completou o quantum (4) volta para a fila de prontos
 *      e o núcleo é reavaliado no próximo instante.
 *
 * EXPLICAÇÃO: esta é a classe central do projeto, o "sistema operacional".
 * Ela tem o relógio, as filas e as CPUs, e a cada unidade de tempo faz os
 * passos acima. Quem decide QUAL processo vai para a CPU não é esta classe,
 * e sim a estratégia (pasta estrategia/). Assim dá para trocar a estratégia
 * sem mexer aqui.
 */
public class SistemaOperacional {

    // Quantidade de CPUs. O enunciado pede 2. Trocando só este número, a tela,
    // o Gantt e a validação se ajustam (testado com 3).
    public static final int NUM_NUCLEOS = 2;

    private final Configuracao cfg;
    private final Estrategia estrategia;
    private final ProcessGenerator gerador;

    private int relogio = 0;          // relógio da simulação (instante atual)

    // ---- As estruturas do sistema operacional ----
    // filaExterna: processos que chegaram, mas ainda não têm vaga (fila de admissão)
    // filaProntos: processos admitidos esperando uma CPU
    // nucleos:     as CPUs (CPU 1 e CPU 2)
    // finalizados: processos que já terminaram
    // todos:       todos os processos gerados (usado na validação)
    private final List<Processo> filaExterna = new ArrayList<>();
    private final List<Processo> filaProntos = new ArrayList<>();
    private final Nucleo[] nucleos = new Nucleo[NUM_NUCLEOS];
    private final List<Processo> finalizados = new ArrayList<>();
    private final List<Processo> todos = new ArrayList<>();

    private int totalAdmitidos = 0;
    private int despachos = 0;        // trocas de contexto (processo colocado em uma CPU)
    private int preempcoes = 0;       // fins de quantum sem terminar
    private int ultimaChegada = -1;
    private int maxFilaExterna = 0;
    private int externaNoFimGeracao = -1;   // fila externa no instante em que a geração termina
    private int pendentesNoFimGeracao = -1; // externa + prontos + em execução nesse instante

    // Log de eventos mostrado na aba "Log de eventos" da tela (guarda os 300 mais recentes).
    private final Deque<String> eventos = new ArrayDeque<>();
    private static final int MAX_EVENTOS = 300;
    private boolean registrarEventos = true;

    // ------------------------------------------------------------------
    // CONSTRUTOR: monta o sistema antes da simulação começar.
    // 1) copia a configuração; 2) cria a estratégia escolhida;
    // 3) cria o GERADOR DO PROFESSOR com os parâmetros da tela;
    // 4) cria as CPUs; 5) prepara o instante 0.
    // ------------------------------------------------------------------
    public SistemaOperacional(Configuracao cfg) {
        this.cfg = cfg.clone();
        this.estrategia = Estrategias.criar(this.cfg);
        this.gerador = new ProcessGenerator(
                this.cfg.duracao,
                this.cfg.execucaoMin, this.cfg.execucaoMax,
                this.cfg.prioridadeMin, this.cfg.prioridadeMax,
                this.cfg.perfil,
                this.cfg.semente);
        for (int i = 0; i < NUM_NUCLEOS; i++) {
            nucleos[i] = new Nucleo(i);
        }
        preparar(0);
    }

    public void setRegistrarEventos(boolean b) { this.registrarEventos = b; }

    // ------------------------------------------------------------------ ciclo

    /**
     * Avança a simulação em 1 unidade de tempo. Retorna false se já terminou.
     *
     * Entre duas chamadas, o estado exibido corresponde ao instante {@code relogio}
     * já preparado: chegadas recebidas, admissões feitas e núcleos escalonados
     * (ou seja, as CPUs mostram quem vai executar a próxima unidade).
     */
    // ==================================================================
    // PASSO: avança o relógio em 1 unidade de tempo.
    // É chamado a cada clique em "Passo +1" (e em loop no "Iniciar").
    // ==================================================================
    public boolean passo() {
        // Se já acabou tudo, não há o que fazer
        if (isConcluida()) {
            return false;
        }

        // Confere as regras antes de executar (nenhum processo em 2 CPUs etc.)
        verificarInvariantes();

        // 4. Execução simultânea de 1 unidade em cada núcleo
        for (Nucleo n : nucleos) {
            if (!n.isLivre()) {
                n.getAtual().executarUmaUnidade();
            }
            n.registrarInstante();
        }
        // Quem não executou neste instante acumula 1 unidade de espera
        for (Processo p : filaProntos) p.esperaProntos++;
        for (Processo p : filaExterna) p.esperaAdmissao++;

        relogio++;   // o tempo avança

        // 5. Fim da unidade: término ou fim de quantum
        for (Nucleo n : nucleos) {
            Processo p = n.getAtual();
            if (p == null) continue;
            if (p.getRestante() == 0) {
                // TERMINOU: libera a CPU e vai para os finalizados (abre vaga no sistema)
                n.liberar();
                p.estado = Processo.Estado.FINALIZADO;
                p.conclusao = relogio;
                finalizados.add(p);
                evento(relogio, p.id + " finalizou na " + n.nome
                        + " (conclusão " + p.getTempoConclusao() + ", espera " + p.getTempoEspera() + ")");
            } else if (p.quantumUsado >= Configuracao.QUANTUM) {
                // FIM DO QUANTUM sem terminar: sai da CPU e volta para a fila de prontos
                // com o tempo que falta. No próximo instante o escalonador reavalia todos.
                n.liberar();
                p.preempcoes++;
                preempcoes++;
                voltarParaProntos(p, relogio);
                evento(relogio, p.id + " esgotou o quantum na " + n.nome
                        + " (restam " + p.getRestante() + ") -> fila de prontos");
            }
        }

        // Quando o gerador para de criar processos, guarda quantos ainda estavam pendentes
        if (relogio == cfg.duracao) {
            externaNoFimGeracao = filaExterna.size();
            pendentesNoFimGeracao = filaExterna.size() + getAdmitidosAtivos();
        }

        // Próximo instante: chegadas, admissão e (re)escalonamento
        preparar(relogio);
        return true;
    }

    // ==================================================================
    // PREPARAR: passos 1, 2 e 3 de cada instante.
    // 1) recebe as chegadas do gerador; 2) admite quem couber;
    // 3) escolhe os processos para as CPUs livres e distribui entre elas.
    // ==================================================================
    /** Passos 1 a 3 do instante t. */
    private void preparar(int t) {
        // 1. Chegadas vindas do gerador do professor
        if (t < cfg.duracao) {
            for (ProcessGenerator.Process p : gerador.generateAt(t)) {
                Processo novo = new Processo(p);
                filaExterna.add(novo);
                todos.add(novo);
                ultimaChegada = p.arrivalTime;
                evento(t, novo.id + " chegou (exec " + novo.execucao + ", prio " + novo.prioridade
                        + ") -> fila externa");
            }
        }

        // 2. Admissão respeitando o limite de processos admitidos
        admitir(t);
        maxFilaExterna = Math.max(maxFilaExterna, filaExterna.size());

        // 3. Escalonamento: enquanto houver núcleo livre e processo pronto, a estratégia
        //    escolhe o próximo processo. Distribuição entre os núcleos:
        //    - afinidade: se o escolhido executou por último em um núcleo que está livre,
        //      ele volta para o mesmo núcleo (evita migração desnecessária);
        //    - caso contrário, vai para o núcleo livre com MENOS tempo ocupado acumulado
        //      (balanceamento de carga entre CPU 1 e CPU 2).
        //    Primeiro a estratégia escolhe UM processo distinto para cada núcleo livre;
        //    só depois eles são distribuídos (assim a afinidade vale para todos os escolhidos).
        // CPUs livres, ordenadas da MENOS usada para a mais usada (empate: CPU 1 primeiro)
        List<Nucleo> livres = new ArrayList<>();
        for (Nucleo n : nucleos) if (n.isLivre()) livres.add(n);
        livres.sort((a, b) -> a.getTempoOcupado() != b.getTempoOcupado()
                ? Integer.compare(a.getTempoOcupado(), b.getTempoOcupado())
                : Integer.compare(a.indice, b.indice));
        if (livres.isEmpty() || filaProntos.isEmpty()) return;

        // A estratégia escolhe um processo para cada CPU livre, um de cada vez,
        // sempre o de MENOR escore entre os candidatos que sobraram.
        List<Processo> candidatos = new ArrayList<>(filaProntos);
        List<Processo> escolhidos = new ArrayList<>();
        for (int i = 0; i < livres.size() && !candidatos.isEmpty(); i++) {
            Processo escolhido = estrategia.selecionar(candidatos, livres.get(i), t);
            if (escolhido == null) break;
            candidatos.remove(escolhido);   // não pode ser escolhido de novo -> nunca nos 2 núcleos
            escolhidos.add(escolhido);
        }

        // (a) afinidade: volta para o núcleo onde executou por último, se ele está livre
        List<Processo> semAfinidade = new ArrayList<>();
        for (Processo p : escolhidos) {
            Nucleo preferido = null;
            for (Nucleo n : livres) if (n.indice == p.ultimoNucleo) preferido = n;
            if (preferido != null) {
                livres.remove(preferido);
                filaProntos.remove(p);
                despachar(p, preferido, t);
            } else {
                semAfinidade.add(p);
            }
        }
        // (b) balanceamento: os demais vão para os núcleos livres menos utilizados
        for (int i = 0; i < semAfinidade.size(); i++) {
            Processo p = semAfinidade.get(i);
            filaProntos.remove(p);
            despachar(p, livres.get(i), t);
        }
    }

    // Usado pelo botão "Até o fim" e pelos experimentos: chama passo() até acabar.
    /** Executa até o fim (geração encerrada e todos os processos finalizados). */
    public void executarAteOFim() {
        while (passo()) {
            // nada
        }
    }

    // ==================================================================
    // ADMITIR: tira processos da fila externa e coloca na fila de prontos,
    // enquanto houver vaga (admitidos < limite). Quem escolhe QUAL entra
    // é a estratégia: na nossa, pelo escore com envelhecimento desde a chegada.
    // ==================================================================
    private void admitir(int t) {
        while (!filaExterna.isEmpty() && getAdmitidosAtivos() < cfg.limiteAdmitidos) {
            Processo p = estrategia.selecionarAdmissao(filaExterna, t);
            filaExterna.remove(p);
            p.instanteAdmissao = t;
            totalAdmitidos++;
            voltarParaProntos(p, t);
            evento(t, p.id + " admitido -> fila de prontos");
        }
    }

    // Coloca o processo na fila de prontos e anota o instante: é a partir dele
    // que se conta a espera usada no envelhecimento. O quantum zera.
    private void voltarParaProntos(Processo p, int t) {
        p.estado = Processo.Estado.PRONTO;
        p.entradaNaFilaProntos = t;
        p.quantumUsado = 0;
        filaProntos.add(p);
    }

    // DESPACHAR: coloca o processo escolhido na CPU (uma "troca de contexto").
    // Guarda em qual CPU ele foi (para a afinidade) e a primeira execução (tempo de resposta).
    private void despachar(Processo p, Nucleo n, int t) {
        n.carregar(p);
        p.estado = Processo.Estado.EXECUTANDO;
        p.quantumUsado = 0;
        p.ultimoNucleo = n.indice;
        if (p.primeiraExecucao < 0) p.primeiraExecucao = t;
        despachos++;
        evento(t, p.id + " -> " + n.nome + " (restam " + p.getRestante() + ")");
    }

    /** Garante as regras do enunciado: um processo nunca roda nos dois núcleos ao mesmo tempo. */
    // Confere 3 regras a cada instante; se alguma quebrar, o programa para com erro:
    // (1) nenhum processo em duas CPUs; (2) limite de admitidos respeitado;
    // (3) processo na CPU não pode estar também na fila de prontos.
    private void verificarInvariantes() {
        for (int i = 0; i < nucleos.length; i++) {
            for (int j = i + 1; j < nucleos.length; j++) {
                Processo a = nucleos[i].getAtual();
                if (a != null && a == nucleos[j].getAtual()) {
                    throw new IllegalStateException("Processo " + a.id + " em dois núcleos ao mesmo tempo!");
                }
            }
        }
        if (getAdmitidosAtivos() > cfg.limiteAdmitidos) {
            throw new IllegalStateException("Limite de admitidos excedido");
        }
        for (Nucleo n : nucleos) {
            if (n.getAtual() != null && filaProntos.contains(n.getAtual())) {
                throw new IllegalStateException(n.getAtual().id + " está na CPU e na fila de prontos");
            }
        }
    }

    // Escreve uma linha no log de eventos (o mais novo fica em cima).
    private void evento(int t, String msg) {
        if (!registrarEventos) return;
        eventos.addFirst("[t=" + t + "] " + msg);
        while (eventos.size() > MAX_EVENTOS) eventos.removeLast();
    }

    // ------------------------------------------------------------------ consultas
    // Métodos que a tela e os indicadores usam para ler o estado do sistema.

    public boolean isGeracaoEncerrada() { return relogio >= cfg.duracao; }

    // A simulação termina quando o gerador parou E não sobrou nenhum processo
    // na fila externa, na fila de prontos ou nas CPUs.
    public boolean isConcluida() {
        if (!isGeracaoEncerrada() || !filaExterna.isEmpty() || !filaProntos.isEmpty()) return false;
        for (Nucleo n : nucleos) if (!n.isLivre()) return false;
        return true;
    }

    // Quantos processos estão DENTRO do sistema: fila de prontos + CPUs ocupadas.
    // É este número que é comparado com o limite de admitidos.
    public int getAdmitidosAtivos() {
        int ativos = filaProntos.size();
        for (Nucleo n : nucleos) if (!n.isLivre()) ativos++;
        return ativos;
    }

    public Configuracao getConfiguracao() { return cfg; }
    public Estrategia getEstrategia() { return estrategia; }
    public int getRelogio() { return relogio; }
    public List<Processo> getFilaExterna() { return new ArrayList<>(filaExterna); }
    public int getTamanhoFilaExterna() { return filaExterna.size(); }
    public List<Processo> getFilaProntos() { return Collections.unmodifiableList(filaProntos); }
    public Nucleo[] getNucleos() { return nucleos; }
    public List<Processo> getFinalizados() { return Collections.unmodifiableList(finalizados); }
    public List<Processo> getTodos() { return Collections.unmodifiableList(todos); }
    public int getTotalAdmitidos() { return totalAdmitidos; }
    public int getDespachos() { return despachos; }
    public int getPreempcoes() { return preempcoes; }
    public int getUltimaChegada() { return ultimaChegada; }
    public int getMaxFilaExterna() { return maxFilaExterna; }
    public int getExternaNoFimGeracao() { return externaNoFimGeracao; }
    public int getPendentesNoFimGeracao() { return pendentesNoFimGeracao; }
    public List<String> getEventos() { return new ArrayList<>(eventos); }
}
