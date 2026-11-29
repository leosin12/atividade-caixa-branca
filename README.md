# ATIVIDADE INDIVIDUAL — CAIXA BRANCA E REFATORAÇÃO EM JAVA (CENÁRIO 3)

## 1. Introdução e Identificação do Cenário
Este repositório reúne a atividade individual de revisão de caixa branca, grafos de fluxo de controle, complexidade ciclomática, testes e refatoração do **Cenário 3 — Processamento de Pedidos** em Java.

Comparamos a classe original `ProcessadorPedidos` com a versão corrigida em `revisado/ProcessadorPedidosRevisado.java` [cite: 11].

- **Autor:** Leonardo de Sousa Lopes (RA: 251633) [cite: 11]
- **Cenário:** Cenário 3 — Processamento de Pedidos [cite: 11]
- **Estrutura de pastas:**
  ```text
  atividade-caixa-branca/
  ├── original/
  ├── revisado/
  ├── testes/
  ├── diagramas/
  ├── evidencias/
  ├── PLANO_DE_TESTE.xlsx
  └── README.md
  ```

---

## 2. Instruções de Execução
Na raiz do repositório, compile e execute:

```bash
javac -d out revisado/ProcessadorPedidosRevisado.java testes/Teste.java
java -cp out revisado.Teste
```

Para testar o código original:

```bash
javac -d out original/ProcessadorPedidos.java
java -cp out original.Teste
```

---

## 3. Análise Estática
A revisão estática do código original está registrada na aba **`CAIXA BRANCO (ESTÁTICO)`** de **`PLANO_DE_TESTE.xlsx`** [cite: 11].

Principais pontos encontrados no código original:
- Falta de Javadoc e uso de números mágicos (`0.08`, `0.03`, `0.90` e `100`) [cite: 3, 11].
- Falta de validação de nulos (`pagamento == null`, `precos == null`), valores negativos e diferença entre maiúsculas e minúsculas (`"credito"`, `"pix"`) [cite: 1, 3, 11].
- Atributo `aprovado` não reiniciado no início de `processar(...)`, mantendo `true` de um pedido anterior quando o seguinte falha [cite: 3, 11].
- Bloco `catch (RuntimeException e)` vazio escondendo erros [cite: 3, 11].

---

## 4. Grafos de Fluxo de Controle
Os grafos abaixo foram feitos sobre o código original para `calcularAcrescimo(...)` e `processar(...)` [cite: 9, 10, 11].

- **Convenções:** losangos indicam decisões (`if`, `switch`, `for`), retângulos indicam instruções/retornos e setas tracejadas indicam desvios de exceção [cite: 9, 10, 11].

- **Grafo 1 — `calcularAcrescimo(...)`:**  
  ![Grafo de Fluxo — calcularAcrescimo](diagramas/cfg_original_calcular_acrescimo.png) [cite: 10, 11]

- **Grafo 2 — `processar(...)`:**  
  ![Grafo de Fluxo — processar](diagramas/cfg_original_processar.png) [cite: 9, 11]

---

## 5. Cálculo de V(G)
Usando $V(G) = E - N + 2P$ com $P = 1$ (e conferindo por decisões $+ 1$):

| Método (Original) | Nós ($N$) | Arestas ($E$) | $V(G)$ | Conferência |
| :--- | :---: | :---: | :---: | :--- |
| `calcularAcrescimo(...)` | 9 | 12 | **5** | 4 ramificações $+ 1 = 5$ |
| `processar(...)` | 11 | 15 | **6** | 5 ramificações $+ 1 = 6$ | [cite: 9, 10, 11]

---

## 6. Caminhos Básicos Independentes

### `calcularAcrescimo(...)` — 5 caminhos
1. `N1 -> N2 -> N9`: `pagamento == null` (`NullPointerException`) [cite: 10, 11].
2. `N1 -> N3 -> N9`: `pagamento` é `"PIX"` (retorna `0.0`) [cite: 10, 11].
3. `N1 -> N4 -> N5 -> N6 -> N9`: `"CREDITO"` com `parcelas > 1` (`subtotal * 0.08`) [cite: 10, 11].
4. `N1 -> N4 -> N5 -> N7 -> N9`: `"CREDITO"` com `parcelas <= 1` (`subtotal * 0.03`) [cite: 10, 11].
5. `N1 -> N4 -> N8 -> N9`: outro valor (`default`, retorna `0.0`) [cite: 10, 11].

