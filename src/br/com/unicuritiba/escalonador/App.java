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
 *
 * EXPLICAÇÃO: é a classe que o Eclipse roda (Run As -> Java Application).
 * Ela só decide se abre a janela do simulador ou se roda os experimentos
 * pela linha de comando.
 */
public class App {

    public static void main(String[] args) throws Exception {
        // Modo experimentos: roda os 4 cenários x 3 estratégias e grava a pasta resultados/
        if (args.length > 0 && args[0].equals("--experimentos")) {
            Experimentos.main(new String[]{args.length > 1 ? args[1] : "resultados"});
            return;
        }
        // Computador sem tela (servidor): não dá para abrir janela
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Ambiente sem interface gráfica. Use --experimentos.");
            return;
        }
        // Visual padrão do Java, igual em Windows, Linux e Mac
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorado) {
            // mantém o padrão
        }
        // Abre a janela principal do simulador
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
