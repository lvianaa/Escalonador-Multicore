package br.com.unicuritiba.escalonador.experimentos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Metricas;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;
import br.com.unicuritiba.escalonador.SistemaOperacional;
import br.com.unicuritiba.escalonador.estrategia.Estrategias;

/**
 * Roda os quatro cenários pedidos (baixa, moderada, alta demanda e picos) com
 * os mesmos parâmetros e semente, para cada estratégia, e grava os resultados.
 */
// EXPLICAÇÃO: é o que roda quando se clica em "Rodar experimentos".
// Para cada cenário (4) e cada estratégia (3), roda a simulação inteira,
// confere se está tudo certo (validar) e guarda os indicadores.
// Também grava os arquivos da pasta resultados/ (CSV e Markdown).
public class Experimentos {

    public static final String[][] CENARIOS = {
        {"light", "Baixa demanda"},
        {"moderate", "Demanda moderada"},
        {"heavy", "Alta demanda"},
        {"burst", "Picos de demanda"},
    };

    public static class Resultado {
        public final String perfil;
        public final String cenario;
        public final String estrategia;
        public final Metricas m;

        Resultado(String perfil, String cenario, String estrategia, Metricas m) {
            this.perfil = perfil;
            this.cenario = cenario;
            this.estrategia = estrategia;
            this.m = m;
        }
    }

    // Roda os 4 cenários × 3 estratégias = 12 simulações completas.
    public static List<Resultado> rodar(Configuracao base) {
        List<Resultado> res = new ArrayList<>();
        for (String[] c : CENARIOS) {
            for (String est : Estrategias.NOMES) {
                Configuracao cfg = base.clone();
                cfg.perfil = c[0];
                cfg.estrategia = est;
                SistemaOperacional so = new SistemaOperacional(cfg);
                so.setRegistrarEventos(false);
                so.executarAteOFim();
                validar(so);
                res.add(new Resultado(c[0], c[1], est, Metricas.calcular(so)));
            }
        }
        return res;
    }

    /**
     * Confere a simulação: todo processo gerado foi finalizado, cada um recebeu
     * exatamente o seu tempo de execução em CPU e nenhum instante teve o mesmo
     * processo nos dois núcleos.
     */
    // VALIDAÇÃO AUTOMÁTICA (prova de que a simulação está correta):
    // confere, instante por instante, a linha do tempo de cada CPU.
    public static void validar(SistemaOperacional so) {
        if (so.getFinalizados().size() != so.getTodos().size()) {
            throw new IllegalStateException("Nem todos os processos foram finalizados");
        }
        Map<String, Integer> cpuPorProcesso = new HashMap<>();
        Nucleo[] ns = so.getNucleos();
        int tamanho = ns[0].getIdsLinhaDoTempo().size();
        for (int t = 0; t < tamanho; t++) {
            java.util.Set<String> noInstante = new java.util.HashSet<>();
            for (Nucleo n : ns) {
                String id = n.getIdsLinhaDoTempo().get(t);
                if (id == null) continue;
                if (!noInstante.add(id)) {
                    throw new IllegalStateException(id + " executou em dois núcleos em t=" + t);
                }
                cpuPorProcesso.merge(id, 1, Integer::sum);
            }
        }
        for (Processo p : so.getTodos()) {
            int recebido = cpuPorProcesso.getOrDefault(p.id, 0);
            if (recebido != p.execucao) {
                throw new IllegalStateException(p.id + " recebeu " + recebido + " de CPU, esperado " + p.execucao);
            }
            if (p.getTempoEspera() != p.getEsperaAdmissao() + p.getEsperaProntos()) {
                throw new IllegalStateException(p.id + ": espera inconsistente");
            }
        }
    }

    // ------------------------------------------------------------------ saída

