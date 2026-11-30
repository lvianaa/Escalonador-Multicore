package br.com.unicuritiba.escalonador.experimentos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;
import br.com.unicuritiba.escalonador.SistemaOperacional;

/**
 * Gera um rastro instante a instante (evidência do funcionamento dos dois núcleos).
 * Uso: java -cp bin br.com.unicuritiba.escalonador.experimentos.Rastro [perfil] [instantes] [arquivo]
 */
// EXPLICAÇÃO: gera o arquivo resultados/rastro_moderate.txt, que mostra, linha a
// linha, o que cada CPU executou em cada instante. É uma das evidências de que
// os dois núcleos funcionam ao mesmo tempo.
public class Rastro {

    public static void main(String[] args) throws IOException {
        Configuracao cfg = new Configuracao();
        cfg.perfil = args.length > 0 ? args[0] : "moderate";
        int instantes = args.length > 1 ? Integer.parseInt(args[1]) : 60;
        Path saida = Paths.get(args.length > 2 ? args[2] : "resultados/rastro_" + cfg.perfil + ".txt");

        SistemaOperacional so = new SistemaOperacional(cfg);
        StringBuilder sb = new StringBuilder();
        sb.append("Rastro da simulação — perfil ").append(cfg.perfil).append(", semente ").append(cfg.semente)
          .append(", limite ").append(cfg.limiteAdmitidos).append(", quantum ").append(Configuracao.QUANTUM)
          .append(", estratégia ").append(cfg.estrategia).append("\n");
        sb.append("Cada linha mostra o que cada CPU executa no intervalo [t, t+1).\n\n");
        sb.append(String.format("%5s | %-16s | %-16s | %-40s | %s%n", "t", "CPU 1", "CPU 2", "fila de prontos", "fila externa"));
        sb.append("-".repeat(110)).append('\n');
        for (int i = 0; i < instantes && !so.isConcluida(); i++) {
            Nucleo[] n = so.getNucleos();
            sb.append(String.format("%5d | %-16s | %-16s | %-40s | %s%n",
                    so.getRelogio(), cpu(n[0]), cpu(n[1]),
                    so.getFilaProntos().stream().map(p -> p.id).collect(Collectors.joining(" ")),
                    so.getFilaExterna().size() + " aguardando"));
            so.passo();
        }
        Files.createDirectories(saida.toAbsolutePath().getParent());
        Files.write(saida, sb.toString().getBytes(StandardCharsets.UTF_8));
        System.out.println("Rastro gravado em " + saida.toAbsolutePath());
    }

    // Texto de uma CPU no rastro: "P3 r=10 q=0" = processo, restante e quantum usado.
    private static String cpu(Nucleo n) {
        Processo p = n.getAtual();
        return p == null ? "(ociosa)" : p.id + " r=" + p.getRestante() + " q=" + p.getQuantumUsado();
    }
}
