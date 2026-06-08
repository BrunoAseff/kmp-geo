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

- Foi usada uma alternativa nativa ao MOKO Geo. O enunciado permite bibliotecas alternativas compativeis, e usar as APIs nativas reduziu dependencia externa e deixou o controle de permissoes mais claro.
- A interface `LocationRepository` fica no modulo compartilhado. As implementacoes concretas ficam nas source sets de Android e iOS.
- A UI foi mantida em Compose Multiplatform para maximizar reaproveitamento entre plataformas.

## Dificuldades encontradas

- O repositorio local nao continha um projeto KMP inicial, apenas o PDF do enunciado. Foi necessario montar o app a partir de um scaffold Compose Multiplatform ja existente no ambiente.
- Permissao e geolocalizacao exigem integracao nativa diferente em cada plataforma. A principal dificuldade foi manter uma API compartilhada simples sem acoplar a UI aos detalhes de Android/iOS.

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

