# virtual-thread-experiment

Spring Boot(Java 21) 기반으로 **플랫폼 스레드(기존 스레드)** 와 **가상 스레드(Virtual Thread)** 를 비교 실험하기 위한 기본 프로젝트입니다.

## 실행

```bash
gradle bootRun
```

프로필로 요청 처리 스레드 모델을 바꿔 실행할 수 있습니다.

```bash
gradle bootRun --args='--spring.profiles.active=platform'
gradle bootRun --args='--spring.profiles.active=virtual'
```

## Pinning 모의 실험 API

- `GET /api/experiments/pinning/synchronized?mode=VIRTUAL&tasks=1000&ioBlockMillis=100`
- `GET /api/experiments/pinning/reentrant-lock?mode=VIRTUAL&tasks=1000&ioBlockMillis=100`

### Pinning 확인 방법

`synchronized + blocking` 구간에서 virtual thread pinning 후보를 만들고,
JVM trace 로그(`jdk.tracePinnedThreads`)로 확인합니다.

```bash
JAVA_TOOL_OPTIONS="-Djdk.tracePinnedThreads=full" \
gradle bootRun --args='--spring.profiles.active=virtual --logging.level.dev.changha.virtualthreadexperiment.service.PinningExperimentService=DEBUG'
```

다른 터미널에서 호출:

```bash
curl "http://localhost:8080/api/experiments/pinning/synchronized?mode=VIRTUAL&tasks=2000&ioBlockMillis=100"
curl "http://localhost:8080/api/experiments/pinning/reentrant-lock?mode=VIRTUAL&tasks=2000&ioBlockMillis=100"
```