### `processar(...)` — 6 caminhos
1. `N1 -> N2 -> N4 -> N6 -> N7 -> N8 -> N10 -> N11`: vetor vazio, sem VIP, aprovado [cite: 9, 11].
2. `N1 -> N2 -> N3 -> N2 -> N4 -> N6 -> N7 -> N8 -> N10 -> N11`: percorre laço, sem VIP, aprovado [cite: 9, 11].
3. `N1 -> N2 -> N3 -> N2 -> N4 -> N5 -> N6 -> N7 -> N8 -> N10 -> N11`: aplica desconto VIP (`subtotal > 100`) [cite: 9, 11].
4. `N1 -> N2 -> N3 -> N2 -> N4 -> N6 -> N7 -> N10 -> N11`: total negativo, não aprova [cite: 9, 11].
5. `N1 -> N2 -> N9 -> N10 -> N11`: `precos == null` cai no `catch` [cite: 9, 11].
6. `N1 -> N2 -> N3 -> N2 -> N4 -> N6 -> N9 -> N10 -> N11`: exceção em `calcularAcrescimo` cai no `catch` [cite: 9, 11].

### Simulação e *Test Doubles*
Como `processar(...)` chama `calcularAcrescimo(...)` diretamente e guarda `aprovado` e `ultimoTotal` na instância, testes de falha isolada podem usar **Stubs/Spies** (se extraída interface) e chamadas sequenciais para verificar reset de estado [cite: 11].

---

## 7. Matriz de Casos de Teste

| ID | Método | Caminho | Entrada | Esperado | Original | Revisado | Situação |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| CT-01 | `calcularAcrescimo` | CB2 | `"PIX", 100.0, 1` | `0.0` | `0.0` | `0.0` | Passou |
| CT-02 | `calcularAcrescimo` | CB4 | `"CREDITO", 100.0, 1` | `3.0` | `3.0` | `3.0` | Passou |
| CT-03 | `calcularAcrescimo` | CB3 | `"CREDITO", 100.0, 3` | `8.0` | `8.0` | `8.0` | Passou |
| CT-04 | `calcularAcrescimo` | CB5 | `"credito", 100.0, 3` | `8.0` | `0.0` | `8.0` | Corrigido |
| CT-05 | `calcularAcrescimo` | CB1 | `null, 100.0, 1` | Exceção clara | `NullPointerException` | `IllegalArgumentException` | Corrigido |
| CT-06 | `processar` | CB3 | `[60.0, 60.0], "PIX", true, 1` | `true`, `108.0` | `true`, `108.0` | `true`, `108.0` | Passou |
| CT-07 | `processar` | CB2 | `[100.0], "PIX", true, 1` | `true`, `100.0` | `true`, `100.0` | `true`, `100.0` | Passou |
| CT-08 | `processar` | CB4 | `[-50.0], "PIX", false, 1` | Erro / `false` | `true` (estado antigo) | `IllegalArgumentException` | Corrigido |
| CT-09 | `processar` | CB5 | `null, "PIX", false, 1` | Erro / `false` | `true` (erro engolido) | `NullPointerException` | Corrigido | [cite: 11]

---

## 8. Correções e Comparação Antes vs. Depois
- Adicionado Javadoc, constantes de negócio e normalização (`trim().toUpperCase()`) [cite: 1, 11].
- Validadas entradas nulas, parcelas `< 1`, subtotal `< 0` e preços negativos [cite: 1, 11].
- Reiniciado `aprovado = false` no início de `processar(...)` e removido o `catch` vazio [cite: 1, 11].

| Aspecto | Original | Revisado |
| :--- | :--- | :--- |
| Estado entre pedidos | Pode manter `true` | Reinicia `aprovado = false` |
| Exceções | `catch` vazio esconde falhas | Lança exceções explícitas |
| Entradas em minúsculo | Caem no `default` (`0.0`) | Normalizadas e calculadas |
| Clareza do código | Números mágicos, sem Javadoc | Constantes e Javadoc | [cite: 1, 11]

---

## 9. Limitações
- Tudo roda em memória, sem banco de dados ou arquivo externo [cite: 11].
- Testes executados via classe `Teste` em Java puro (sem JUnit) [cite: 11].

---

## 10. Conclusão e Referências
A análise estática, os grafos e o cálculo de $V(G)$ mostraram os pontos críticos do código original, e a refatoração tornou o processamento mais seguro, legível e previsível [cite: 11].

- PRESSMAN, R. S.; MAXIM, B. R. *Engenharia de Software*. 8. ed. AMGH, 2016 [cite: 11].
- MCCABE, T. J. *A Complexity Measure*. IEEE TSE, 1976 [cite: 11].
