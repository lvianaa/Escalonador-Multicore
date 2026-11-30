# Estratégia de escalonamento — "Escore Adaptativo"

Documento da estratégia própria da equipe para a Atividade A3 (Sistemas Computacionais e Segurança).

## 1. Visão geral

O sistema tem três estágios:

```
Gerador do professor ──► Fila externa de admissão ──(limite de admitidos)──► Fila de prontos ──► CPU 1 / CPU 2
                                                                                  ▲                 │
                                                                                  └── fim do quantum ┘
```

- **Fila externa**: recebe todos os processos gerados. Não tem limite.
- **Admitidos**: no máximo `limite` processos (padrão 10) somando fila de prontos + os que estão nas CPUs.
- **Quantum**: 4 unidades de tempo (regra comum). Ao fim do quantum o processo volta para a fila de prontos e o escalonador reavalia tudo.

## 2. Critério de seleção

Cada processo pronto recebe um **escore**; o menor escore executa primeiro:

```
escore = Pp × nívelPrioridade  +  Pt × tempoRestante  −  Pe × espera
```

| Termo | Significado | Por quê |
|---|---|---|
| `nívelPrioridade` | 0 para a prioridade mais importante (1) até 4 para a menos importante (5) | Respeitar a prioridade dada ao processo |
| `tempoRestante` | Unidades de CPU que faltam | Terminar logo os processos curtos reduz o tempo médio de espera (ideia do SRTF) |
| `espera` | Tempo desde que o processo entrou ou voltou para a fila de prontos | **Envelhecimento**: quem espera ganha pontos e não fica esquecido (sem inanição) |

Pesos padrão: **Pp = 3, Pt = 1, Pe = 0,5**. Na prática:

- subir um nível de prioridade equivale a ter 3 unidades a menos de tempo restante;
- cada 2 unidades de espera descontam 1 ponto.

Os pesos podem ser alterados na interface (útil para a "solicitação de alteração" na apresentação).

## 3. Regra de desempate

Se dois processos têm o mesmo escore, vence, nesta ordem:

1. a maior prioridade;
2. o menor tempo restante;
3. o processo que executou por último **neste mesmo núcleo** (afinidade);
4. a chegada mais antiga;
5. o menor número de identificação (P3 antes de P7).

## 4. Admissão (fila externa → fila de prontos)

Quando abre uma vaga, o mesmo escore é usado na fila externa, com o tempo de execução e a espera desde a chegada:

```
escoreAdmissão = Pp × nívelPrioridade + Pt × tempoExecução − Pe × (agora − chegada)
```

A maior diferença possível entre dois processos é 3×4 + 1×10 = 22 pontos, que o envelhecimento compensa em 44 unidades de espera. Ou seja, **um processo só pode ser ultrapassado por quem chegou até ~44 unidades depois dele**. Isso dá preferência a processos curtos e prioritários sem causar inanição. A admissão por escore pode ser desligada (vira FIFO) na interface.

## 5. Distribuição entre os dois núcleos

Enquanto houver núcleo livre e processo pronto:

1. a estratégia escolhe o melhor processo;
2. **afinidade**: se ele executou por último em um núcleo que está livre, volta para o mesmo núcleo (evita migração sem motivo);
3. senão, vai para o núcleo livre com **menos tempo ocupado acumulado** (balanceamento de carga).

Um processo é removido da fila de prontos no momento em que é despachado, e o sistema confere a cada instante que **nenhum processo está nas duas CPUs** ao mesmo tempo (`verificarInvariantes`).

## 6. Controle do tempo e tratamento do quantum

A cada unidade de tempo:

1. chegadas do gerador → fila externa;
2. admissão enquanto houver vaga;
3. cada núcleo livre recebe um processo;
4. as duas CPUs executam 1 unidade em paralelo (tempo restante −1, quantum usado +1);
5. fim da unidade:
   - tempo restante = 0 → processo **finalizado**, núcleo liberado;
   - quantum usado = 4 → processo **volta para a fila de prontos** (a espera dele zera para o envelhecimento) e o núcleo é reavaliado no próximo instante.

Se a fila de prontos estiver vazia, o processo que terminou o quantum é escolhido de novo e continua no mesmo núcleo.

## 7. Resultados (mesma semente 20261107, duração 1000, execução 2–12, prioridade 1–5, limite 10)

Comparação com duas estratégias de referência implementadas no projeto: **Round Robin** (FIFO puro) e **Prioridade estática** (só prioridade, sem envelhecimento). Tabelas completas em `resultados/resultados.md` e `resultados/resultados.csv`.

