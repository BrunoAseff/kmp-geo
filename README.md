# Geo KMP

Aplicativo Kotlin Multiplatform com Compose Multiplatform para Android e iOS que solicita permissao de localizacao e exibe latitude/longitude do usuario em tempo real.

## Requisitos atendidos

- Fluxo de permissao de localizacao com estado inicial, negado e concedido.
- Dashboard com latitude e longitude atuais.
- Atualizacao em tempo real enquanto o rastreamento estiver ativo.
- Separacao entre `ui`, `domain` e `data`.

## Estrutura

- `composeApp/src/commonMain`: UI compartilhada, modelos de dominio, use case e view model.
- `composeApp/src/androidMain`: implementacao Android com `LocationManager` e permissao via `ActivityResult`.
- `composeApp/src/iosMain`: implementacao iOS com `CLLocationManager`.

## Decisoes tecnicas

- Foi usada uma estrutura separando `ui`, `domain` e `data` para deixar o codigo mais organizado.
- A interface foi feita com Compose Multiplatform para compartilhar a maior parte da tela entre Android e iOS.
- A localizacao foi tratada com implementacoes proprias para cada plataforma, mantendo uma interface comum no codigo compartilhado.

## Dificuldades encontradas

- As dificuldades que encontramos foram principalmente entender o que deveria ficar no codigo compartilhado e o que precisava ser feito separado no Android e no iOS.
- Tambem encontramos dificuldade no tratamento das permissoes de localizacao, porque cada plataforma tem seu proprio fluxo.
- Outro ponto foi organizar a atualizacao da localizacao na tela sem misturar demais a parte visual com a parte de logica.

## Como executar

### Android

```bash
./gradlew :composeApp:installDebug
```

### Desktop checks disponiveis no ambiente

```bash
./gradlew :composeApp:compileDebugKotlinAndroid
./gradlew :composeApp:check
```

### iOS

Abra `iosApp/iosApp.xcodeproj` no Xcode e execute o target `iosApp`.
