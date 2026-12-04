# Android App 範本（免 Root・自動打包 APK）

> **還沒做過 App？先不用碰這裡。**
> 把 [START_PROMPT.md](START_PROMPT.md) 那段話貼給 Claude、說出你的點子，大部分點子一分鐘內就能玩到網頁版。
> 真的需要在背景執行、讀通知、自動點擊時，Claude 會帶你回來用這個範本。

不會寫程式也能做 Android App 的起點。這個範本已經幫你準備好最難的部分：

- ✅ 推上 GitHub 就**自動編出 APK**，放到 Releases
- ✅ **固定下載連結**，永遠是最新版
- ✅ 支援**正式簽章**，之後改版可以直接覆蓋安裝
- ✅ 回報問題／功能建議的表單
- ✅ `CLAUDE.md`：Claude 會自動照這份規則一步一步帶你

## 三步開始

1. **用這個範本開你的 repo**
   一鍵連結：[https://github.com/new?template_owner=steve19860004&template_name=android-app-template&visibility=public](https://github.com/new?template_owner=steve19860004&template_name=android-app-template&visibility=public)
   （或按右上角綠色的 **Use this template** → **Create a new repository**）取一個英文名字（例：`my-first-app`），選 Public，按建立。
   ⚠️ 手機上如果跳到 **GitHub App**，它不能用範本建 repo：回上一頁，長按連結選「在瀏覽器中開啟」。
2. **等它自動打包**
   到你新 repo 的 **Actions** 分頁，等綠色勾勾（約 3～5 分鐘）。
   如果 Actions 是空的、沒在跑：點左邊「打包 APK」→ 右邊 **Run workflow** → 再按一次 **Run workflow**。
3. **手機下載安裝**
   用手機打開：
   `https://github.com/<你的帳號>/<你的 repo>/releases/latest/download/app.apk`
   看到「成功了！」就代表整條路是通的。
4. **讓 Claude 接手**（需要 Claude 付費版）
   打開 [claude.ai/code](https://claude.ai/code)（或 Claude App 裡的 **Code** 分頁）→ 依提示連結 GitHub、安裝 Claude GitHub App。
   ⚠️ 如果安裝時選了「Only select repositories」，記得把這個新 repo 勾進去，不然 Claude 看不到它。
   選好你的 repo，把 [START_PROMPT.md](START_PROMPT.md) 的那段話貼進去，說出你的點子，它會一步一步帶你把這支 App 改成你要的功能。

## 設定簽章（強烈建議，做一次就好）

沒設的話 App 一樣能裝，但**下一版會裝不上去**，要先移除舊版、設定全部重填。

請 Claude 幫你產生簽章，然後到 repo 的 **Settings → Secrets and variables → Actions → New repository secret**，新增這四個：

| 名稱 | 內容 |
| --- | --- |
| `SIGNING_KEYSTORE_B64` | 簽章檔轉成的一長串文字 |
| `SIGNING_STORE_PASSWORD` | 簽章檔密碼 |
| `SIGNING_KEY_ALIAS` | 金鑰名稱 |
| `SIGNING_KEY_PASSWORD` | 金鑰密碼 |

簽章檔和密碼請自己保存好，**不要放進 repo**。所有 App 可以共用同一套。

## 常見問題

| 狀況 | 怎麼辦 |
| --- | --- |
| Actions 出現紅叉叉 | 點進去，把紅字錯誤整段複製貼給 Claude |
| APK 裝不上 | 手機要允許「安裝未知來源的應用程式」；簽章不同時先移除舊版 |
| 陸版小米用電腦裝失敗 | 沒插 SIM 卡開不了「USB 安裝」，改用手機直接下載 |
| 無障礙服務一直被關掉 | vivo／OPPO／小米的省電機制，請 Claude 加重新開啟引導 |

---

範本作者：[steve19860004](https://github.com/steve19860004)（冷氣師傅，用 Claude 做了十幾支免 Root App）。歡迎自由使用與修改。