    private static String f(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String pct(double v) {
        return String.format(Locale.US, "%.1f%%", v * 100);
    }

    // Monta o arquivo resultados.csv (abre no Excel).
    public static String csv(List<Resultado> rs) {
        StringBuilder sb = new StringBuilder();
        sb.append("cenario,perfil,estrategia,gerados,admitidos,finalizados,aguardando_admissao_fim,"
                + "espera_media,conclusao_media,resposta_media,espera_admissao_media,espera_prontos_media,"
                + "espera_maxima,conclusao_maxima,utilizacao_cpu1,utilizacao_cpu2,fim_geracao,instante_final,"
                + "tempo_pos_geracao,trocas_contexto,preempcoes,max_fila_externa,externa_fim_geracao,pendentes_fim_geracao,"
                + "conclusao_prio1,conclusao_prio2,conclusao_prio3,conclusao_prio4,conclusao_prio5\n");
        for (Resultado r : rs) {
            Metricas m = r.m;
            sb.append(r.cenario).append(',').append(r.perfil).append(',').append(r.estrategia).append(',')
              .append(m.gerados).append(',').append(m.admitidos).append(',').append(m.finalizados).append(',')
              .append(m.aguardandoAdmissao).append(',')
              .append(f(m.esperaMedia)).append(',').append(f(m.conclusaoMedia)).append(',')
              .append(f(m.respostaMedia)).append(',').append(f(m.esperaAdmissaoMedia)).append(',')
              .append(f(m.esperaProntosMedia)).append(',').append(m.esperaMaxima).append(',')
              .append(m.conclusaoMaxima).append(',')
              .append(f(m.utilizacao[0])).append(',').append(f(m.utilizacao[1])).append(',')
              .append(m.fimGeracao).append(',').append(m.instanteFinal).append(',')
              .append(m.tempoPosGeracao).append(',').append(m.despachos).append(',')
              .append(m.preempcoes).append(',').append(m.maxFilaExterna).append(',')
              .append(m.externaNoFimGeracao).append(',').append(m.pendentesNoFimGeracao);
            for (int p = 1; p <= 5; p++) {
                sb.append(',').append(p < m.conclusaoPorPrioridade.length ? f(m.conclusaoPorPrioridade[p]) : "");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    // Monta o arquivo resultados.md (as tabelas usadas na documentação).
    public static String markdown(List<Resultado> rs, Configuracao base) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Resultados dos experimentos\n\n");
        sb.append("Parâmetros comuns: duração ").append(base.duracao)
          .append(", execução ").append(base.execucaoMin).append("–").append(base.execucaoMax)
          .append(", prioridade ").append(base.prioridadeMin).append("–").append(base.prioridadeMax)
          .append(" (").append(base.menorNumeroEhMaisPrioritario ? "1 = mais alta" : "maior número = mais alta")
          .append("), semente ").append(base.semente)
          .append(", limite de admitidos ").append(base.limiteAdmitidos)
          .append(", quantum ").append(Configuracao.QUANTUM).append(".\n\n");
        sb.append("Pesos do Escore Adaptativo: prioridade ").append(base.pesoPrioridade)
          .append(", tempo restante ").append(base.pesoTempoRestante)
          .append(", envelhecimento ").append(base.pesoEnvelhecimento).append(".\n\n");
        sb.append("Todas as execuções passaram na validação automática (todos os processos finalizados, ")
          .append("cada um recebeu exatamente seu tempo de CPU, nenhum processo nos dois núcleos no mesmo instante).\n\n");

        for (String[] c : CENARIOS) {
            sb.append("## ").append(c[1]).append(" (`").append(c[0]).append("`)\n\n");
            sb.append("| Indicador |");
            List<Resultado> doCenario = new ArrayList<>();
            for (Resultado r : rs) if (r.perfil.equals(c[0])) doCenario.add(r);
            for (Resultado r : doCenario) sb.append(' ').append(r.estrategia).append(" |");
            sb.append("\n|---|");
            for (int i = 0; i < doCenario.size(); i++) sb.append("---:|");
            sb.append('\n');
            linha(sb, "Processos gerados", doCenario, m -> String.valueOf(m.gerados));
            linha(sb, "Processos admitidos", doCenario, m -> String.valueOf(m.admitidos));
            linha(sb, "Processos finalizados", doCenario, m -> String.valueOf(m.finalizados));
            linha(sb, "Aguardando admissão no fim da geração", doCenario, m -> String.valueOf(m.externaNoFimGeracao));
            linha(sb, "Pico da fila de admissão", doCenario, m -> String.valueOf(m.maxFilaExterna));
            linha(sb, "Pendentes no fim da geração (externa + admitidos)", doCenario, m -> String.valueOf(m.pendentesNoFimGeracao));
            linha(sb, "Tempo médio de espera", doCenario, m -> f(m.esperaMedia));
            linha(sb, "Tempo médio de conclusão", doCenario, m -> f(m.conclusaoMedia));
            linha(sb, "Tempo médio de resposta", doCenario, m -> f(m.respostaMedia));
            linha(sb, "Espera máxima", doCenario, m -> String.valueOf(m.esperaMaxima));
            linha(sb, "Utilização CPU 1", doCenario, m -> pct(m.utilizacao[0]));
            linha(sb, "Utilização CPU 2", doCenario, m -> pct(m.utilizacao[1]));
            linha(sb, "Instante final", doCenario, m -> String.valueOf(m.instanteFinal));
            linha(sb, "Tempo pós-geração para esvaziar", doCenario, m -> String.valueOf(m.tempoPosGeracao));
            linha(sb, "Trocas de contexto", doCenario, m -> String.valueOf(m.despachos));
            for (int p = 1; p <= 5; p++) {
                final int pp = p;
                linha(sb, "Conclusão média — prioridade " + p, doCenario,
                        m -> pp < m.conclusaoPorPrioridade.length ? f(m.conclusaoPorPrioridade[pp]) : "-");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /** Sensibilidade do Escore Adaptativo a pesos e ao limite de admitidos. */
    // Testa variações dos pesos e do limite (um de cada vez) para justificar
    // os valores escolhidos. Vira a seção "Sensibilidade" do resultados.md.
    public static String sensibilidade(Configuracao base) {
        StringBuilder sb = new StringBuilder();
        sb.append("## Sensibilidade do Escore Adaptativo\n\n");
        sb.append("Mesma semente; varia um parâmetro por vez em relação ao padrão.\n\n");
        String[] perfis = {"moderate", "heavy", "burst"};
        sb.append("| Variação | Cenário | Espera média | Conclusão média | Espera máxima | Conclusão prio 1 | Conclusão prio 5 | Fim |\n");
        sb.append("|---|---|---:|---:|---:|---:|---:|---:|\n");
        Object[][] variacoes = {
            {"Padrão (Pp=3, Pt=1, Pe=0,5, admissão por escore, limite 10)", null},
            {"Admissão FIFO", "fifo"},
            {"Envelhecimento Pe=0,25", "pe0.25"},
            {"Envelhecimento Pe=1,0", "pe1"},
            {"Sem peso de prioridade (Pp=0)", "pp0"},
            {"Sem peso de tempo (Pt=0)", "pt0"},
            {"Limite de admitidos 4", "lim4"},
            {"Limite de admitidos 20", "lim20"},
        };
        for (Object[] v : variacoes) {
            for (String perfil : perfis) {
                Configuracao cfg = base.clone();
                cfg.estrategia = "Escore Adaptativo";
                cfg.perfil = perfil;
                String k = (String) v[1];
                if ("fifo".equals(k)) cfg.admissaoPorEscore = false;
                if ("pe0.25".equals(k)) cfg.pesoEnvelhecimento = 0.25;
                if ("pe1".equals(k)) cfg.pesoEnvelhecimento = 1.0;
                if ("pp0".equals(k)) cfg.pesoPrioridade = 0;
                if ("pt0".equals(k)) cfg.pesoTempoRestante = 0;
                if ("lim4".equals(k)) cfg.limiteAdmitidos = 4;
                if ("lim20".equals(k)) cfg.limiteAdmitidos = 20;
                SistemaOperacional so = new SistemaOperacional(cfg);
                so.setRegistrarEventos(false);
                so.executarAteOFim();
                validar(so);
                Metricas m = Metricas.calcular(so);
                sb.append("| ").append(v[0]).append(" | ").append(perfil).append(" | ")
                  .append(f(m.esperaMedia)).append(" | ").append(f(m.conclusaoMedia)).append(" | ")
                  .append(m.esperaMaxima).append(" | ").append(f(m.conclusaoPorPrioridade[1])).append(" | ")
                  .append(f(m.conclusaoPorPrioridade[5])).append(" | ").append(m.instanteFinal).append(" |\n");
            }
        }
        return sb.toString();
    }

    private interface Campo { String de(Metricas m); }

    private static void linha(StringBuilder sb, String nome, List<Resultado> rs, Campo c) {
        sb.append("| ").append(nome).append(" |");
        for (Resultado r : rs) sb.append(' ').append(c.de(r.m)).append(" |");
        sb.append('\n');
    }

    // Grava os arquivos na pasta resultados/.
    public static void salvar(List<Resultado> rs, Configuracao base, Path pasta) throws IOException {
        Files.createDirectories(pasta);
        Files.write(pasta.resolve("resultados.csv"), csv(rs).getBytes(StandardCharsets.UTF_8));
        String md = markdown(rs, base) + sensibilidade(base);
        Files.write(pasta.resolve("resultados.md"), md.getBytes(StandardCharsets.UTF_8));
    }

    /** Uso: java -cp bin br.com.unicuritiba.escalonador.experimentos.Experimentos [pasta] */
    // Usado pelo "executar.bat --experimentos" (sem abrir a janela).
    public static void main(String[] args) throws IOException {
        Configuracao base = new Configuracao();
        List<Resultado> rs = rodar(base);
        Path pasta = Paths.get(args.length > 0 ? args[0] : "resultados");
        salvar(rs, base, pasta);
        System.out.println(markdown(rs, base) + sensibilidade(base));
        System.out.println("Resultados gravados em " + pasta.toAbsolutePath());
    }
}
