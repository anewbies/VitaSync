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

## Download do APK (Android 8.0+)

Baixe o aplicativo compilado diretamente:

- **[Baixar VitaSync-v1.0.0.apk](https://github.com/anewbies/VitaSync/raw/main/apk/VitaSync-v1.0.0.apk)** (`arm64-v8a` + `armeabi-v7a`, 61,3 MB)

### Como instalar no celular
1. Toque no link acima pelo navegador do celular Android para baixar o arquivo `VitaSync-v1.0.0.apk`.
2. Abra o arquivo baixado e permita a instalação de fontes desconhecidas se solicitado.
3. No aplicativo, abra a aba **G. Health** para conectar ao **Google Health Connect**.

## Compilação

```bash
./gradlew testDebugUnitTest assembleRelease
```
