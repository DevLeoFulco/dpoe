# ADR-0001: Arquitetura modular com núcleo determinístico puro em Java 21

- **Status:** Aceito
- **Data:** 2026-12-11
- **Autor:** Leandresson Fulco

## Contexto
O DPOE (Deterministic Prompt Optimization Engine) tem como proposta analisar prompts técnicos, aplicar transformações determinísticas sem depender de chamadas a modelos generativos durante a otimização, medir consumo por tokenizador e estimar custos de entrada. No futuro, esse núcleo poderá ser consumido por API REST, biblioteca Java, CLI, plugins ou middlewares.

## Decisão
Estruturar o projeto como um monorepositório Maven multi-módulo em Java 21, isolando o núcleo (`dpoe-domain`, `prompt-parser`, `constraint-validator`, `token-analyzer`, `cost-analyzer`, `optimization-engine`) de frameworks web (como Spring Boot) e da interface gráfica. O `dpoe-domain` concentra os contratos e modelos imutáveis (`record` e `enum`) sem dependências externas de runtime.

## Alternativas consideradas
- **Iniciar direto com aplicação Spring Boot monolítica:** mais rápido para expor um endpoint HTTP inicial, porém aumenta o risco de acoplar regras de negócio e algoritmos matemáticos ao ciclo de vida ou às dependências do framework.
- **Utilizar um LLM para otimizar prompts:** contraria o princípio central do DPOE de otimização determinística, previsível, auditável e sem custo/latência de inferência generativa na etapa de otimização.

## Consequências
- **Positivas:** facilita testes unitários rápidos e isolados, favorece clareza de responsabilidades (SRP), permite reuso do núcleo em diferentes interfaces e mantém a base limpa desde o início.
- **Trade-offs / Riscos:** exige mais disciplina na definição de interfaces entre módulos no começo e adia a exposição HTTP e a interface visual para etapas posteriores, após validação do motor.
