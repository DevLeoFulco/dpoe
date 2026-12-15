
---

# DPOE — Arquitetura, Decisões e Evolução

## 1. Problema real que o DPOE resolve
Em aplicações corporativas que integram LLMs, prompts técnicos repetitivos, verbosos ou com cortesias recorrentes elevam o custo de tokens de entrada e introduzem ruído desnecessário[cite: 1, 4, 8]. Otimizar prompts chamando um segundo LLM adiciona latência, custo variável e dependência externa[cite: 4, 8]. O DPOE propõe um caminho determinístico, local/controlado e auditável: analisar a estrutura do prompt, aplicar transformações seguras, validar requisitos obrigatórios e só aceitar mudanças que respeitem as restrições[cite: 1, 4, 8].

## 2. Arquitetura modular e princípios aplicados
- **Separação de fronteiras (Clean Architecture):** O núcleo em Java 21 (`dpoe-domain`, `prompt-parser`, `constraint-validator`, `token-analyzer`, `cost-analyzer`, `optimization-engine`) não depende de Spring Boot ou camada HTTP[cite: 4, 8].
- **SOLID e Design Patterns:**
  - *SRP & OCP:* Regras de extração, validação e otimização isoladas atrás de interfaces (`RequirementExtractor`, `ConstraintRule`, `ConservativeOptimizationRule`), permitindo extensão sem reescrever o orquestrador.
  - *DIP & Strategy:* Orquestradores recebem abstrações e políticas por modo (`OptimizationMode`), facilitando testes determinísticos sem mocks pesados.
  - *Imutabilidade:* Contratos e resultados modelados com `record` e `enum` (organizados em `common` no domínio e separados entre `adapter` e `usecase` nos módulos).

## 3. Linha do tempo da evolução

### Etapa 1: Fundação Maven em Java 21 e ADR-0001
- **O que foi conquistado:** Estrutura multi-módulo compilando e testando com JUnit 5, AssertJ e JaCoCo, documentando a decisão de isolar o núcleo puro[cite: 4, 8].
- **Habilidades e aprendizados:** Configuração de POM pai/agregador, gestão de dependências no IntelliJ IDEA e disciplina de documentar trade-offs antes de acumular código.
- **Gargalo vencido:** Evitar acoplamento precoce a framework web ou infraestrutura antes de provar o comportamento do motor[cite: 8].

### Etapa 2: Corpus de prompts e requisitos protegidos (`CONSERVATIVE`)
- **O que foi conquistado:** Dataset inicial (`benchmarks/datasets/conservative-seed-v1.json`) com 15 cenários técnicos e classificação de requisitos sensíveis (`NEGATION`, `VERSION`, `TECHNOLOGY`, `NUMERIC_CONSTRAINT`, `OUTPUT_FORMAT`, `EXPLICIT_CONDITION`)[cite: 5, 8].
- **Habilidades e aprendizados:** Pensar em "o que não pode quebrar" (negações, versões, limites numéricos, contratos e condições) em vez de apenas encurtar texto[cite: 4, 5, 8].
- **Gargalo vencido:** Sair de exemplos soltos para um conjunto testável de armadilhas reais de prompts técnicos[cite: 4, 8].

### Etapa 3: Validação de restrições (`constraint-validator`)
- **O que foi conquistado:** Contratos em `adapter`, implementação conservadora e roteamento por modo em `usecase`, com testes unitários passando.
- **Habilidades e aprendizados:** Modelagem explícita de violações (`ViolationReason`, `RequirementViolation`, `ValidationResult`) e separação entre políticas de validação e orquestração.
- **Gargalo vencido:** Impedir que compressões textuais apaguem negações (`sem usar Lombok`, `sem fazer SELECT *`), alterem versões ou modifiquem limites numéricos[cite: 4, 5, 8].

### Etapa 4: Extração determinística (`prompt-parser`)
- **O que foi conquistado:** Extratores modulares para negações, versões, restrições numéricas, formato/condição e tecnologias, com ordenação por posição (`startIndex`/`endIndex`) e testes cobrindo o fluxo com o validador.
- **Habilidades e aprendizados:** Desenho de expressões regulares determinísticas, cálculo de spans sem estourar limites de string e testes integrados entre parser e validador.
- **Gargalo vencido:** Transformar texto livre em requisitos estruturados e auditáveis sem usar modelos generativos[cite: 4, 8].

### Etapa 5: Orquestração e fallback seguro (`optimization-engine`)
- **O que foi conquistado:** Motor `DefaultPromptOptimizationEngine` aplicando regras conservadoras, verificando proteção de requisitos antes/durante transformações, validando o candidato final e fazendo fallback seguro para o prompt original quando não há ganho válido ou há rejeição[cite: 4, 8].
- **Habilidades e aprendizados:** Controle de fluxo determinístico, transparência via `OptimizationResult` / `TransformationRecord` e design de fail-safe (nunca entregar um prompt corrompido por uma regra falha).
- **Gargalo vencido:** Garantir que falhas de regra ou casos sem oportunidade de otimização degradem com segurança para o texto original[cite: 4, 8].

## 4. Próximos gargalos a resolver
- **Medição real de tokens e custo:** Conectar `token-analyzer` e `cost-analyzer` para que a decisão de aceitar um candidato considere contagem real por tokenizador e impacto econômico, não apenas redução de caracteres[cite: 4, 8].
- **Casos de borda linguísticos:** Refinar ambiguidades em negações compostas, múltiplas cláusulas na mesma frase e prompts técnicos em português e inglês.
