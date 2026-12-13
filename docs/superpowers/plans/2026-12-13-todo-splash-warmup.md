# Todo splash + async engine warm-up (stage 0) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Opening Todo navigates instantly to a splash (icon + progress) that stays until Flutter's first frame, while the Flutter engine starts without blocking the UI thread; startup timings are logged.

**Architecture:** `TodoViewModel` (Hilt) drives a `TodoUiState` (`Starting` → `Running(flutterUiDisplayed)` / `Failed`) from a `TodoEngine` interface. The real `TodoEngine` moves Flutter's loader work to a background thread (`FlutterLoader.ensureInitializationCompleteAsync`), then creates the engine on main and exposes "Flutter UI displayed" from `FlutterRenderer`. `TodoScreen` stacks the `AndroidFragment` under a `TodoSplash` overlay. A `TodoFlutterFragment` subclass guarantees the cached engine exists when the FragmentManager restores the fragment after process death.

**Tech Stack:** Kotlin, Compose (Material 3), Hilt, fragment-compose 1.9.1 `AndroidFragment`, Flutter embedding (FlutterLoader, FlutterEngineCache, FlutterRenderer), JUnit4 + coroutines-test + Turbine; Dart (flutter_todo).

**Spec:** docs/superpowers/specs/2026-12-13-flutter-todo-navigation-and-host-bridge-design.md (section «Сплеш і прогрів (етап 0)»)

## Global Constraints

- Stable AndroidX APIs only; no business logic in composables (CLAUDE.md).
- Every ViewModel gets unit tests with Turbine, kotlinx-coroutines-test, fakes over mocks.
- Splash is an overlay inside `TodoRoute`, not a separate navigation destination.
- Splash content: `KursIcons.Checklist` + `CircularProgressIndicator` + text «Завантажуємо список справ…» (en: "Loading todo list…"), on the Kurs theme background; disappears with a fade-out.
- Splash also shows (briefly) when the engine is already warm, until the first Flutter frame.
- Log tag for timings: `KursTodoStartup` (Kotlin `Log.i`, Dart `debugPrint` lines prefixed `KursTodoStartup`).
- Engine ID stays `"kurs_todo"`, Dart entry point stays `embeddedMain`.
- After each task: `./gradlew build test`; after Dart changes also `flutter analyze`, `flutter test`, `flutter build aar --no-profile` (in `flutter_todo/`).
- Small commits, one per task, and a short explanation to the user after each task.

## Review Focus

1. **Process death while on Todo** (app backgrounded on Todo, process killed, reopened from Recents): FragmentManager restores the FlutterFragment in `Activity.onCreate` before any warm-up ran — must not crash with "cached FlutterEngine did not exist". → Task 3 (`TodoFlutterFragment`), verified in Task 4 step 3.
2. **Back during the splash** (user leaves while the loader is still initializing): returns to rates, no crash when the loader callback fires after the ViewModel is cleared; next visit still works. → Task 2 (`isActive` check) + Task 4 step 2.
3. **Warm-up throws** (loader/engine creation fails): user sees an error text instead of an endless spinner. → Task 2 test `warmUpFailure_isFailed`.
4. **Rotation on Todo** (during splash and after): no crash, no second engine, Flutter state kept. → Task 2 re-check of the cache after suspension + Task 4 step 2.
5. **Warm re-entry** (open Todo, back, open again): splash only until first frame (short), Flutter UI state preserved. → Task 2 test `firstFrame_hidesSplash` + Task 4 step 2.

---

### Task 1: Dart startup marks

**Files:**
- Create: `flutter_todo/lib/core/startup_trace.dart`
- Modify: `flutter_todo/lib/main.dart` (`_run`)

**Interfaces:**
- Produces: `void startupMark(String event)` — prints `KursTodoStartup dart:<event> epoch=<DateTime.now().millisecondsSinceEpoch>` via `debugPrint`.

