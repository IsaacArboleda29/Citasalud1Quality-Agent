<!--
Sync Impact Report
Version change: (template) → 1.0.0
Modified principles: N/A (initial ratification from template placeholders)
Added sections:
  - I. Clean Architecture (Robert C. Martin)
  - II. BDD Testing Discipline (Unit, Integration, Functional)
  - III. SOLID, YAGNI & DRY
  - IV. API-First con OpenAPI
  - V. Cobertura de Pruebas con JaCoCo
  - Additional Constraints (technology stack)
  - Development Workflow & Quality Gates
  - Governance
Removed sections: none (template placeholders replaced)
Templates requiring updates:
  - .specify/templates/plan-template.md ✅ (generic "Constitution Check" gate references this file; no edits needed)
  - .specify/templates/spec-template.md ✅ (no constitution-specific references found; no edits needed)
  - .specify/templates/tasks-template.md ✅ (no constitution-specific references found; no edits needed)
  - .specify/templates/checklist-template.md ✅ (generic; no edits needed)
Follow-up TODOs: none
-->

# citaSalud1-service Constitution

## Core Principles

### I. Clean Architecture (Robert C. Martin)
El proyecto MUST organizarse siguiendo la Arquitectura Limpia (Clean Architecture)
de Robert C. Martin. Las capas MUST respetar la Regla de Dependencia: las
dependencias de código fuente solo pueden apuntar hacia adentro (de infraestructura
→ interfaz/adaptadores → casos de uso/aplicación → entidades/dominio), nunca al
revés. El dominio y los casos de uso MUST permanecer independientes de frameworks,
de la base de datos, de la interfaz web y de cualquier detalle de infraestructura
(Spring, JPA, H2, etc.). La comunicación entre capas externas e internas MUST
realizarse mediante interfaces/puertos definidos por la capa interna, e
implementados por la capa externa (Dependency Inversion). Los modelos de
persistencia (entidades JPA) y los modelos de transporte (DTOs de API) MUST
mantenerse separados de las entidades de dominio.
**Rationale**: Aislar las reglas de negocio de los detalles técnicos permite que
el dominio sea testeable de forma aislada, que los frameworks y la infraestructura
puedan reemplazarse sin reescribir la lógica de negocio, y reduce el acoplamiento
a lo largo del ciclo de vida del proyecto.

### II. BDD Testing Discipline (Unit, Integration, Functional)
Todo comportamiento observable MUST especificarse y verificarse mediante
Behavior-Driven Development (BDD), expresando los casos en el formato
Given/When/Then (Dado/Cuando/Entonces) antes o durante la implementación. MUST
existir cobertura en los tres niveles de prueba:
- **Pruebas unitarias**: validan una unidad de dominio o caso de uso en
  aislamiento, con dependencias externas dobladas (mocks/stubs).
- **Pruebas de integración**: validan la colaboración entre componentes reales
  (por ejemplo, repositorios JPA contra la base de datos, adaptadores externos).
- **Pruebas funcionales**: validan un flujo completo de negocio a través de la
  API expuesta (contrato OpenAPI), simulando el uso real del sistema.
Las pruebas MUST nombrarse y estructurarse de forma que expresen el escenario de
negocio (no solo el método técnico invocado). Los tres niveles MUST ejecutarse en
la tubería de integración continua antes de fusionar cambios.
**Rationale**: BDD asegura que las pruebas documenten el comportamiento esperado
del sistema en lenguaje comprensible para negocio y técnica a la vez, y la
triple capa de pruebas detecta fallos tanto en la lógica aislada como en la
integración real y en el flujo de usuario final.

### III. SOLID, YAGNI & DRY
Todo código nuevo o modificado MUST cumplir los principios SOLID (Single
Responsibility, Open/Closed, Liskov Substitution, Interface Segregation,
Dependency Inversion). MUST aplicarse YAGNI ("You Aren't Gonna Need It"):
no se implementa funcionalidad, abstracciones o configuraciones especulativas
que no estén respaldadas por un requisito actual. MUST aplicarse DRY
("Don't Repeat Yourself"): la duplicación de lógica de negocio o de reglas de
validación MUST eliminarse mediante una única fuente de verdad, evitando a la
vez abstracciones prematuras que violen YAGNI. Ante conflicto entre DRY y
simplicidad, se prioriza la solución más simple que no introduzca duplicación
de reglas de negocio.
**Rationale**: Estos principios mantienen el código mantenible, extensible y
libre de complejidad accidental, y previenen tanto la sobre-ingeniería como la
duplicación que genera inconsistencias futuras.

