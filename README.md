# hikvision-isapi

Kotlin/Java SDK для взаимодействия с Hikvision и HiWatch ISAPI через HTTP.

## Содержание

- [Обзор](#обзор)
- [Подключение](#подключение)
- [Возможности](#возможности)
  - [Создание клиента](#создание-клиента)
  - [Каналы камеры](#каналы-камеры)
  - [RTSP-потоки](#rtsp-потоки)
- [Поддерживаемые API](#поддерживаемые-api)
  - [Channel API](#channel-api)
  - [Stream API](#stream-api)
  - [Admin Access API](#admin-access-api)

## Обзор

`hikvision-isapi` — библиотека для программного взаимодействия с Hikvision и HiWatch устройствами через ISAPI.

ISAPI — HTTP/XML-интерфейс устройств Hikvision.

Проект находится в разработке. Сейчас реализованы read-only сценарии для каналов, RTSP-потоков
и портов доступа.

## Подключение

Подключить библиотеку можно напрямую из GitHub через [JitPack](https://jitpack.io/).

Kotlin DSL

`settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

`build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.khetaghub:hikvision-isapi:<version>")
}
```

<details>
<summary>Groovy DSL</summary>

`settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

`build.gradle`:

```groovy
dependencies {
    implementation 'com.github.khetaghub:hikvision-isapi:<version>'
}
```

</details>

<details>
<summary>Maven</summary>

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.khetaghub</groupId>
        <artifactId>hikvision-isapi</artifactId>
        <version>&lt;version&gt;</version>
    </dependency>
</dependencies>
```

</details>

Вместо `<version>` можно указать нужный _tag_, _release_ или _commit hash_ из GitHub-репозитория.

## Возможности

### Создание клиента

```kotlin
import com.github.khetaghub.hikvision.isapi.HikvisionClient
import com.github.khetaghub.hikvision.isapi.HikvisionClientConfig

val client = HikvisionClient(
    HikvisionClientConfig(
        baseUrl = "http://192.168.1.64",
        username = "admin",
        password = "password",
    ),
)
```

<details>
<summary>Java</summary>

```java
import com.github.khetaghub.hikvision.isapi.HikvisionClient;
import com.github.khetaghub.hikvision.isapi.HikvisionClientConfig;

HikvisionClientConfig config = new HikvisionClientConfig(
    "http://192.168.1.64",
    "admin",
    "password",
    554,
    5_000,
    10_000
);

HikvisionClient client = new HikvisionClient(config);
```

</details>

`baseUrl` должен указывать на HTTP или HTTPS ISAPI endpoint устройства. HTTP-транспорт отправляет
первый запрос с Basic-аутентификацией. Если устройство отвечает Digest challenge, транспорт повторяет
тот же запрос с MD5 Digest.

### Каналы камеры

```kotlin
val channels = client.channels().list()

channels.forEach { channel ->
    println("${channel.id}: ${channel.name}, enabled=${channel.enabled}")
}
```

<details>
<summary>Java</summary>

```java
client.channels().list().forEach(channel -> {
    System.out.println(channel.getId() + ": " + channel.getName() + ", enabled=" + channel.getEnabled());
});
```

</details>

### RTSP-потоки

```kotlin
val streams = client.streams().rtsp(cameraId = "1")

streams.forEach { stream ->
    println("${stream.type}: ${stream.url}")
}
```

<details>
<summary>Java</summary>

```java
client.streams().rtsp("1").forEach(stream -> {
    System.out.println(stream.getType() + ": " + stream.getUrl());
});
```

</details>

Если устройство сообщает включенный RTSP-порт через admin-access API, ссылки используют этот порт.
Если порт получить не удалось, клиент использует `HikvisionClientConfig.rtspPort`; значение по
умолчанию — `554`.

## Поддерживаемые API

Главный фасад SDK — `HikvisionClient`. Он делит доступ к устройству на несколько специализированных
областей:

- `channels()` — видеовходы устройства;
- `streams()` — RTSP-потоки для видеовходов;
- `adminAccesses()` — сетевые протоколы доступа и порты.

### Channel API

`channels()` — фасад для чтения видеовходов регистратора или камеры.

| Метод | Что делает |
| --- | --- |
| `client.channels().list()` | Возвращает список видеоканалов (`List<VideoChannel>`) |

### Stream API

`streams()` — фасад для построения RTSP-ссылок на потоки камеры.

| Метод | Что делает |
| --- | --- |
| `client.streams().rtsp(cameraId)` | Возвращает RTSP-потоки для физического видеовхода (`List<RtspStream>`) |

### Admin Access API

`adminAccesses()` — фасад для чтения сетевых протоколов доступа устройства.

| Метод | Что делает |
| --- | --- |
| `client.adminAccesses().list()` | Возвращает список протоколов доступа (`List<AdminAccess>`) |
| `client.adminAccesses().rtspPort()` | Возвращает первый включенный RTSP-порт |
