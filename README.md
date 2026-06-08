# Geo KMP

Aplicativo Kotlin Multiplatform com Compose Multiplatform para Android e iOS que solicita permissão de localização e exibe latitude/longitude do usuário em tempo real.

## Requisitos atendidos

- Fluxo de permissão de localização com estado inicial, negado e concedido.
- Dashboard com latitude e longitude atuais.
- Atualização em tempo real enquanto o rastreamento estiver ativo.
- Separacao entre `ui`, `domain` e `data`.

## Estrutura

- `composeApp/src/commonMain`: UI compartilhada, modelos de dominio, use case e view model.
- `composeApp/src/androidMain`: implementação Android com `LocationManager` e permissão via `ActivityResult`.
- `composeApp/src/iosMain`: implementação iOS com `CLLocationManager`.

## Decisões técnicas

- Foi usada uma estrutura separando `ui`, `domain` e `data` para deixar o código mais organizado.
- A interface foi feita com Compose Multiplatform para compartilhar a maior parte da tela entre Android e iOS.
- A localização foi tratada com implementações próprias para cada plataforma, mantendo uma interface comum no código compartilhado.

## Dificuldades encontradas

- As dificuldades que encontramos foram principalmente entender o que deveria ficar no código compartilhado e o que precisava ser feito separado no Android e no iOS.
- Também encontramos dificuldade no tratamento das permissões de localização, porque cada plataforma tem seu próprio fluxo.
- Outro ponto foi organizar a atualização da localização na tela sem misturar demais a parte visual com a parte de lógica.

## Como executar

### Android

```bash
./gradlew :composeApp:installDebug
```

### Desktop checks disponíveis no ambiente

```bash
./gradlew :composeApp:compileDebugKotlinAndroid
./gradlew :composeApp:check
```

### iOS

Abra `iosApp/iosApp.xcodeproj` no Xcode e execute o target `iosApp`.