| Cenário | Indicador | Escore Adaptativo | Round Robin | Prioridade estática |
|---|---|---:|---:|---:|
| Baixa (`light`) | Espera média | 0,01 | 0,01 | 0,01 |
| | Utilização CPU 1 / CPU 2 | 52,2% / 52,4% | igual | igual |
| Moderada (`moderate`) | Espera média | **87,17** | 94,39 | 94,14 |
| | Conclusão média | **94,08** | 101,30 | 101,05 |
| | Conclusão média prioridade 1 | **59,44** | 90,81 | 65,86 |
| | Conclusão média prioridade 5 | 126,82 | **101,79** | 210,74 |
| | Espera máxima | 210 | **168** | 367 |
| Alta (`heavy`) | Espera média | **670,69** | 681,82 | 681,79 |
| | Conclusão média prioridade 1 | **613,53** | 668,44 | 641,01 |
| | Tempo pós-geração para esvaziar | 1347 | 1346 | 1345 |
| Picos (`burst`) | Espera média | **174,06** | 182,61 | 181,83 |
| | Conclusão média prioridade 1 | **134,84** | 174,04 | 146,67 |
| | Espera máxima | 393 | **354** | 490 |

Utilização nas demandas moderada, alta e picos: ≈ 100% nas duas CPUs, nas três estratégias.

## 8. Análise

**Baixa demanda.** São 145 processos somando 1048 unidades de CPU em 1000 unidades de tempo: a carga é ~52% da capacidade dos dois núcleos. Quase nunca há fila, então todas as estratégias dão o mesmo resultado e a espera é praticamente zero. O balanceamento deixa as duas CPUs com ~52% cada (sem ele, a CPU 1 ficava com 74% e a CPU 2 com 30%).

**Demanda moderada, alta e picos.** A demanda passa da capacidade dos dois núcleos (trabalho gerado ÷ 2×1000: moderada 116%, picos 134%, alta 234%). As duas CPUs ficam ~100% ocupadas em qualquer estratégia e o instante final é praticamente o mesmo: **nenhum escalonador cria capacidade**, ele só decide **quem espera**. Por isso o "tempo pós-geração" (161, 1347 e 346 unidades) depende do volume, não da estratégia.

O que a estratégia muda:

- **Espera e conclusão médias menores** (−7,6% na moderada, −4,7% nos picos, −1,6% na alta em relação ao Round Robin), porque processos curtos saem antes.
- **Processos de prioridade 1 terminam muito antes**: −35% na moderada e −23% nos picos em relação ao Round Robin.
- **Sem inanição**: na prioridade estática, os processos de prioridade 5 chegam a esperar 367 (moderada) e 490 (picos). O envelhecimento do Escore Adaptativo reduz isso para 210 e 393.

Na alta demanda o ganho é pequeno porque a fila externa chega a ~370 processos e quase toda a espera é a fila andando; o envelhecimento limita quanto um processo pode ser ultrapassado (ver seção 4), então a ordem fica próxima da ordem de chegada.

### Sensibilidade (resultados/resultados.md, última seção)

- **Pe = 0,25** (envelhecimento mais fraco): espera média ainda menor (82,5 na moderada) e prioridade 1 mais rápida, mas a espera máxima sobe (259) e a prioridade 5 piora. **Pe = 1,0** faz o contrário. O padrão 0,5 é um meio-termo.
- **Sem peso de tempo (Pt = 0)**: a espera média piora (94,7 na moderada) → o termo de tempo restante é o que reduz a média.
- **Sem peso de prioridade (Pp = 0)**: média igual, mas a prioridade 1 perde a vantagem → o termo de prioridade é o que dá o tratamento diferenciado.
- **Limite de admitidos**: 4 dá médias um pouco melhores que 10, e 20 piora. Com mais processos admitidos, mais deles dividem a CPU em quantums e todos terminam mais tarde.

## 9. Vantagens e limitações

**Vantagens**
- Combina prioridade, processos curtos primeiro e envelhecimento em uma fórmula só, fácil de explicar e de ajustar.
- Sem inanição: o tempo que um processo pode ser ultrapassado é limitado.
- As duas CPUs ficam balanceadas e o processo continua no mesmo núcleo quando possível.

**Limitações**
- Usa o tempo de execução, que em um sistema real não é conhecido com exatidão (teria que ser estimado).
- Com demanda muito acima da capacidade, nenhuma estratégia evita filas enormes; seria preciso mais núcleos ou recusar processos.
- Processos de prioridade baixa e longos terminam mais tarde que no Round Robin (é a troca por atender melhor os prioritários).
- Os pesos foram escolhidos testando com a semente do professor; outra carga pode pedir outros pesos.
