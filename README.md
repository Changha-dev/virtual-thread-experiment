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