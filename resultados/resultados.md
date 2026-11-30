# Resultados dos experimentos

Parâmetros comuns: duração 1000, execução 2–12, prioridade 1–5 (1 = mais alta), semente 20261107, limite de admitidos 10, quantum 4.

Pesos do Escore Adaptativo: prioridade 3.0, tempo restante 1.0, envelhecimento 0.5.

Todas as execuções passaram na validação automática (todos os processos finalizados, cada um recebeu exatamente seu tempo de CPU, nenhum processo nos dois núcleos no mesmo instante).

## Baixa demanda (`light`)

| Indicador | Escore Adaptativo | Round Robin (base) | Prioridade estática (base) |
|---|---:|---:|---:|
| Processos gerados | 145 | 145 | 145 |
| Processos admitidos | 145 | 145 | 145 |
| Processos finalizados | 145 | 145 | 145 |
| Aguardando admissão no fim da geração | 0 | 0 | 0 |
| Pico da fila de admissão | 0 | 0 | 0 |
| Pendentes no fim da geração (externa + admitidos) | 2 | 2 | 2 |
| Tempo médio de espera | 0.01 | 0.01 | 0.01 |
| Tempo médio de conclusão | 7.24 | 7.24 | 7.24 |
| Tempo médio de resposta | 0.01 | 0.01 | 0.01 |
| Espera máxima | 1 | 1 | 1 |
| Utilização CPU 1 | 52.2% | 52.2% | 52.2% |
| Utilização CPU 2 | 52.4% | 52.4% | 52.4% |
| Instante final | 1001 | 1001 | 1001 |
| Tempo pós-geração para esvaziar | 1 | 1 | 1 |
| Trocas de contexto | 310 | 310 | 310 |
| Conclusão média — prioridade 1 | 6.98 | 6.98 | 6.98 |
| Conclusão média — prioridade 2 | 7.06 | 7.06 | 7.06 |
| Conclusão média — prioridade 3 | 7.61 | 7.61 | 7.61 |
| Conclusão média — prioridade 4 | 7.14 | 7.14 | 7.14 |
| Conclusão média — prioridade 5 | 7.43 | 7.43 | 7.43 |

## Demanda moderada (`moderate`)

| Indicador | Escore Adaptativo | Round Robin (base) | Prioridade estática (base) |
|---|---:|---:|---:|
| Processos gerados | 335 | 335 | 335 |
| Processos admitidos | 335 | 335 | 335 |
| Processos finalizados | 335 | 335 | 335 |
| Aguardando admissão no fim da geração | 35 | 39 | 39 |
| Pico da fila de admissão | 37 | 40 | 40 |
| Pendentes no fim da geração (externa + admitidos) | 44 | 49 | 49 |
| Tempo médio de espera | 87.17 | 94.39 | 94.14 |
| Tempo médio de conclusão | 94.08 | 101.30 | 101.05 |
| Tempo médio de resposta | 76.85 | 81.21 | 81.05 |
| Espera máxima | 210 | 168 | 367 |
| Utilização CPU 1 | 99.7% | 99.9% | 99.6% |
| Utilização CPU 2 | 99.7% | 99.7% | 99.7% |
| Instante final | 1161 | 1160 | 1162 |
| Tempo pós-geração para esvaziar | 161 | 160 | 162 |
| Trocas de contexto | 690 | 690 | 690 |
| Conclusão média — prioridade 1 | 59.44 | 90.81 | 65.86 |
| Conclusão média — prioridade 2 | 84.37 | 108.40 | 83.63 |
| Conclusão média — prioridade 3 | 97.06 | 105.86 | 78.73 |
| Conclusão média — prioridade 4 | 106.09 | 100.66 | 77.82 |
| Conclusão média — prioridade 5 | 126.82 | 101.79 | 210.74 |

## Alta demanda (`heavy`)

| Indicador | Escore Adaptativo | Round Robin (base) | Prioridade estática (base) |
|---|---:|---:|---:|
| Processos gerados | 670 | 670 | 670 |
| Processos admitidos | 670 | 670 | 670 |
| Processos finalizados | 670 | 670 | 670 |
| Aguardando admissão no fim da geração | 368 | 374 | 373 |
| Pico da fila de admissão | 368 | 374 | 374 |
| Pendentes no fim da geração (externa + admitidos) | 377 | 384 | 383 |
| Tempo médio de espera | 670.69 | 681.82 | 681.79 |
| Tempo médio de conclusão | 677.69 | 688.81 | 688.79 |
| Tempo médio de resposta | 659.37 | 667.53 | 667.43 |
| Espera máxima | 1374 | 1347 | 1376 |
| Utilização CPU 1 | 99.8% | 100.0% | 100.0% |
| Utilização CPU 2 | 100.0% | 99.9% | 100.0% |
| Instante final | 2347 | 2346 | 2345 |
| Tempo pós-geração para esvaziar | 1347 | 1346 | 1345 |
| Trocas de contexto | 1389 | 1389 | 1389 |
| Conclusão média — prioridade 1 | 613.53 | 668.44 | 641.01 |
| Conclusão média — prioridade 2 | 678.30 | 713.41 | 686.33 |
| Conclusão média — prioridade 3 | 638.89 | 652.97 | 625.48 |
| Conclusão média — prioridade 4 | 688.60 | 677.04 | 650.19 |
| Conclusão média — prioridade 5 | 773.58 | 737.05 | 845.83 |

