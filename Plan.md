# Typstry Mobile App Implementation Plan

## Overview

Build a Compose Multiplatform app for editing and rendering Typst documents with file exploration,
git workspace management, and search. Multi-screen navigation via Voyager with a floating bottom
navbar (using Haze/Cloudy). State via ViewModel + MutableState, persistence via DataStore + File
System, rendering via Typst WASM + WebView. Git deferred to Phase 3.

## Tech Stack Decisions

- **Navigation**: Voyager (KMP-native, bottom nav ready)
- **Floating Navbar**: Haze or Cloudy library (blur/glass effects)
- **State Management**: Androidx ViewModel (available, simple, proven)
- **Persistence**: DataStore + File System API (cross-platform compatible)
- **Typst Rendering**: WASM + WebView (toggle between source/preview)
- **File Operations**: Minimal (new file, navigate, view—no delete/rename for MVP)
- **Search**: File contents + file names
- **Project Structure**: Hierarchical (nested folders supported)
- **Workspaces**: Local-first (projects are git repos on device)

## Architecture Design

### State Management Layer

- **AppViewModel**: Manages global app state (current workspace, open file, editor text, navigation)
- **FileSystemViewModel**: File listing, new file creation
- **SearchViewModel**: Search queries and results
- **EditorViewModel**: Editor state (current file, source vs preview mode, scroll position)
- Local composable state for UI-only (expanded panels, text selection, etc.)

### Data Layer

- **WorkspaceManager**: Loads/persists workspace list via DataStore
- **FileSystemManager**: File I/O operations (expect/actual for platform differences)
- **EditorStateManager**: Persists editor session (open files, last position)
- Platform expect/actual for:
	- File access (Android Context-based, iOS file URLs)
	- Directory creation/navigation

### Navigation Structure

- **Root Navigation**: Tabs (TabNavigator with 5 tabs)
	- Tab 1: Editor (EditorScreen)
	- Tab 2: Files (FileExplorerScreen)
	- Tab 3: Git (GitSyncScreen - placeholder for Phase 3)
	- Tab 4: Settings (SettingsScreen with workspace switcher)
	- Tab 5: Search (SearchScreen)
- Each tab is a separate Voyager Screen
- Sub-navigation within File Explorer (folder drill-down via stack)

### UI Components

- **FloatingBottomNavBar**: Composable wrapping 5 nav buttons, styled with Haze/Cloudy blur
- **EditorScreen**: Text editor + preview toggle (top right button switches between source/WebView
	preview)
- **FileExplorerScreen**: Folder tree, file listing, "new file" button (top right)
- **SearchScreen**: Search input, results listing
- **SettingsScreen**: Workspace switcher, theme toggle, git config (placeholder)
- **GitSyncScreen**: Placeholder UI ("Coming soon" / "Git deferred")

### Persistence

- **DataStore**: Workspaces list, app theme preference, last active workspace
- **File System**: Project files (git repos cloned locally), editor session state
- No database initially (flat file model sufficient for MVP)

## Implementation Phases

### Phase 1: Foundation (Weeks 1-2)

1. **Add Dependencies**
	- Voyager navigation
	- Haze/Cloudy for floating navbar
	- WebView (Android: Android WebView; iOS: WKWebView via Compose interop)
	- DataStore (androidx datastore-preferences)
	- Logging (Napier for cross-platform logging)

2. **Project Structure Setup**
	- Create `org.logic.typstry.presentation` (composables/screens)
	- Create `org.logic.typstry.viewmodel` (ViewModels)
	- Create `org.logic.typstry.domain` (business logic, WorkspaceManager, FileSystemManager)
	- Create `org.logic.typstry.data` (DataStore, persistence)
	- Create `org.logic.typstry.ui` (reusable components, FloatingNavBar)
	- Platform-specific in `androidMain`, `iosMain`

3. **Navigation Infrastructure**
	- Set up Voyager TabNavigator at app root
	- Create 5 Screen implementations (empty/placeholder)
	- Implement floating bottom nav bar component (Haze-styled, non-interactive first)
	- Connect nav bar to Voyager tab switching

4. **State Management Setup**
	- Create AppViewModel (manages current workspace, active file)
	- Create EditorViewModel (editor text, source vs preview toggle)
	- Create FileSystemViewModel (file tree, new file creation)
	- Create SearchViewModel (query, results)
	- Bind ViewModels to screens via LocalComposition or dependency injection