### IV. API-First con OpenAPI
Toda funcionalidad expuesta como API MUST diseñarse siguiendo el enfoque
API-First: el contrato OpenAPI (`openapi.yaml`/`openapi.json`) MUST crearse o
actualizarse antes o junto con la implementación, y MUST ser la fuente única de
verdad del contrato. El código (controladores, DTOs, clientes) MUST generarse o
validarse a partir del contrato utilizando `openapi-generator`; está prohibido
introducir endpoints o modelos de request/response que diverjan del contrato
publicado sin antes actualizar dicho contrato. Cualquier cambio incompatible en
el contrato MUST tratarse como un cambio de versión de API (breaking change) y
documentarse explícitamente.
**Rationale**: Definir el contrato primero garantiza consistencia entre
frontend, backend y consumidores externos, habilita generación automática de
código y documentación siempre sincronizada, y evita la deriva entre lo
documentado y lo implementado.

### V. Cobertura de Pruebas con JaCoCo
La cobertura de pruebas MUST medirse con JaCoCo en cada build. MUST cumplirse:
cobertura por clase > 80% y cobertura global del proyecto ≥ 80%. El build MUST
fallar (quality gate) si alguna de estas métricas no se cumple. Los reportes de
JaCoCo MUST generarse en cada ejecución de la tubería de integración continua y
MUST estar disponibles como artefacto de build para su revisión.
**Rationale**: Un umbral de cobertura verificado automáticamente evita
regresiones silenciosas en la calidad de pruebas y hace visible, de forma
objetiva, qué clases quedan insuficientemente probadas.

## Additional Constraints

- **Stack tecnológico**: Java 25 (toolchain Gradle), Spring Boot, Spring Data
  JPA, Spring Web MVC, Lombok, H2 (desarrollo/pruebas). Cualquier cambio de
  stack MUST ser compatible con los principios de Arquitectura Limpia (no
  filtrar dependencias de framework hacia el dominio).
- **Generación de código API**: `openapi-generator` MUST integrarse en el
  pipeline de build (Gradle) para generar interfaces de controlador y/o modelos
  a partir del contrato OpenAPI versionado en el repositorio.
- **Reportes de cobertura**: el plugin `jacoco` MUST configurarse en
  `build.gradle` con reglas de verificación (`violationRules`) que hagan
  cumplir los umbrales de la Sección V.

## Development Workflow & Quality Gates

- Toda Pull Request MUST verificar cumplimiento de los cinco principios
  anteriores antes de aprobarse.
- Toda PR que agregue o modifique un endpoint MUST incluir la actualización
  correspondiente del contrato OpenAPI y la regeneración de código vía
  `openapi-generator`.
- Toda PR MUST incluir las pruebas BDD correspondientes (unitarias,
  integración y/o funcionales según el alcance del cambio) antes de
  fusionarse.
- El build MUST ejecutar JaCoCo y MUST rechazarse (quality gate) si no se
  cumplen los umbrales de cobertura (por clase > 80%, global ≥ 80%).
- Cualquier violación justificada de un principio (por ejemplo, una excepción
  temporal de cobertura) MUST documentarse explícitamente en el plan de la
  funcionalidad (sección "Complexity Tracking" del plan) con su justificación
  y alternativa más simple descartada.

## Governance

Esta Constitución prevalece sobre cualquier otra práctica, convención o
preferencia individual dentro del proyecto `citaSalud1-service`. En caso de
conflicto entre esta Constitución y cualquier otro documento (README, guías de
estilo, comentarios de código), esta Constitución tiene precedencia.

**Procedimiento de enmienda**: Toda propuesta de modificación de esta
Constitución MUST documentarse como una Pull Request específica que describa
el principio afectado, la motivación del cambio y el impacto en artefactos
dependientes (plantillas de plan, spec, tasks). MUST aprobarse por al menos un
revisor técnico antes de fusionarse.

**Política de versionado**: Esta Constitución sigue versionado semántico
(MAJOR.MINOR.PATCH):
- **MAJOR**: eliminación o redefinición incompatible de un principio existente.
- **MINOR**: adición de un nuevo principio o expansión material de una guía
  existente.
- **PATCH**: aclaraciones, correcciones de redacción o refinamientos no
  semánticos.

**Revisión de cumplimiento**: Toda Pull Request y todo plan de implementación
(`plan.md`) MUST incluir una verificación explícita contra los principios de
esta Constitución (sección "Constitution Check"). La complejidad adicional no
justificada MUST resolverse simplificando el diseño antes de la aprobación.

**Version**: 1.0.0 | **Ratified**: 2026-07-05 | **Last Amended**: 2026-07-05
