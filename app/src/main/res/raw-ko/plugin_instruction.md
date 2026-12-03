R8 Compiler는 AutoJs6의 `runtime.loadJarWithR8()`를 위해 JAR를 컴파일합니다. 별도 프로세스에서 R8 8.13.17를 사용해 완전한 release 구성 (사용하지 않는 코드 제거, 최적화, 난독화) 으로 JAR를 DEX로 변환합니다. 화면이 없으며 이 메서드에만 쓰입니다. `runtime.loadJar()`는 이 플러그인을 거치지 않습니다.

### 시작하기

1. AutoJs6 플러그인 센터에서 이 플러그인이 활성화되어 있는지 확인합니다.
2. AutoJs6에서 "개발자 옵션"을 엽니다. 설정 화면의 "개발자" 분류에 있으며, "앱과 개발자에 대해" 화면의 앱 아이콘을 길게 눌러 열 수도 있습니다.
3. "명시적 full-release R8 provider"를 탭하고 이 플러그인의 항목 (`io.github.supermonster003.autojs6.plugin.r8compiler`로 시작) 을 선택한 뒤 확인합니다.
4. JAR와 keep 규칙 파일을 준비하고 스크립트에서 `runtime.loadJarWithR8()`를 호출합니다. 예시는 아래를 참고하세요.

### 주요 기능

- **완전한 release 컴파일**: 사용하지 않는 코드를 제거하고 바이트코드를 최적화하며 이름을 난독화하므로 결과물이 더 작고 역분석하기 어렵습니다.
- **조용한 대체 없음**: 컴파일에 실패하면 일반 D8 컴파일로 바꾸지 않고 오류를 알립니다. 불러오기에 성공했다면 결과물은 반드시 완전한 R8 처리를 거친 것입니다.
- **보고서 내보내기**: mapping, seeds, usage 등의 보고서를 디렉터리로 내보내 나중에 난독화된 스택 트레이스를 복원할 수 있습니다.
- **별도 프로세스**: 컴파일은 이 플러그인의 프로세스에서 실행되므로 오류가 나도 AutoJs6에 영향을 주지 않습니다.
- **결과 캐시**: 컴파일 결과는 AutoJs6의 검증을 거쳐 캐시되며, 같은 입력을 다시 불러올 때는 컴파일하지 않습니다.

### 스크립트에서 사용하기

keep 규칙은 필수이며 어떤 클래스와 멤버의 이름을 유지할지 R8에 알려 줍니다. 불러온 뒤에는 유지한 클래스를 원래 이름으로 가져올 수 있습니다:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

keep 규칙은 ProGuard 문법을 씁니다. 예를 들어 다음 규칙은 `example` 패키지의 모든 public 클래스와 public 멤버를 유지합니다:

```
-keep public class example.** {
    public *;
}
```

- 보고서를 내보내려면 마지막 인수에 아직 없는 디렉터리를 넘깁니다. 예를 들어 `runtime.loadJarWithR8(jar, rules, "./r8-report")`를 호출하면 완료 후 그 디렉터리에 `mapping.txt`, `seeds.txt`, `usage.txt`, `retrace-metadata.bin`이 생깁니다.
- JAR가 자신에게 없는 클래스 (예: 일부 API의 스텁) 를 참조하면 세 번째 인수로 컴파일 시 classpath 배열을 넘깁니다. 이 JAR들은 컴파일에만 쓰이고 불러오지 않습니다.
- 규칙 파일은 UTF-8 텍스트여야 합니다. `-include`, 파일 입출력, 출력 계열 옵션 (예: `-printmapping`) 이 들어간 규칙은 거부됩니다.
- 한 번에 하나의 컴파일만 실행되며, 한 번의 컴파일은 기본적으로 최대 120초입니다.

### 요구 사항

- Android 7.0 이상, AutoJs6 6.8.0 이상.
- AutoJs6와 이 플러그인은 같은 서명을 사용해야 합니다. 서명이 다르면 선택 목록에 이 플러그인이 나타나지 않습니다.
- 이 플러그인은 네트워크와 저장소 권한이 필요하지 않습니다.

### 자주 묻는 질문

**`runtime.loadJarWithR8()` 호출이 바로 실패하는 경우**

이 플러그인은 기본적으로 적용되지 않습니다. 먼저 개발자 옵션의 "명시적 full-release R8 provider"에서 이 플러그인을 선택하세요. 선택한 상태라면 예외 메시지에서 규칙, 컴파일, 검증 중 무엇이 문제인지 알 수 있습니다.

**불러온 뒤 클래스나 메서드를 찾을 수 없는 경우**

keep 규칙으로 유지하지 않은 클래스와 멤버는 제거되거나 이름이 바뀝니다. 스크립트에서 쓰는 클래스와 멤버를 규칙에서 유지한 뒤 다시 불러오세요.

**이 플러그인을 끄는 방법**

"명시적 full-release R8 provider"에서 "비활성화 (runtime.loadJarWithR8 는 안전하게 실패)"를 선택하고 확인합니다. 이후 `runtime.loadJarWithR8()`는 바로 실패하며 다른 스크립트에는 영향이 없습니다.

**컴파일에 실패했을 때 일반 컴파일로 바꾸기**

이 플러그인은 스스로 다른 컴파일로 바꾸지 않습니다. 필요하면 스크립트에서 예외를 잡은 뒤 `runtime.loadJar()`를 호출하세요.

모든 오버로드는 [AutoJs6 문서 > Runtime](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime)에서, 규칙 작성법은 [실용 keep 규칙 가이드](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md)에서, 그 밖의 정보는 [프로젝트 페이지](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler)에서 확인하세요.
