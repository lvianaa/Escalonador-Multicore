package br.com.unicuritiba.escalonador.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import br.com.unicuritiba.escalonador.Configuracao;
import br.com.unicuritiba.escalonador.Metricas;
import br.com.unicuritiba.escalonador.Nucleo;
import br.com.unicuritiba.escalonador.Processo;
import br.com.unicuritiba.escalonador.SistemaOperacional;
import br.com.unicuritiba.escalonador.estrategia.Estrategias;
import br.com.unicuritiba.escalonador.experimentos.Experimentos;

/** Janela principal: configuração, filas, núcleos, linha do tempo e indicadores. */
// EXPLICAÇÃO: a janela do simulador. Ela NÃO tem regra de escalonamento:
// só lê a configuração da tela, cria o SistemaOperacional, chama passo()
// e mostra o resultado (filas, CPUs, finalizados, indicadores e Gantt).
public class JanelaPrincipal extends JFrame {

    private static final String[] PERFIS = {"light", "moderate", "heavy", "burst"};
    private static final String[] NOMES_PERFIS = {
        "Baixa demanda (light)", "Demanda moderada (moderate)", "Alta demanda (heavy)", "Picos (burst)"
    };

    private SistemaOperacional so;
    private final Timer timer;

    // configuração
    private final JComboBox<String> cbPerfil = new JComboBox<>(NOMES_PERFIS);
    private final JTextField tfSemente = new JTextField("20261107", 9);
    private final JSpinner spDuracao = new JSpinner(new SpinnerNumberModel(1000, 1, 100000, 50));
    private final JSpinner spExecMin = new JSpinner(new SpinnerNumberModel(2, 1, 1000, 1));
    private final JSpinner spExecMax = new JSpinner(new SpinnerNumberModel(12, 1, 1000, 1));
    private final JSpinner spPrioMin = new JSpinner(new SpinnerNumberModel(1, 0, 100, 1));
    private final JSpinner spPrioMax = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
    private final JSpinner spLimite = new JSpinner(new SpinnerNumberModel(20, 2, 10000, 1));
    private final JComboBox<String> cbEstrategia = new JComboBox<>(Estrategias.NOMES);
    private final JCheckBox ckPrioridade1 = new JCheckBox("Prioridade 1 = mais alta", true);
    private final JCheckBox ckAdmissao = new JCheckBox("Admissão por escore", true);
    private final JSpinner spPesoP = new JSpinner(new SpinnerNumberModel(3.0, 0.0, 100.0, 0.5));
    private final JSpinner spPesoT = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 100.0, 0.5));
    private final JSpinner spPesoE = new JSpinner(new SpinnerNumberModel(0.5, 0.0, 100.0, 0.25));

    // controles
    private final JButton btIniciar = new JButton("▶ Iniciar");
    private final JButton btPasso = new JButton("Passo +1");
    private final JButton btFim = new JButton("⏭ Até o fim");
    private final JButton btReiniciar = new JButton("↺ Aplicar / Reiniciar");
    private final JButton btExperimentos = new JButton("Rodar experimentos");
    private final JSlider slVelocidade = new JSlider(1, 60, 8);
    private final JSlider slZoom = new JSlider(2, 30, 12);
    private final JCheckBox ckAcompanhar = new JCheckBox("acompanhar", true);

    // exibição
    private final JLabel lbRelogio = new JLabel("t = 0");
    private final JLabel lbStatus = new JLabel(" ");
    private final PainelNucleo[] paineisNucleo = criarPaineisNucleo();

    private static PainelNucleo[] criarPaineisNucleo() {
        PainelNucleo[] v = new PainelNucleo[SistemaOperacional.NUM_NUCLEOS];
        for (int i = 0; i < v.length; i++) v[i] = new PainelNucleo("CPU " + (i + 1));
        return v;
    }
    private final DefaultTableModel mExterna = modelo("ID", "Chegada", "Exec.", "Prio.", "Espera", "Escore");
    private final DefaultTableModel mProntos = modelo("ID", "Prio.", "Restante", "Exec.", "Espera", "Escore");
    private final DefaultTableModel mFinalizados = modelo("ID", "Chegada", "Exec.", "Prio.", "Fim", "Conclusão", "Espera");
    private final JLabel lbExterna = new JLabel();
    private final JLabel lbProntos = new JLabel();
    private final JLabel lbFinalizados = new JLabel();
    private final PainelLinhaDoTempo gantt = new PainelLinhaDoTempo();
    private final JScrollPane scrollGantt = new JScrollPane(gantt);
    private final JTextArea taEventos = new JTextArea();
    private final JPanel painelIndicadores = new JPanel(new GridBagLayout());
    private int finalizadosExibidos = 0;

    // Monta a janela: barra de cima, painel de configuração, centro e indicadores.
    public JanelaPrincipal() {
        super("Escalonador Multicore — Sistemas Computacionais e Segurança (A3)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Cores.FUNDO);
        setLayout(new BorderLayout(8, 8));

        add(montarBarraSuperior(), BorderLayout.NORTH);
        add(montarConfiguracao(), BorderLayout.WEST);
        add(montarCentro(), BorderLayout.CENTER);
        add(montarIndicadores(), BorderLayout.EAST);

        timer = new Timer(1000 / slVelocidade.getValue(), e -> avancar());
        slVelocidade.addChangeListener(e -> timer.setDelay(1000 / slVelocidade.getValue()));
        slZoom.addChangeListener(e -> { gantt.setLarguraUnidade(slZoom.getValue()); rolarGantt(); });

        btIniciar.addActionListener(e -> alternarExecucao());
        btPasso.addActionListener(e -> { pausar(); avancar(); });
        btFim.addActionListener(e -> { pausar(); so.executarAteOFim(); atualizarTela(); });
        btReiniciar.addActionListener(e -> reiniciar());
        btExperimentos.addActionListener(e -> rodarExperimentos());
        cbEstrategia.addActionListener(e -> habilitarPesos());

        cbPerfil.setSelectedIndex(1);
        reiniciar();
        setSize(1500, 940);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ montagem

    // Barra de cima: relógio, situação e botões (Iniciar, Passo +1, Até o fim...).
    private JPanel montarBarraSuperior() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Cores.CARTAO);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Cores.BORDA));

        JPanel esq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        esq.setOpaque(false);
        lbRelogio.setFont(lbRelogio.getFont().deriveFont(Font.BOLD, 24f));
        lbRelogio.setForeground(Cores.DESTAQUE);
        JLabel rot = new JLabel("Relógio da simulação:");
        rot.setFont(rot.getFont().deriveFont(Font.BOLD, 14f));
        esq.add(rot);
        esq.add(lbRelogio);
        esq.add(Box.createHorizontalStrut(12));
        lbStatus.setFont(lbStatus.getFont().deriveFont(Font.BOLD, 13f));
        esq.add(lbStatus);

        JPanel dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 8));
        dir.setOpaque(false);
        dir.add(btIniciar);
        dir.add(btPasso);
        dir.add(btFim);
        dir.add(new JLabel("  velocidade (u.t./s):"));
        slVelocidade.setPreferredSize(new Dimension(130, 24));
        dir.add(slVelocidade);
        dir.add(btExperimentos);
        p.add(esq, BorderLayout.WEST);
        p.add(dir, BorderLayout.EAST);
        return p;
    }

    // Painel da esquerda: parâmetros do gerador, limite, estratégia e pesos.
    private JPanel montarConfiguracao() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Cores.CARTAO);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Cores.BORDA),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(3, 0, 3, 0);
        c.gridwidth = 2;

        p.add(titulo("Gerador (professor)"), c); c.gridy++;
        p.add(cbPerfil, c); c.gridy++;
        c.gridwidth = 1;
        linhaCfg(p, c, "Semente", tfSemente);
        linhaCfg(p, c, "Duração", spDuracao);
        linhaCfg(p, c, "Execução mín.", spExecMin);
        linhaCfg(p, c, "Execução máx.", spExecMax);
        linhaCfg(p, c, "Prioridade mín.", spPrioMin);
        linhaCfg(p, c, "Prioridade máx.", spPrioMax);

        c.gridwidth = 2; c.gridx = 0;
        p.add(Box.createVerticalStrut(8), c); c.gridy++;
        p.add(titulo("Sistema operacional"), c); c.gridy++;
        c.gridwidth = 1;
        linhaCfg(p, c, "Limite admitidos", spLimite);
        c.gridx = 0; c.gridwidth = 2;
        JLabel q = new JLabel("Quantum: " + Configuracao.QUANTUM + " (fixo)");
        q.setForeground(Cores.TEXTO_SUAVE);
        p.add(q, c); c.gridy++;
        p.add(ckPrioridade1, c); c.gridy++;

        p.add(Box.createVerticalStrut(8), c); c.gridy++;
        p.add(titulo("Estratégia"), c); c.gridy++;
        p.add(cbEstrategia, c); c.gridy++;
        p.add(ckAdmissao, c); c.gridy++;
        c.gridwidth = 1;
        linhaCfg(p, c, "Peso prioridade", spPesoP);
        linhaCfg(p, c, "Peso t. restante", spPesoT);
        linhaCfg(p, c, "Peso envelhec.", spPesoE);

        c.gridx = 0; c.gridwidth = 2;
        p.add(Box.createVerticalStrut(10), c); c.gridy++;
        p.add(btReiniciar, c); c.gridy++;
        JLabel dica = new JLabel("<html><body style='width:170px;color:#6B7280'>Alterações na configuração "
                + "só valem depois de <b>Aplicar / Reiniciar</b>.</body></html>");
        p.add(dica, c); c.gridy++;
        c.weighty = 1;
        p.add(Box.createVerticalGlue(), c);
        return p;
    }

    // Centro: as duas CPUs, as três tabelas (fila externa, prontos e finalizados) e o Gantt.
    private Component montarCentro() {
        // linha das CPUs
        JPanel cpus = new JPanel(new GridLayout(1, paineisNucleo.length, 8, 0));
        cpus.setOpaque(false);
        for (PainelNucleo pn : paineisNucleo) cpus.add(pn);
        cpus.setPreferredSize(new Dimension(600, 170));

        // filas
        JPanel filas = new JPanel(new GridLayout(1, 3, 8, 0));
        filas.setOpaque(false);
        filas.add(cartaoTabela("Fila externa de admissão", lbExterna, mExterna));
        filas.add(cartaoTabela("Fila interna de prontos", lbProntos, mProntos));
        filas.add(cartaoTabela("Processos finalizados", lbFinalizados, mFinalizados));

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);
        topo.add(cpus, BorderLayout.NORTH);
        topo.add(filas, BorderLayout.CENTER);

        // linha do tempo
        JPanel pGantt = new JPanel(new BorderLayout());
        pGantt.setBackground(Cores.CARTAO);
        JPanel cab = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cab.setOpaque(false);
        cab.add(titulo("Linha do tempo de execução por núcleo (Gantt)"));
        cab.add(new JLabel("   zoom:"));
        slZoom.setPreferredSize(new Dimension(120, 22));
        cab.add(slZoom);
        cab.add(ckAcompanhar);
        pGantt.add(cab, BorderLayout.NORTH);
        scrollGantt.setBorder(BorderFactory.createEmptyBorder());
        scrollGantt.getHorizontalScrollBar().setUnitIncrement(24);
        pGantt.add(scrollGantt, BorderLayout.CENTER);

        taEventos.setEditable(false);
        taEventos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Linha do tempo", pGantt);
        abas.addTab("Log de eventos", new JScrollPane(taEventos));
        abas.setPreferredSize(new Dimension(600, 175));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topo, abas);
        split.setResizeWeight(0.68);
        split.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        split.setOpaque(false);
        return split;
    }

    // Painel da direita: indicadores de desempenho.
    private JPanel montarIndicadores() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BorderLayout());
        wrap.setBackground(Cores.CARTAO);
        wrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Cores.BORDA),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        wrap.add(titulo("Indicadores de desempenho"), BorderLayout.NORTH);
        painelIndicadores.setOpaque(false);
        wrap.add(painelIndicadores, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(300, 400));
        return wrap;
    }

    private static JLabel titulo(String s) {
        JLabel l = new JLabel(s);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        l.setForeground(Cores.TEXTO);
        return l;
    }

    private static void linhaCfg(JPanel p, GridBagConstraints c, String rotulo, Component campo) {
        c.gridx = 0; c.weightx = 0;
        p.add(new JLabel(rotulo + "  "), c);
        c.gridx = 1; c.weightx = 1;
        p.add(campo, c);
        c.gridy++;
        c.gridx = 0;
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JPanel cartaoTabela(String nome, JLabel contador, DefaultTableModel m) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Cores.CARTAO);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(titulo(nome), BorderLayout.WEST);
        contador.setForeground(Cores.TEXTO_SUAVE);
        cab.add(contador, BorderLayout.EAST);
        JTable t = new JTable(m);
        t.setFillsViewportHeight(true);
        t.setRowHeight(20);
        t.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorId());
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(centro);
        p.add(cab, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    /** Pinta a célula do ID com a cor do processo (a mesma do Gantt). */
    private static class RenderizadorId extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foco, r, c);
            setHorizontalAlignment(CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!sel && v != null) {
                int num;
                try { num = Integer.parseInt(v.toString().replaceAll("\\D", "")); } catch (Exception e) { num = 0; }
                Color cor = Cores.doProcesso(num);
                setBackground(cor);
                setForeground(Cores.textoSobre(cor));
            }
            return this;
        }
    }

    // ------------------------------------------------------------------ ações

    // Lê os campos do painel da esquerda e monta uma Configuracao.
    private Configuracao lerConfiguracao() {
        Configuracao cfg = new Configuracao();
        cfg.perfil = PERFIS[cbPerfil.getSelectedIndex()];
        try {
            cfg.semente = Long.parseLong(tfSemente.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Semente inválida; usando 20261107.");
            tfSemente.setText("20261107");
            cfg.semente = 20261107L;
        }
        cfg.duracao = (Integer) spDuracao.getValue();
        cfg.execucaoMin = (Integer) spExecMin.getValue();
        cfg.execucaoMax = Math.max(cfg.execucaoMin, (Integer) spExecMax.getValue());
        cfg.prioridadeMin = (Integer) spPrioMin.getValue();
        cfg.prioridadeMax = Math.max(cfg.prioridadeMin, (Integer) spPrioMax.getValue());
        cfg.limiteAdmitidos = (Integer) spLimite.getValue();
        cfg.menorNumeroEhMaisPrioritario = ckPrioridade1.isSelected();
        cfg.estrategia = (String) cbEstrategia.getSelectedItem();
        cfg.admissaoPorEscore = ckAdmissao.isSelected();
        cfg.pesoPrioridade = ((Number) spPesoP.getValue()).doubleValue();
        cfg.pesoTempoRestante = ((Number) spPesoT.getValue()).doubleValue();
        cfg.pesoEnvelhecimento = ((Number) spPesoE.getValue()).doubleValue();
        return cfg;
    }

    private void habilitarPesos() {
        boolean escore = "Escore Adaptativo".equals(cbEstrategia.getSelectedItem());
        ckAdmissao.setEnabled(escore);
        spPesoP.setEnabled(escore);
        spPesoT.setEnabled(escore);
        spPesoE.setEnabled(escore);
    }

    // Botão "Aplicar / Reiniciar": cria um sistema novo com a configuração da tela (volta a t = 0).
    private void reiniciar() {
        pausar();
        so = new SistemaOperacional(lerConfiguracao());
        gantt.setSistema(so);
        mFinalizados.setRowCount(0);
        finalizadosExibidos = 0;
        habilitarPesos();
        atualizarTela();
    }

    // Botão "Iniciar": liga ou pausa a execução automática.
    private void alternarExecucao() {
        if (timer.isRunning()) {
            pausar();
        } else if (!so.isConcluida()) {
            timer.start();
            btIniciar.setText("⏸ Pausar");
        }
    }

    private void pausar() {
        if (timer != null) timer.stop();
        btIniciar.setText("▶ Iniciar");
    }

    // Avança 1 unidade de tempo (botão "Passo +1" e cada tique do "Iniciar").
    private void avancar() {
        if (!so.passo()) {
            pausar();
        }
        atualizarTela();
    }

    // Botão "Rodar experimentos": roda os 12 experimentos em segundo plano e mostra a tabela.
    private void rodarExperimentos() {
        pausar();
        Configuracao base = lerConfiguracao();
        btExperimentos.setEnabled(false);
        new SwingWorker<List<Experimentos.Resultado>, Void>() {
            @Override
            protected List<Experimentos.Resultado> doInBackground() throws Exception {
                List<Experimentos.Resultado> rs = Experimentos.rodar(base);
                Experimentos.salvar(rs, base, Paths.get("resultados"));
                return rs;
            }

            @Override
            protected void done() {
                btExperimentos.setEnabled(true);
                try {
                    mostrarResultados(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(JanelaPrincipal.this, "Erro: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void mostrarResultados(List<Experimentos.Resultado> rs) {
        DefaultTableModel m = modelo("Cenário", "Estratégia", "Gerados", "Espera média", "Conclusão média",
                "Resposta média", "Espera máx.", "Util. CPU1", "Util. CPU2", "Fim", "Pós-geração");
        for (Experimentos.Resultado r : rs) {
            Metricas x = r.m;
            m.addRow(new Object[]{r.cenario, r.estrategia, x.gerados, f2(x.esperaMedia), f2(x.conclusaoMedia),
                f2(x.respostaMedia), x.esperaMaxima, pct(x.utilizacao[0]), pct(x.utilizacao[1]),
                x.instanteFinal, x.tempoPosGeracao});
        }
        JTable t = new JTable(m);
        t.setRowHeight(22);
        JDialog d = new JDialog(this, "Experimentos (mesma semente e parâmetros, 4 cenários)", true);
        d.setLayout(new BorderLayout());
        d.add(new JScrollPane(t), BorderLayout.CENTER);
        JLabel rod = new JLabel("  Resultados salvos em: "
                + Paths.get("resultados").toAbsolutePath() + " (resultados.csv e resultados.md)");
        rod.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        d.add(rod, BorderLayout.SOUTH);
        d.setSize(1200, 420);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // ------------------------------------------------------------------ atualização

    // Redesenha tudo com o estado atual do sistema (chamado depois de cada passo).
    private void atualizarTela() {
        int t = so.getRelogio();
        lbRelogio.setText("t = " + t);
        if (so.isConcluida()) {
            lbStatus.setText("● Simulação concluída");
            lbStatus.setForeground(Cores.OK);
        } else if (so.isGeracaoEncerrada()) {
            lbStatus.setText("● Geração encerrada — esvaziando o sistema");
            lbStatus.setForeground(Cores.ALERTA);
        } else {
            lbStatus.setText("● Recebendo processos do gerador (" + so.getConfiguracao().perfil + ")");
            lbStatus.setForeground(Cores.DESTAQUE);
        }

        Nucleo[] ns = so.getNucleos();
        for (int i = 0; i < ns.length; i++) paineisNucleo[i].atualizar(ns[i], t);

        // fila externa
        List<Processo> ext = so.getFilaExterna();
        mExterna.setRowCount(0);
        for (Processo p : ext) {
            double e = so.getEstrategia().escoreAdmissao(p, t);
            mExterna.addRow(new Object[]{p.id, p.chegada, p.execucao, p.prioridade, t - p.chegada,
                Double.isNaN(e) ? "FIFO" : f2(e)});
        }
        lbExterna.setText(ext.size() + " aguardando");

        // fila de prontos (ordenada pela estratégia: menor escore primeiro)
        List<Processo> pr = new java.util.ArrayList<>(so.getFilaProntos());
        boolean temEscore = !pr.isEmpty() && !Double.isNaN(so.getEstrategia().escore(pr.get(0), t));
        if (temEscore) {
            pr.sort((a, b) -> Double.compare(so.getEstrategia().escore(a, t), so.getEstrategia().escore(b, t)));
        }
        mProntos.setRowCount(0);
        for (Processo p : pr) {
            double e = so.getEstrategia().escore(p, t);
            mProntos.addRow(new Object[]{p.id, p.prioridade, p.getRestante(), p.execucao,
                t - p.getEntradaNaFilaProntos(), Double.isNaN(e) ? "—" : f2(e)});
        }
        lbProntos.setText("admitidos " + so.getAdmitidosAtivos()
                + "/" + so.getConfiguracao().limiteAdmitidos);

        // finalizados (só acrescenta os novos; mais recente no topo)
        List<Processo> fin = so.getFinalizados();
        for (int i = finalizadosExibidos; i < fin.size(); i++) {
            Processo p = fin.get(i);
            mFinalizados.insertRow(0, new Object[]{p.id, p.chegada, p.execucao, p.prioridade,
                p.getConclusao(), p.getTempoConclusao(), p.getTempoEspera()});
        }
        finalizadosExibidos = fin.size();
        lbFinalizados.setText(fin.size() + " finalizados");

        gantt.revalidate();
        gantt.repaint();
        rolarGantt();

        atualizarIndicadores();
        taEventos.setText(String.join("\n", so.getEventos()));
        taEventos.setCaretPosition(0);
    }

    private void rolarGantt() {
        if (!ckAcompanhar.isSelected()) return;
        SwingUtilities.invokeLater(() -> {
            int largura = scrollGantt.getViewport().getWidth();
            int x = Math.max(0, gantt.xDoFim() - largura + 40);
            scrollGantt.getViewport().setViewPosition(new java.awt.Point(x, 0));
            gantt.repaint();
        });
    }

    // Recalcula as métricas e preenche o painel de indicadores.
    private void atualizarIndicadores() {
        Metricas m = Metricas.calcular(so);
        painelIndicadores.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(3, 0, 3, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        secao(c, "Processos");
        ind(c, "Total gerados", String.valueOf(m.gerados));
        ind(c, "Admitidos", String.valueOf(m.admitidos));
        ind(c, "Finalizados", String.valueOf(m.finalizados));
        ind(c, "Aguardando admissão", String.valueOf(m.aguardandoAdmissao));
        ind(c, "Pico da fila externa", String.valueOf(m.maxFilaExterna));

        secao(c, "Tempos (finalizados)");
        ind(c, "Espera média", f2(m.esperaMedia));
        ind(c, "  na fila externa", f2(m.esperaAdmissaoMedia));
        ind(c, "  na fila de prontos", f2(m.esperaProntosMedia));
        ind(c, "Conclusão média", f2(m.conclusaoMedia));
        ind(c, "Resposta média", f2(m.respostaMedia));
        ind(c, "Espera máxima", String.valueOf(m.esperaMaxima));

        secao(c, "Núcleos");
        for (int i = 0; i < m.utilizacao.length; i++) ind(c, "Utilização CPU " + (i + 1), pct(m.utilizacao[i]));
        ind(c, "Trocas de contexto", String.valueOf(m.despachos));
        ind(c, "Fins de quantum", String.valueOf(m.preempcoes));

        secao(c, "Encerramento da geração");
        ind(c, "Geração termina em", "t = " + m.fimGeracao);
        if (m.concluida) {
            ind(c, "Sistema vazio em", "t = " + m.instanteFinal);
            ind(c, "Tempo pós-geração", String.valueOf(m.tempoPosGeracao));
        } else if (so.isGeracaoEncerrada()) {
            ind(c, "Pendentes no fim", String.valueOf(m.pendentesNoFimGeracao));
            ind(c, "Esvaziando há", String.valueOf(m.tempoPosGeracao));
        } else {
            ind(c, "Tempo pós-geração", "—");
        }

        c.weighty = 1;
        painelIndicadores.add(Box.createVerticalGlue(), c);
        painelIndicadores.revalidate();
        painelIndicadores.repaint();
    }

    private void secao(GridBagConstraints c, String nome) {
        c.gridx = 0; c.gridwidth = 2;
        JLabel l = new JLabel(nome.toUpperCase(Locale.ROOT));
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
        l.setForeground(Cores.TEXTO_SUAVE);
        l.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        painelIndicadores.add(l, c);
        c.gridy++;
        c.gridwidth = 1;
    }

    private void ind(GridBagConstraints c, String nome, String valor) {
        c.gridx = 0; c.weightx = 1;
        painelIndicadores.add(new JLabel(nome), c);
        c.gridx = 1; c.weightx = 0;
        JLabel v = new JLabel(valor);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 13f));
        v.setHorizontalAlignment(JLabel.RIGHT);
        painelIndicadores.add(v, c);
        c.gridy++;
    }

    private static String f2(double v) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%.2f", v);
    }

    private static String pct(double v) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", v * 100);
    }
}
