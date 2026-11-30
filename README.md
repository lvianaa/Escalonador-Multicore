# Escalonador Multicore — Atividade A3

**Equipe:** Lucas Viana e Kaue Pacheco  
**Disciplina:** Sistemas Computacionais e Segurança — Atividade A3

Simulador de gerenciamento e escalonamento de processos em um sistema operacional com **dois núcleos (CPU 1 e CPU 2)**, integrado ao gerador de processos do professor ([palma1607/java-simulador-processo](https://github.com/palma1607/java-simulador-processo)).

- Estratégia própria: **Escore Adaptativo** (prioridade + tempo restante + envelhecimento), documentada em [`docs/ESTRATEGIA.md`](docs/ESTRATEGIA.md).
- Interface gráfica (Swing) com filas, CPUs, finalizados, relógio, indicadores e linha do tempo (Gantt) de cada núcleo.
- Modo experimentos: roda os 4 cenários (baixa, moderada, alta e picos) com a mesma semente e grava os resultados.
- Roteiro da apresentação e onde alterar cada coisa: [`docs/APRESENTACAO.md`](docs/APRESENTACAO.md).

![Interface](docs/img/02-alta-t300.png)

## Como executar

Requer Java 11 ou mais recente (JDK).

**Linux/macOS**
```bash
./executar.sh                 # compila e abre a interface
./executar.sh --experimentos  # roda os 4 cenários e grava em resultados/
```

**Windows**
```bat
executar.bat
executar.bat --experimentos
```

**Manualmente / IDE (Eclipse, IntelliJ, VS Code)**
```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin br.com.unicuritiba.escalonador.App
```
Classe principal: `br.com.unicuritiba.escalonador.App`.

Rastro instante a instante (evidência dos dois núcleos):
```bash
java -cp bin br.com.unicuritiba.escalonador.experimentos.Rastro moderate 60
```

## Usando a interface

1. Escolha o cenário (perfil do gerador), a semente e os demais parâmetros à esquerda. Os padrões são os do `Main` do professor (duração 1000, execução 2–12, prioridade 1–5, semente 20261107).
2. Clique em **Aplicar / Reiniciar**.
3. **Iniciar** roda continuamente (ajuste a velocidade), **Passo +1** avança uma unidade de tempo, **Até o fim** termina a simulação.
4. **Rodar experimentos** executa os 4 cenários × 3 estratégias e mostra uma tabela (também grava `resultados/`).

As CPUs mostram o processo que executa na próxima unidade de tempo, o tempo restante e o quantum usado. A cor de cada processo é a mesma nas tabelas e no Gantt. Passe o mouse no Gantt para ver o processo de cada instante.

## Estrutura

```
src/br/com/unicuritiba/
├── simulador/ProcessGenerator.java      gerador do professor (sem alterações)
└── escalonador/
    ├── App.java                         ponto de entrada (interface ou --experimentos)
    ├── Configuracao.java                parâmetros (limite, pesos, quantum = 4)
    ├── Processo.java                    PCB: estado, tempos, espera, quantum
    ├── Nucleo.java                      CPU: processo atual, tempo ocupado, linha do tempo
    ├── SistemaOperacional.java          relógio, filas, admissão, despacho, quantum
    ├── Metricas.java                    indicadores de desempenho
    ├── estrategia/
    │   ├── Estrategia.java              interface
    │   ├── EscoreAdaptativo.java        estratégia da equipe
    │   ├── RoundRobinFifo.java          referência para comparação
    │   └── PrioridadeEstatica.java      referência para comparação
    ├── experimentos/
    │   ├── Experimentos.java            4 cenários, validação, CSV/Markdown, sensibilidade
    │   └── Rastro.java                  rastro instante a instante
    └── ui/                              interface Swing (janela, CPU, Gantt)
docs/ESTRATEGIA.md                       documentação da estratégia + análise
docs/APRESENTACAO.md                     roteiro da apresentação + guia de alterações rápidas
docs/img/                                capturas de tela
resultados/                              resultados.csv, resultados.md, rastros
```

## Onde cada requisito está

| Requisito | Onde |
|---|---|
| Integração com o gerador do professor | `SistemaOperacional.preparar` chama `ProcessGenerator.generateAt(t)` a cada instante |
| Fila externa e limite de admitidos | `SistemaOperacional.admitir`, `Configuracao.limiteAdmitidos` |
| Fila de prontos | `SistemaOperacional.filaProntos` |
| Dois núcleos, um processo por vez, nunca o mesmo nos dois | `Nucleo.carregar`, `SistemaOperacional.verificarInvariantes`, `Experimentos.validar` |
| Critério de seleção, desempate, distribuição | `EscoreAdaptativo`, `SistemaOperacional.preparar` (afinidade + balanceamento) |
| Quantum de 4 e reavaliação | `Configuracao.QUANTUM`, passo 5 de `SistemaOperacional.passo` |
| Visualização (filas, CPUs, finalizados, tempo restante, relógio, Gantt) | `ui/JanelaPrincipal`, `ui/PainelNucleo`, `ui/PainelLinhaDoTempo` |
| Indicadores obrigatórios | `Metricas` (painel à direita na interface e `resultados/`) |
| Cenários de simulação | `Experimentos.CENARIOS` |

## Definições dos indicadores

- **Tempo de espera** = finalização − chegada − tempo de execução (inclui fila externa e fila de prontos).
- **Tempo de conclusão** = finalização − chegada.
- **Utilização do núcleo** = unidades de tempo ocupado ÷ instante final.
- **Tempo pós-geração** = instante em que o sistema esvazia − instante em que o gerador para (duração).

## Suposições

- Prioridade **1 é a mais alta** (pode ser invertida na interface).
- Limite padrão de **10 processos admitidos** (prontos + em execução); o enunciado não fixa o valor, ele é configurável.
