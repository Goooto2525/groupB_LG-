# 機能拡張実装計画（集中タイマー・ToDo追加・設定保存・統計・通知）

本計画では、アプリの価値を高める以下の5つの主要機能を追加します。

## ユーザーレビュー Required
> [!IMPORTANT]
> 各新機能を追加するにあたり、既存の UI/UX デザイン（Material3 / カードデザイン / パープル基調）を継承します。

## 提案する変更 (Proposed Changes)

### 1. 集中タイマー機能 (Focus Timer)
- **[NEW] [TimerActivity.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/TimerActivity.java)**
- **[NEW] [activity_timer.xml](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/res/layout/activity_timer.xml)**
- **[MODIFY] [HomeActivity.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/HomeActivity.java)**: タイマーボタンから `TimerActivity` へ遷移。

### 2. ToDoタスクの追加機能 (Task Creation)
- **[MODIFY] [Date.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/Date.java)**: ダイアログまたは入力フォームを通じて新しいルーティンタスクをリストに追加できる機能。
- **[NEW] [dialog_add_task.xml](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/res/layout/dialog_add_task.xml)**

### 3. アプリ制限設定の保存 (App Lock Persistence)
- **[MODIFY] [MainActivity.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/MainActivity.java)**: `SharedPreferences` を用いてスイッチの状態（ON/OFF）を保持。

### 4. 統計・振り返り画面 (Analytics)
- **[NEW] [StatsActivity.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/StatsActivity.java)**
- **[NEW] [activity_stats.xml](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/res/layout/activity_stats.xml)**

### 5. リマインダー・通知機能 (Notifications)
- **[MODIFY] [HomeActivity.java](file:///C:/Users/spica/AndroidStudioProjects/groupB_LG/app/src/main/java/jp/ac/meijou/android/groupb_lg_/HomeActivity.java)**: 簡単なアラーム通知またはトーストによる朝の励まし通知。

## 検証計画 (Verification Plan)
- 各新機能のビルド・コンパイル確認 (`:app:assembleDebug`)
- エミュレータ上での動作確認 (UIテスト・遷移テスト)
