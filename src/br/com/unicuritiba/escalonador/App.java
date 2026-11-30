package br.com.unicuritiba.escalonador;

import java.awt.GraphicsEnvironment;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.unicuritiba.escalonador.experimentos.Experimentos;
import br.com.unicuritiba.escalonador.ui.JanelaPrincipal;

/**
 * Ponto de entrada.
 *   java -cp bin br.com.unicuritiba.escalonador.App                 -> interface gráfica
 *   java -cp bin br.com.unicuritiba.escalonador.App --experimentos  -> roda os 4 cenários e grava resultados/
 */
public class App {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--experimentos")) {
            Experimentos.main(new String[]{args.length > 1 ? args[1] : "resultados"});
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Ambiente sem interface gráfica. Use --experimentos.");
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorado) {
            // mantém o padrão
        }
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