## Picos de demanda (`burst`)

| Indicador | Escore Adaptativo | Round Robin (base) | Prioridade estática (base) |
|---|---:|---:|---:|
| Processos gerados | 387 | 387 | 387 |
| Processos admitidos | 387 | 387 | 387 |
| Processos finalizados | 387 | 387 | 387 |
| Aguardando admissão no fim da geração | 87 | 91 | 90 |
| Pico da fila de admissão | 89 | 92 | 93 |
| Pendentes no fim da geração (externa + admitidos) | 96 | 101 | 100 |
| Tempo médio de espera | 174.06 | 182.61 | 181.83 |
| Tempo médio de conclusão | 180.99 | 189.55 | 188.77 |
| Tempo médio de resposta | 162.96 | 168.73 | 167.92 |
| Espera máxima | 393 | 354 | 490 |
| Utilização CPU 1 | 100.0% | 99.6% | 99.9% |
| Utilização CPU 2 | 99.5% | 99.9% | 99.9% |
| Instante final | 1346 | 1346 | 1344 |
| Tempo pós-geração para esvaziar | 346 | 346 | 344 |
| Trocas de contexto | 800 | 800 | 800 |
| Conclusão média — prioridade 1 | 134.84 | 174.04 | 146.67 |
| Conclusão média — prioridade 2 | 170.68 | 198.14 | 171.80 |
| Conclusão média — prioridade 3 | 178.17 | 189.45 | 162.42 |
| Conclusão média — prioridade 4 | 205.68 | 196.68 | 170.46 |
| Conclusão média — prioridade 5 | 219.88 | 191.96 | 304.90 |

## Sensibilidade do Escore Adaptativo

Mesma semente; varia um parâmetro por vez em relação ao padrão.

| Variação | Cenário | Espera média | Conclusão média | Espera máxima | Conclusão prio 1 | Conclusão prio 5 | Fim |
|---|---|---:|---:|---:|---:|---:|---:|
| Padrão (Pp=3, Pt=1, Pe=0,5, admissão por escore, limite 10) | moderate | 87.17 | 94.08 | 210 | 59.44 | 126.82 | 1161 |
| Padrão (Pp=3, Pt=1, Pe=0,5, admissão por escore, limite 10) | heavy | 670.69 | 677.69 | 1374 | 613.53 | 773.58 | 2347 |
| Padrão (Pp=3, Pt=1, Pe=0,5, admissão por escore, limite 10) | burst | 174.06 | 180.99 | 393 | 134.84 | 219.88 | 1346 |
| Admissão FIFO | moderate | 89.34 | 96.25 | 197 | 68.63 | 120.08 | 1161 |
| Admissão FIFO | heavy | 676.71 | 683.71 | 1361 | 643.51 | 755.20 | 2347 |
| Admissão FIFO | burst | 177.15 | 184.09 | 375 | 149.77 | 210.49 | 1348 |
| Envelhecimento Pe=0,25 | moderate | 82.54 | 89.45 | 259 | 44.43 | 146.50 | 1164 |
| Envelhecimento Pe=0,25 | heavy | 662.40 | 669.39 | 1392 | 575.53 | 802.18 | 2345 |
| Envelhecimento Pe=0,25 | burst | 168.42 | 175.36 | 422 | 113.98 | 241.63 | 1346 |
| Envelhecimento Pe=1,0 | moderate | 90.86 | 97.77 | 178 | 74.43 | 114.98 | 1162 |
| Envelhecimento Pe=1,0 | heavy | 676.52 | 683.51 | 1362 | 639.76 | 754.91 | 2346 |
| Envelhecimento Pe=1,0 | burst | 177.91 | 184.85 | 368 | 151.43 | 207.88 | 1345 |
| Sem peso de prioridade (Pp=0) | moderate | 87.00 | 93.91 | 173 | 84.75 | 95.35 | 1160 |
| Sem peso de prioridade (Pp=0) | heavy | 670.67 | 677.67 | 1353 | 656.56 | 726.22 | 2348 |
| Sem peso de prioridade (Pp=0) | burst | 173.64 | 180.58 | 358 | 164.33 | 183.44 | 1346 |
| Sem peso de tempo (Pt=0) | moderate | 94.68 | 101.59 | 202 | 64.36 | 135.73 | 1162 |
| Sem peso de tempo (Pt=0) | heavy | 682.16 | 689.16 | 1371 | 622.88 | 785.53 | 2345 |
| Sem peso de tempo (Pt=0) | burst | 182.11 | 189.04 | 385 | 140.13 | 229.17 | 1346 |
| Limite de admitidos 4 | moderate | 85.04 | 91.96 | 184 | 65.97 | 115.34 | 1161 |
| Limite de admitidos 4 | heavy | 668.40 | 675.40 | 1373 | 624.35 | 761.52 | 2349 |
| Limite de admitidos 4 | burst | 171.44 | 178.38 | 368 | 143.82 | 206.57 | 1345 |
| Limite de admitidos 20 | moderate | 92.99 | 99.90 | 248 | 63.08 | 134.13 | 1163 |
| Limite de admitidos 20 | heavy | 678.35 | 685.35 | 1382 | 618.02 | 780.91 | 2345 |
| Limite de admitidos 20 | burst | 180.93 | 187.86 | 406 | 138.10 | 228.97 | 1345 |
