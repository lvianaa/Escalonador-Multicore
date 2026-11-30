package br.com.unicuritiba.escalonador.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;

/** Cartão que mostra o estado de um núcleo. */
// EXPLICAÇÃO: é o quadro de cada CPU na tela (CPU 1 e CPU 2): mostra o
// processo em execução, o tempo restante, o quantum usado e a utilização.
class PainelNucleo extends JPanel {

    private final JLabel titulo = new JLabel();
    private final JLabel processo = new JLabel("—");
    private final JLabel detalhes = new JLabel(" ");
    private final JProgressBar restante = new JProgressBar();
    private final JProgressBar quantum = new JProgressBar(0, Configuracao.QUANTUM);
    private final JLabel uso = new JLabel(" ");

    PainelNucleo(String nome) {
        super(new BorderLayout(6, 4));
        setBackground(Cores.CARTAO);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        titulo.setText(nome);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        processo.setFont(processo.getFont().deriveFont(Font.BOLD, 26f));
        processo.setOpaque(true);
        processo.setHorizontalAlignment(JLabel.CENTER);
        processo.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.WEST);
        topo.add(uso, BorderLayout.EAST);
        uso.setForeground(Cores.TEXTO_SUAVE);

        restante.setStringPainted(true);
        quantum.setStringPainted(true);

        JPanel barras = new JPanel(new GridLayout(3, 1, 0, 3));
        barras.setOpaque(false);
        barras.add(detalhes);
        barras.add(restante);
        barras.add(quantum);

        add(topo, BorderLayout.NORTH);
        add(processo, BorderLayout.CENTER);
        add(barras, BorderLayout.SOUTH);
    }

    // Atualiza o quadro com o estado atual da CPU (chamado a cada passo).
    void atualizar(Nucleo n, int relogio) {
        double u = relogio == 0 ? 0 : 100.0 * n.getTempoOcupado() / relogio;
        uso.setText(String.format("utilização %.1f%%", u));
        Processo p = n.getAtual();
        if (p == null) {
            processo.setText("ociosa");
            processo.setBackground(Cores.OCIOSO);
            processo.setForeground(Cores.TEXTO_SUAVE);
            detalhes.setText(" ");
            restante.setMaximum(1);
            restante.setValue(0);
            restante.setString("tempo restante: —");
            quantum.setValue(0);
            quantum.setString("quantum: —");
        } else {
            Color c = Cores.doProcesso(p.numero);
            processo.setText(p.id);
            processo.setBackground(c);
            processo.setForeground(Cores.textoSobre(c));
            detalhes.setText("prioridade " + p.prioridade + "  •  chegada t=" + p.chegada
                    + "  •  execução " + p.execucao);
            restante.setMaximum(p.execucao);
            restante.setValue(p.execucao - p.getRestante());
            restante.setString("tempo restante: " + p.getRestante() + " de " + p.execucao);
            quantum.setValue(p.getQuantumUsado());
            quantum.setString("quantum: " + p.getQuantumUsado() + " / " + Configuracao.QUANTUM);
        }
    }
}
