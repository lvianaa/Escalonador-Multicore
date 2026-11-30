package br.com.unicuritiba.escalonador.ui;

import java.awt.Color;

/** Paleta compartilhada: cada processo recebe sempre a mesma cor. */
// EXPLICAÇÃO: as cores da interface. Cada processo ganha uma cor fixa,
// a mesma nas tabelas e no Gantt, para ser fácil de acompanhar.
final class Cores {

    static final Color FUNDO = new Color(0xF6F7F9);
    static final Color CARTAO = Color.WHITE;
    static final Color BORDA = new Color(0xD9DCE1);
    static final Color TEXTO = new Color(0x1F2933);
    static final Color TEXTO_SUAVE = new Color(0x6B7280);
    static final Color OCIOSO = new Color(0xECEEF1);
    static final Color DESTAQUE = new Color(0x2563EB);
    static final Color OK = new Color(0x16A34A);
    static final Color ALERTA = new Color(0xD97706);

    private Cores() { }

    /** Cor estável por processo (ângulo áureo no matiz para separar vizinhos). */
    // Cor do processo calculada a partir do número dele (P1, P2...): sempre a mesma.
    static Color doProcesso(int numero) {
        float h = (float) ((numero * 0.618033988749895) % 1.0);
        return Color.getHSBColor(h, 0.45f, 0.88f);
    }

    // Escolhe texto preto ou branco, conforme o fundo seja claro ou escuro.
    static Color textoSobre(Color fundo) {
        double lum = 0.299 * fundo.getRed() + 0.587 * fundo.getGreen() + 0.114 * fundo.getBlue();
        return lum > 150 ? TEXTO : Color.WHITE;
    }
}