5. **Persistence Initialization**
	- Set up DataStore for workspace list + app preferences
	- Create WorkspaceManager to load/save workspaces
	- Create FileSystemManager expect/actual for platform-specific file I/O
	- Initialize on app launch

### Phase 2: Core Features (Weeks 3-4)

1. **Editor Screen**
	- Text editor composable (TextField for source code)
	- Syntax highlighting (investigate Compose text styling options or library like syntax
		highlighter)
	- Toggle button (top right) to switch source/preview
	- Preview via WebView + Typst WASM bundle
	- Save on change (auto-save or explicit save button)

2. **File Explorer Screen**
	- Recursive folder tree rendering (collapsible/expandable)
	- File listing (click = open in editor)
	- "New File" button (top right) → create in current folder → open in editor
	- Current folder indicator (breadcrumb or path)
	- Navigate back to root workspace

3. **Search Screen**
	- Search input field
	- Search through file contents + file names
	- Results listing (click = open in editor)
	- Highlight matches in results

4. **Settings Screen**
	- Workspace switcher (list of workspaces, click to switch)
	- Theme toggle (light/dark)
	- Display git config placeholder
	- "About" or app info section

5. **Git Screen**
	- Placeholder UI ("Git sync coming in Phase 3")
	- Show current workspace git remote (read from .git config if available)

### Phase 3: Git Integration (Future)

1. Add git library (JGit or Shell/CLI approach per user decision at implementation time)
2. Implement Git operations: clone, pull, push, commit
3. Update Git Screen with actual controls

### Phase 4: Polish & Testing (Weeks 5-6)

1. Syntax highlighting refinement
2. Performance optimization (lazy loading large file trees, debounced search)
3. Cross-platform testing (Android + iOS)
4. Theme refinement + animations
5. Error handling + user feedback (toasts/snackbars)

## Critical Files to Create/Modify

### Shared (commonMain)

- `src/commonMain/kotlin/org/logic/typstry/presentation/screens/EditorScreen.kt` — Editor + preview
- `src/commonMain/kotlin/org/logic/typstry/presentation/screens/FileExplorerScreen.kt` — File tree
- `src/commonMain/kotlin/org/logic/typstry/presentation/screens/SearchScreen.kt` — Search UI
- `src/commonMain/kotlin/org/logic/typstry/presentation/screens/SettingsScreen.kt` — Workspace
	switcher
- `src/commonMain/kotlin/org/logic/typstry/presentation/screens/GitSyncScreen.kt` — Placeholder
- `src/commonMain/kotlin/org/logic/typstry/presentation/ui/FloatingNavBar.kt` — Floating nav with
	Haze
- `src/commonMain/kotlin/org/logic/typstry/viewmodel/AppViewModel.kt`
- `src/commonMain/kotlin/org/logic/typstry/viewmodel/EditorViewModel.kt`
- `src/commonMain/kotlin/org/logic/typstry/viewmodel/FileSystemViewModel.kt`
- `src/commonMain/kotlin/org/logic/typstry/viewmodel/SearchViewModel.kt`
- `src/commonMain/kotlin/org/logic/typstry/domain/WorkspaceManager.kt`
- `src/commonMain/kotlin/org/logic/typstry/domain/FileSystemManager.kt` (expect only)
- `src/commonMain/kotlin/org/logic/typstry/data/DataStoreManager.kt`
- `src/commonMain/kotlin/org/logic/typstry/App.kt` — Updated with Voyager TabNavigator +
	FloatingNavBar

### Android-specific (androidMain)

- `src/androidMain/kotlin/org/logic/typstry/domain/FileSystemManager.android.kt` — Context-based
	file I/O
- WebView integration setup (if needed beyond Compose default)

### iOS-specific (iosMain)

- `src/iosMain/kotlin/org/logic/typstry/domain/FileSystemManager.ios.kt` — NSFileManager file I/O
- WebView integration (WKWebView interop if needed)

### Dependencies to Add (gradle/libs.versions.toml)

```
voyager-navigator = "1.1.0" (or latest)
haze-library = "latest" OR cloudy = "latest"
androidx-datastore-preferences = "1.0.0"
napier-logging = "2.7.1"
```

Update `build.gradle.kts` files to include new dependencies.

