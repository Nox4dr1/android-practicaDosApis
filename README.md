# Práctica: consumo de dos APIs con un mapper

App Android (Kotlin + Jetpack Compose) que cruza información de dos APIs públicas con arquitectura **MVVM**.
Un solo mapper combina ambas respuestas en el modelo `AnimalExtinto`.

**Autora:** Adriana Milenka Torrico Cardoso · Programación III · UPB

## APIs

| API | Endpoint | Aporta | Clave |
|---|---|---|---|
| [Extinct API](https://extinct-api.herokuapp.com) | `GET animal/{cantidad}` | Animal extinto: nombres, descripción, último registro, imagen, lugar | No |
| [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api) | `GET search?name=&count=&language=` | Datos del lugar: país, población, coordenadas (en español) | No |

El campo `location` de la API 1 es la llave del cruce: se envía a la API 2 para obtener los datos del lugar.

## Funcionalidades

- Lista inicial de 5 animales al azar, cada uno con los datos de su lugar.
- Buscador por nombre común, nombre científico o lugar sobre los 804 animales de la API.
- Estados de carga, error con "Reintentar" y búsqueda sin resultados.
- El estado sobrevive a la rotación de pantalla (ViewModel).

## Cómo ejecutarlo

1. Clonar: `git clone https://github.com/Nox4dr1/android-practicaDosApis.git`
2. Abrir la carpeta en Android Studio y esperar el sync de Gradle.
3. Ejecutar en un emulador o dispositivo con API 24 o superior y conexión a internet.
4. Peticiones HTTP en Logcat: filtro `OkHttp`.

> La Extinct API está alojada en Heroku y se suspende tras un periodo de inactividad:
> la primera petición puede tardar. Los tiempos de espera de OkHttp se ampliaron a 30 s por este motivo.

## Stack

| Componente | Versión |
|---|---|
| Retrofit + converter-gson | 2.11.0 |
| OkHttp logging-interceptor | 4.12.0 |
| Coroutines Android | 1.10.2 |
| Lifecycle ViewModel Compose | 2.11.0 |
| Coil Compose | 2.7.0 |
| minSdk / targetSdk | 24 / 37 |

## Documentación

- [Arquitectura](docs/arquitectura.md): capas MVVM, archivos y responsabilidades.
- [Flujo](docs/flujo.md): recorrido de los datos en la carga inicial y en la búsqueda.
