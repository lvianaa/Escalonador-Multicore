# Guia para a apresentação

## Roteiro sugerido (segue o item 8 do enunciado)

| # | Tema | O que mostrar | Tempo |
|---|---|---|---|
| 1 | Funcionamento geral | Abrir a interface (`executar.bat`). Mostrar o caminho: gerador do professor → fila externa → (limite de 10) → fila de prontos → CPU 1 / CPU 2 → finalizados. Clicar em **Passo +1** algumas vezes. | 2 min |
| 2 | Estratégia | Explicar a fórmula `escore = 3×nívelPrioridade + 1×tempoRestante − 0,5×espera` (menor escore executa). Apontar a coluna **Escore** da fila de prontos: o primeiro da lista é o próximo a executar. Explicar o desempate e o fim do quantum. | 3 min |
| 3 | Dois núcleos simultâneos | Mostrar as duas CPUs ocupadas ao mesmo tempo e o Gantt com as duas faixas. Abrir `resultados/rastro_moderate.txt` (linha a linha, o que cada CPU executa). Dizer que a validação automática garante que nenhum processo fica nas duas CPUs no mesmo instante. | 2 min |
| 4 | Volumes diferentes | Trocar o cenário para **Baixa**, **Alta** e **Picos** e clicar **Até o fim**. Na alta demanda, mostrar a fila externa crescendo (pico ~370) e o limite de admitidos sendo respeitado. | 3 min |
| 5 | Indicadores | Clicar em **Rodar experimentos** (tabela comparando Escore Adaptativo × Round Robin × Prioridade estática). Usar a tabela da seção 7 de `docs/ESTRATEGIA.md`. | 3 min |
| 6 | Vantagens e limitações | Seção 9 de `docs/ESTRATEGIA.md`. | 2 min |

### Frases-chave para a análise

- "Nas demandas moderada, alta e picos as duas CPUs ficam ~100% ocupadas em qualquer estratégia. O escalonador não cria capacidade; ele decide **quem espera**."
- "Nossa estratégia reduz a espera média (−7,6% na moderada em relação ao Round Robin) e faz os processos de prioridade 1 terminarem ~35% mais cedo."
- "Sem envelhecimento (prioridade estática) a maior espera chega a 367 unidades na moderada; com o nosso envelhecimento, no máximo 210."
- "Na baixa demanda a carga é ~52% da capacidade, quase não há fila e todas as estratégias empatam. O balanceamento divide a carga por igual entre as CPUs (52,2% / 52,4%)."

## Alterações rápidas (para a "solicitação de alteração")

Muitas alterações podem ser feitas **sem mexer no código**, direto no painel da esquerda, seguidas de **Aplicar / Reiniciar**:

| Pedido do professor | Como fazer |
|---|---|
| Mudar cenário, semente, duração, faixa de execução ou prioridade | Campos "Gerador (professor)" |
| Mudar o limite de processos admitidos | Campo "Limite admitidos" |
| Prioridade 5 passa a ser a mais alta | Desmarcar "Prioridade 1 = mais alta" |
| Dar mais/menos peso à prioridade, ao tempo restante ou ao envelhecimento | Campos "Peso prioridade", "Peso t. restante", "Peso envelhec." |
| Admissão por ordem de chegada (FIFO) | Desmarcar "Admissão por escore" |
| Comparar com Round Robin ou prioridade pura | Combo "Estratégia" |

Alterações que pedem código (todas em poucos lugares):

| Pedido | Onde mudar |
|---|---|
| Quantum diferente de 4 | `Configuracao.QUANTUM` |
| Valores padrão (limite, pesos, duração) | Campos de `Configuracao` e os `SpinnerNumberModel` no topo de `ui/JanelaPrincipal` |
| Mudar a fórmula do escore (ex.: considerar o tempo de execução total em vez do restante) | Método `escore` de `estrategia/EscoreAdaptativo` (ex.: trocar `p.getRestante()` por `p.execucao`) |
| Mudar a regra de desempate | Método `compara` de `estrategia/EscoreAdaptativo` |
| Processo que esgota o quantum perde prioridade (ex.: +1 no escore por preempção) | Em `EscoreAdaptativo.escore`, somar `p.preempcoes` multiplicado por um peso |
| Usar 3 núcleos em vez de 2 | `SistemaOperacional.NUM_NUCLEOS = 3` (a interface, o Gantt e a validação se ajustam sozinhos) |
| Sempre mandar para a CPU 1 primeiro (sem balanceamento) | Em `SistemaOperacional.preparar`, trocar a ordenação de `livres` para ordenar só por `indice` |
| Desligar a afinidade | Em `SistemaOperacional.preparar`, remover o bloco "(a) afinidade" |
| Criar outra estratégia | Nova classe implementando `estrategia/Estrategia`, registrar o nome em `Estrategias.NOMES` e em `Estrategias.criar` |
| Novo indicador | Calcular em `Metricas` e exibir em `JanelaPrincipal.atualizarIndicadores` |

Depois de alterar o código: fechar a janela e rodar `executar.bat` de novo (ele recompila tudo).

## Perguntas prováveis

- **Por que o tempo pós-geração quase não muda entre estratégias?** Com as CPUs 100% ocupadas, o trabalho total é o mesmo; o instante em que tudo termina depende só do volume.
- **O processo pode ser interrompido antes do quantum?** Não. A reavaliação acontece no fim do quantum (regra comum) ou quando um processo termina.
- **Como garante que um processo não roda nas duas CPUs?** O processo é retirado da fila de prontos no despacho, a estratégia escolhe processos distintos para cada núcleo livre, e `verificarInvariantes` confere isso a cada instante (os experimentos também validam).
- **Por que prioridade 1 é a mais alta?** O gerador não define; adotamos a convenção mais comum e deixamos configurável.
- **Por que limite 10?** O enunciado não fixa o valor. Testamos 4, 10 e 20 (seção de sensibilidade): limites menores dão médias um pouco melhores porque menos processos dividem a CPU em quantums.
