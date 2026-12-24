# VitaSync — Monitor de Saúde Android

Aplicativo Android nativo (Kotlin + Jetpack Compose + Material 3) para monitoramento completo de saúde integrado ao **Google Health Connect**.

## Funcionalidades

- **Dashboard Diário**: anel de calorias (kcal) e barras de progresso de carboidratos, proteínas e gorduras, além dos cartões de peso atual e qualidade do sono.
- **Scanner de Alimentos (CameraX + Google ML Kit)**:
  - Leitura automática de **código de barras** consultando a base aberta **Open Food Facts Brasil**.
  - **Foto / Rótulo Nutricional (OCR + IA local)**: leitura de tabelas nutricionais (padrão ANVISA) e identificação visual de alimentos in natura cruzada com a **Tabela TACO** offline.
  - Ajuste de porção em gramas com recálculo imediato de calorias, proteínas, carboidratos e gorduras.
- **Controle de Peso**: registro de pesagens, cálculo automático de IMC, meta de peso e gráfico de evolução.
- **Qualidade do Sono**: pontuação de qualidade (0–100%), duração total e distribuição de estágios (Profundo, REM, Leve e Acordado).
- **Google Health Connect**: sincronização bidirecional oficial (`androidx.health.connect:connect-client:1.1.0`) para `WeightRecord`, `NutritionRecord` e `SleepSessionRecord`.

## Compilação

```bash
./gradlew testDebugUnitTest assembleRelease
```

O APK compilado estará disponível na aba **Releases** deste repositório privado.