- [ ] **Step 1:** Implement `startupMark` in `startup_trace.dart` (one function, doc comment explaining the epoch is for correlating with Kotlin's `epoch=` in logcat).
- [ ] **Step 2:** In `_run` call `startupMark` with events `main-start` (first line), `prefs-ready` (after `SharedPreferences.getInstance()`), `db-ready` (after `legacyImportProvider.future`), `run-app` (right before `runApp`).
- [ ] **Step 3:** Run in `flutter_todo/`: `flutter analyze` → "No issues found!"; `flutter test` → all tests pass (20).
- [ ] **Step 4:** `flutter build aar --no-profile` → "Consuming the Module" instructions printed, exit 0.
- [ ] **Step 5:** Commit: `git add flutter_todo/lib && git commit -m "flutter_todo: log startup marks (KursTodoStartup) for timing the embedded launch"`

---

### Task 2: TodoEngine with async warm-up + TodoViewModel

**Files:**
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/engine/TodoEngine.kt`
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/engine/StartupTrace.kt`
- Modify (move + extend): `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/TodoFlutterEngine.kt` → `.../todo/engine/TodoFlutterEngine.kt`
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/engine/di/TodoEngineModule.kt`
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/TodoViewModel.kt`
- Test: `feature/todo/src/test/kotlin/ua/bodikquri/kurs/feature/todo/TodoViewModelTest.kt`
- Test: `feature/todo/src/test/kotlin/ua/bodikquri/kurs/feature/todo/testdoubles/FakeTodoEngine.kt`
- Test: `feature/todo/src/test/kotlin/ua/bodikquri/kurs/feature/todo/testdoubles/MainDispatcherRule.kt` (copy of `feature/settings/.../testdoubles/MainDispatcherRule.kt`, package changed)

**Interfaces:**
- Produces:
  ```kotlin
  interface TodoEngine {
      /** Idempotent; suspends until the engine is in FlutterEngineCache. Call on main. */
      suspend fun warmUp()
      /** Whether Flutter currently shows a frame. Collect only after warmUp(). */
      fun flutterUiDisplayed(): Flow<Boolean>
  }

  internal object TodoFlutterEngine {
      const val ID = "kurs_todo"
      @MainThread fun ensureStarted(context: Context)          // existing, synchronous
      @MainThread suspend fun warmUp(context: Context)         // async loader, then ensureStarted
      fun flutterUiDisplayed(): Flow<Boolean>                  // from engine.renderer
  }

  internal object StartupTrace { fun mark(event: String) }    // Log.i("KursTodoStartup", "$event +<ms since first mark>ms epoch=<System.currentTimeMillis()>")

  sealed interface TodoUiState {
      data object Starting : TodoUiState
      data class Running(val flutterUiDisplayed: Boolean) : TodoUiState
      data object Failed : TodoUiState
  }

  @HiltViewModel
  class TodoViewModel @Inject constructor(engine: TodoEngine) : ViewModel() {
      val uiState: StateFlow<TodoUiState>
  }
  ```

- [ ] **Step 1: Write FakeTodoEngine and the failing tests**

`FakeTodoEngine`: `val warmUpGate = CompletableDeferred<Unit>()` awaited in `warmUp()` (tests complete it), `var failure: Throwable? = null` thrown from `warmUp()` after the gate, `val displayed = MutableStateFlow(false)` returned by `flutterUiDisplayed()`.

`TodoViewModelTest` (Turbine on `viewModel.uiState`, `MainDispatcherRule`, ViewModel created in `@Before` like `SettingsViewModelTest`):
```kotlin
@Test fun startsInStartingState()        // awaitItem() == TodoUiState.Starting, gate not completed
@Test fun warmUpDone_isRunningWithSplash() // complete gate → TodoUiState.Running(flutterUiDisplayed = false)
@Test fun firstFrame_hidesSplash()       // complete gate, displayed.value = true → Running(true)
@Test fun warmUpFailure_isFailed()       // failure = IllegalStateException(), complete gate → TodoUiState.Failed
```

- [ ] **Step 2:** Run `./gradlew :feature:todo:testDebugUnitTest` → FAIL (unresolved `TodoViewModel`/`TodoEngine`).

- [ ] **Step 3: Implement `TodoEngine`, `StartupTrace`, `TodoFlutterEngine` additions, Hilt binding, `TodoViewModel`**

- `TodoFlutterEngine.warmUp(context)`: return if cache contains `ID`; `StartupTrace.mark("warmup-start")`; `flutterLoader().startInitialization(appContext)`; await `ensureInitializationCompleteAsync(appContext, null, Handler(Looper.getMainLooper())) { … }` via `suspendCancellableCoroutine` — resume only `if (cont.isActive)`; `mark("loader-ready")`; then `ensureStarted(context)` (it re-checks the cache, so a concurrent/sync start in between is fine — everything runs on main, no Mutex). `ensureStarted` marks `engine-created` and `dart-entrypoint-started`.
- `flutterUiDisplayed()`: `callbackFlow` on `FlutterEngineCache.getInstance().get(ID)!!.renderer` — send `renderer.isDisplayingFlutterUi` first, add a `FlutterUiDisplayListener` (`onFlutterUiDisplayed` → `true` + `StartupTrace.mark("first-frame")`, `onFlutterUiNoLongerDisplayed` → `false`), remove it in `awaitClose`; `.distinctUntilChanged()`.
- `TodoEngineModule` (`@InstallIn(SingletonComponent::class)`): `@Provides fun provideTodoEngine(@ApplicationContext context: Context): TodoEngine` returning an adapter that delegates to `TodoFlutterEngine` with that context.
- `TodoViewModel.uiState`: `flow { emit(Starting); warmUp() — on Exception (rethrow CancellationException) emit(Failed) and return; emitAll(engine.flutterUiDisplayed().map(::Running)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Starting)`.
- Update KDoc on `TodoFlutterEngine` (lazy start → async warm-up driven by the ViewModel; sync path kept for fragment restore).

- [ ] **Step 4:** Run `./gradlew :feature:todo:testDebugUnitTest` → 4 tests PASS.
- [ ] **Step 5:** Run `./gradlew build test` → BUILD SUCCESSFUL (TodoScreen still compiles with `TodoFlutterEngine.ensureStarted`; fix the import after the move).
- [ ] **Step 6:** Commit: `git add feature/todo && git commit -m ":feature:todo: TodoEngine with off-main-thread warm-up, TodoViewModel (splash state) + tests"`

---

### Task 3: Splash overlay, fragment subclass, wiring

**Files:**
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/TodoFlutterFragment.kt`
- Create: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/TodoSplash.kt`
- Modify: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/TodoScreen.kt`
- Create: `feature/todo/src/main/res/values/strings.xml`, `feature/todo/src/main/res/values-uk/strings.xml`

**Interfaces:**
- Consumes: `TodoViewModel.uiState`, `TodoUiState`, `TodoFlutterEngine.ID`, `TodoFlutterEngine.ensureStarted`.
- Produces: `internal class TodoFlutterFragment : FlutterFragment()`; `@Composable internal fun TodoSplash(failed: Boolean, modifier: Modifier = Modifier)`; `TodoScreen(modifier, viewModel: TodoViewModel = hiltViewModel())` split into a stateless `TodoScreen(uiState: TodoUiState, modifier)` like other features.

- [ ] **Step 1:** Strings: `feature_todo_loading` = "Loading todo list…" / «Завантажуємо список справ…»; `feature_todo_failed` = "Couldn't start the todo list" / «Не вдалося запустити список справ».
- [ ] **Step 2:** `TodoFlutterFragment.onAttach(context)`: call `TodoFlutterEngine.ensureStarted(context)` **before** `super.onAttach(context)`. KDoc: after process death the FragmentManager restores this fragment in `Activity.onCreate`, before any ViewModel ran; FlutterFragment would throw for a missing cached engine. In the normal path the engine is already warm, so this is a no-op.
- [ ] **Step 3:** `TodoSplash`: full-size `Surface`/`Box` with `MaterialTheme.colorScheme.background`, centered column: `Icon(KursIcons.Checklist, size 64.dp, tint primary)`, 24.dp gap, then `CircularProgressIndicator()` + `feature_todo_loading` text, or only `feature_todo_failed` text when `failed`. Two `@Preview`s (loading, failed) in `KursTheme`.
- [ ] **Step 4:** `TodoScreen` (stateless): `Box(fillMaxSize)` —
  - `Running` → `AndroidFragment<TodoFlutterFragment>(arguments = remember { FlutterFragment.withCachedEngine(ID).shouldAutomaticallyHandleOnBackPressed(true).build<FlutterFragment>().requireArguments() })`;
  - overlay `AnimatedVisibility(visible = uiState !is Running || !uiState.flutterUiDisplayed, enter = EnterTransition.None, exit = fadeOut())` with `TodoSplash(failed = uiState is Failed)`.
  Keep the existing KDoc about back handling; add a line about the splash. Stateful overload collects with `collectAsStateWithLifecycle()`.
- [ ] **Step 5:** `./gradlew build test` → BUILD SUCCESSFUL (includes lint).
- [ ] **Step 6:** Commit: `git add feature/todo && git commit -m ":feature:todo: splash overlay until Flutter's first frame; restore-safe TodoFlutterFragment"`

---

### Task 4: Verify on the emulator, measure, document

**Files:**
- Modify: `CLAUDE.md` («Flutter module» section), `README.md` (Flutter add-to-app section)

- [ ] **Step 1: Cold first open.** `./gradlew :app:installDebug`, launch, tap the checklist icon. Expected: Todo opens immediately with the splash (spinner animates — not frozen), then fades into the Flutter list. Collect `adb logcat -d -s KursTodoStartup flutter | grep KursTodoStartup`; expect marks `warmup-start`, `loader-ready`, `engine-created`, `dart-entrypoint-started`, `dart:main-start`, `dart:prefs-ready`, `dart:db-ready`, `dart:run-app`, `first-frame`.
- [ ] **Step 2: Edge cases.** (a) Back during the splash on a fresh process (force-stop, reopen, tap Todo, press back immediately) → back on rates, no crash; open Todo again → works. (b) Rotate during and after the splash → no crash, Flutter state kept. (c) Warm re-entry → splash brief, state kept (e.g. an active filter stays).
- [ ] **Step 3: Process death.** Open Todo, press Home, `adb shell am kill ua.bodikquri.kurs`, reopen from Recents → Todo restored without crash (Flutter stack resets to the list; todos are in Drift).
- [ ] **Step 4:** Docs: CLAUDE.md — engine is warmed asynchronously by `TodoViewModel` behind a splash; `TodoFlutterFragment` keeps restore after process death safe; timing tag `KursTodoStartup`. README — one bullet on the splash and how to read the timings.
- [ ] **Step 5:** `./gradlew build test` → BUILD SUCCESSFUL.
- [ ] **Step 6:** Commit: `git add CLAUDE.md README.md && git commit -m "Docs: Todo splash, async engine warm-up and startup timing logs"`
- [ ] **Step 7:** Report the measured debug timings to the user (table: step → ms since `warmup-start`), what dominates, and whether Drift is significant. Release timings: read the same tag from the next App Distribution build.