## Key Implementation Details

### FloatingNavBar Component

- Uses Haze or Cloudy for blur effect background
- 5 IconButtons (editor, files, git, settings, search)
- Current tab highlighted (color change or icon variant)
- Positioned at bottom with padding
- Optional: Shadow/elevation for depth

### EditorViewModel Architecture

```
AppViewModel {
  currentWorkspace: Workspace
  currentFile: File?
  editorText: String
  isPreviewMode: Boolean
  openFiles: List<File>
}

EditorViewModel {
  sourceCode: String (mutable)
  previewMode: Boolean (mutable)
  autoSave: Boolean (triggers FileSystemManager.writeFile)
}
```

### Workspace Model

```
Workspace {
  id: String (UUID)
  name: String
  gitPath: String (local directory path)
  createdAt: Long
  lastOpenedAt: Long
}
```

### FileSystem Expect/Actual

```
expect suspend fun listFiles(path: String): List<FileMetadata>
expect suspend fun readFile(path: String): String
expect suspend fun writeFile(path: String, content: String)
expect suspend fun createFile(path: String, initialContent: String = "")
```

### Typst WASM + WebView

- Bundle Typst WASM files in `composeResources/`
- WebView loads HTML that references WASM + editor text via postMessage
- Preview re-renders on editor text change (debounced)
- Toggle button switches visibility of WebView or replaces TextField

## Verification Steps

1. **Navigation**
	- [ ] All 5 tabs accessible via bottom nav
	- [ ] Active tab highlighted
	- [ ] Tabs persist state when switching (not reset)
	- [ ] Both Android and iOS navigation works

2. **Editor Screen**
	- [ ] Text editor captures input
	- [ ] Toggle button switches source ↔ preview
	- [ ] File content loads correctly
	- [ ] Changes persist to disk
	- [ ] Syntax highlighting displays (if implemented)

3. **File Explorer**
	- [ ] Folders expand/collapse
	- [ ] Files listed correctly
	- [ ] Click file opens in editor
	- [ ] "New file" creates and opens new file
	- [ ] Breadcrumb/path shows current location

4. **Search**
	- [ ] Search input works
	- [ ] Results appear (file names + matches in content)
	- [ ] Click result opens in editor
	- [ ] Handles large result sets without lag

5. **Settings**
	- [ ] Workspace list displays
	- [ ] Clicking workspace switches (resets editor state to that workspace's last state)
	- [ ] Theme toggle works

6. **Persistence**
	- [ ] Workspace list survives app restart
	- [ ] Editor text persists
	- [ ] Last active workspace remembered
	- [ ] File tree state saved per workspace

7. **Cross-Platform**
	- [ ] Compiles for Android API 24+
	- [ ] Compiles for iOS (arm64 + simulator)
	- [ ] File I/O works on both platforms
	- [ ] UI responsive on different screen sizes

## Decisions & Scope Boundaries

**Included MVP:**

- Multi-workspace support (local projects)
- Editor with source/preview toggle
- File explorer with hierarchical navigation
- Search (file contents + names)
- Settings + workspace switcher
- Persistent state via DataStore + File System
- Floating bottom navigation bar

**Deferred to Phase 3:**

- Git operations (push/pull/clone/commit)
- Syntax highlighting (basic Compose text styling, enhanced later)

**Out of Scope (Future Enhancements):**

- Collaborative editing
- Cloud sync (workspaces are local-first)
- Rich text formatting beyond Typst
- Custom themes (MVP: light/dark toggle only)
- Plugin system

## Further Considerations

1. **Syntax Highlighting Library**: Investigate if Compose has built-in syntax highlighting or if a
	 library is needed. Fallback: plain text editor for MVP, add library later.
2. **Typst WASM Bundle Size**: WASM files can be large. Decide: Include in APK/IPA or lazy-download?
	 Recommendation: Include for offline support.
3. **File Access Permissions**: Android requires READ/WRITE_EXTERNAL_STORAGE permissions; iOS uses
	 Documents directory. Scope this in Phase 1 platform-specific setup.
4. **Error Handling Strategy**: Decide on error UI (toasts, dialogs, error screens) early to avoid
	 inconsistency.
5. **Testing**: Consider adding unit tests for ViewModels and FileSystemManager once structure is in
	 place.


https://apps.apple.com/us/app/typst-editor/id6760779674