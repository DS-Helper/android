# STRUCTURE.md — android-mvi Project Structure Guide

Refer to this file only when:
- Scaffolding the project for the first time
- Adding or modifying the project layer structure
- Creating a new feature folder

---

## Project Layer Structure

```
app/src/main/java/com/us9988/mvi/
├── data/
│   ├── local/
│   ├── remote/
│   ├── model/
│   └── repository/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
└── presentation/
    ├── component/
    └── feature/
        └── {feature}/
            ├── {FEATURE}.md
            ├── {Feature}Contract.kt
            ├── {Feature}ViewModel.kt
            └── {Feature}Screen.kt
```

---

## Feature Convention

- **Contract** — always `interface`, contains `UiEvent`, `UiState`, `UiEffect`
- **ViewModel** — extends `MviViewModel<Event, State, Effect>`, use `setState {}` and `sendEffect()`
- **Screen** — collect `state` via `collectAsStateWithLifecycle()`, collect `effect` via `LaunchedEffect`

---

## Base Classes

Located at: `presentation/base/`

- `MviEvent` — marker interface for UiEvent
- `MviState` — marker interface for UiState
- `MviEffect` — marker interface for UiEffect
- `MviViewModel<Event, State, Effect>` — base ViewModel
  - `state: StateFlow<State>` — via `MutableStateFlow`
  - `effect: Flow<Effect>` — via `Channel(Channel.BUFFERED)`
  - `setState {}` — update state immutably
  - `sendEffect()` — emit one-time effect
  - `onEvent()` — abstract, handle UiEvent

---
