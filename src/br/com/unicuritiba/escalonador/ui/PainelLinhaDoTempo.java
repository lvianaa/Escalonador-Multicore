package br.com.unicuritiba.escalonador.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JPanel;

import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.SistemaOperacional;

/** Gráfico de Gantt: uma faixa por núcleo, um bloco por instante de tempo. */
// EXPLICAÇÃO: desenha o gráfico de Gantt (a linha do tempo de cada CPU).
// Cada coluna é uma unidade de tempo e cada cor é um processo.
class PainelLinhaDoTempo extends JPanel {

    private static final int MARGEM_ESQ = 64;
    private static final int TOPO = 22;
    private static final int ALTURA_FAIXA = 34;
    private static final int ESPACO = 8;

    private SistemaOperacional so;
    private int larguraUnidade = 12;

    PainelLinhaDoTempo() {
        setBackground(Cores.CARTAO);
        setToolTipText("");
    }

    void setSistema(SistemaOperacional so) {
        this.so = so;
        revalidate();
        repaint();
    }

    void setLarguraUnidade(int px) {
        this.larguraUnidade = Math.max(2, px);
        revalidate();
        repaint();
    }

    int getLarguraUnidade() { return larguraUnidade; }

    private int instantes() {
        return so == null ? 0 : so.getRelogio();
    }

    @Override
    public Dimension getPreferredSize() {
        int w = MARGEM_ESQ + Math.max(1, instantes()) * larguraUnidade + 40;
        int h = TOPO + SistemaOperacional.NUM_NUCLEOS * (ALTURA_FAIXA + ESPACO) + 6;
        return new Dimension(w, h);
    }

    /** Posição x do instante atual (para rolagem automática). */
    int xDoFim() {
        return MARGEM_ESQ + instantes() * larguraUnidade;
    }

    @Override
    // Texto que aparece ao passar o mouse sobre o Gantt (qual processo e qual instante).
    public String getToolTipText(MouseEvent e) {
        if (so == null) return null;
        int t = (e.getX() - MARGEM_ESQ) / larguraUnidade;
        int faixa = (e.getY() - TOPO) / (ALTURA_FAIXA + ESPACO);
        if (t < 0 || t >= instantes() || faixa < 0 || faixa >= SistemaOperacional.NUM_NUCLEOS) return null;
        Nucleo n = so.getNucleos()[faixa];
        String id = n.getIdsLinhaDoTempo().get(t);
        return n.nome + " | t=" + t + " → " + (id == null ? "ocioso" : id);
    }

    @Override
    // Desenha o Gantt: régua de tempo em cima e uma faixa por CPU, juntando
    // instantes seguidos do mesmo processo em um só bloco colorido.
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (so == null) return;

        int total = instantes();
        java.awt.Rectangle vis = getVisibleRect();
        int tIni = Math.max(0, (vis.x - MARGEM_ESQ) / larguraUnidade - 1);
        int tFim = Math.min(total, (vis.x + vis.width - MARGEM_ESQ) / larguraUnidade + 2);

        // eixo do tempo
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        int passoEixo = larguraUnidade >= 10 ? 4 : (larguraUnidade >= 5 ? 10 : 50);
        for (int t = (tIni / passoEixo) * passoEixo; t <= tFim; t += passoEixo) {
            int x = MARGEM_ESQ + t * larguraUnidade;
            g.setColor(Cores.BORDA);
            g.drawLine(x, TOPO - 4, x, TOPO + SistemaOperacional.NUM_NUCLEOS * (ALTURA_FAIXA + ESPACO) - ESPACO);
            g.setColor(Cores.TEXTO_SUAVE);
            g.drawString(String.valueOf(t), x + 2, TOPO - 8);
        }

        Font fonteBloco = getFont().deriveFont(Font.BOLD, 11f);
        for (int i = 0; i < SistemaOperacional.NUM_NUCLEOS; i++) {
            Nucleo n = so.getNucleos()[i];
            int y = TOPO + i * (ALTURA_FAIXA + ESPACO);
            g.setColor(Cores.OCIOSO);
            g.fillRect(MARGEM_ESQ, y, total * larguraUnidade, ALTURA_FAIXA);

            List<Integer> linha = n.getLinhaDoTempo();
            List<String> ids = n.getIdsLinhaDoTempo();
            int t = tIni;
            // volta até o início do segmento visível para o rótulo ficar correto
            while (t > 0 && t < linha.size() && linha.get(t - 1).equals(linha.get(t))) t--;
            while (t < tFim && t < linha.size()) {
                int num = linha.get(t);
                int ini = t;
                while (t < linha.size() && linha.get(t) == num) t++;
                if (num == 0) continue;
                int x = MARGEM_ESQ + ini * larguraUnidade;
                int w = (t - ini) * larguraUnidade;
                java.awt.Color c = Cores.doProcesso(num);
                g.setColor(c);
                g.fillRect(x, y, w, ALTURA_FAIXA);
                g.setColor(c.darker());
                g.drawRect(x, y, w - 1, ALTURA_FAIXA - 1);
                String rotulo = ids.get(ini);
                g.setFont(fonteBloco);
                FontMetrics fm = g.getFontMetrics();
                if (fm.stringWidth(rotulo) + 4 <= w) {
                    g.setColor(Cores.textoSobre(c));
                    g.drawString(rotulo, x + (w - fm.stringWidth(rotulo)) / 2,
                            y + (ALTURA_FAIXA + fm.getAscent()) / 2 - 2);
                }
            }

            // rótulo da faixa (fixo à esquerda da área visível)
            int xr = vis.x;
            g.setColor(Cores.CARTAO);
            g.fillRect(xr, y - 2, MARGEM_ESQ - 4, ALTURA_FAIXA + 4);
            g.setColor(Cores.TEXTO);
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            g.drawString(n.nome, xr + 8, y + ALTURA_FAIXA / 2 + 5);
        }
    }
}
