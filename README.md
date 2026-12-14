# Rail Journey－高鐵旅程票價查詢

使用 JavaFX 開發的高鐵票價查詢工具，透過起訖站、購票張數及票種選擇，計算單張票價與總金額。介面採用暖米白與莫蘭迪陶橘色系，搭配動態鐵路路線圖及電子車票式查詢結果。

> 本專案依課堂指定票價資料計算，非高鐵即時票價或訂票服務。

## 執行畫面

| 全票查詢（NT$ 700） | 孩童票查詢（NT$ 350） |
| :---: | :---: |
| <img src="docs/screenshots/fare.png" alt="台北到台中全票一張" width="320"> | <img src="docs/screenshots/child.png" alt="台北到台中孩童票一張" width="320"> |

| 多張票查詢（NT$ 1,400） | 相同站點錯誤處理 |
| :---: | :---: |
| <img src="docs/screenshots/multiple.png" alt="台北到台中全票兩張" width="320"> | <img src="docs/screenshots/error.png" alt="起點和終點不能相同" width="320"> |


## 系統功能

- 提供台北、台中、嘉義、左營四個車站的起訖站選擇。
- 支援全票與孩童半價票，計算單張票價及總金額。
- 一鍵交換起訖站，並自動判斷北上或南下。
- 根據選擇的車站動態標示行駛區間。
- 處理相同起訖站、非整數、空白及非正數張數等輸入錯誤。
- 支援 Enter 鍵快速查詢。

## 程式架構

| 檔案 | 說明 |
| --- | --- |
| `AppHsrFare.java` | JavaFX 畫面設計、GridPane 排版及事件處理。 |
| `HsrFare.java` | 使用一維陣列保存車站、二維陣列保存票價，負責票價與總金額計算。 |
| `style.css` | 介面配色、路線圖及電子車票樣式。 |
| `pom.xml` | Maven 專案與 JavaFX 套件設定。 |
| `nbactions.xml` | NetBeans 專案執行設定。 |

## 開發環境

- JDK 17 或以上
- JavaFX 17
- Apache NetBeans
- Maven
- CSS

## 執行方式

### 使用 NetBeans

1. 下載或 Clone 本專案。
2. 開啟 NetBeans，選擇 File → Open Project。
3. 選擇包含 `pom.xml` 的專案資料夾。
4. 等待 Maven 下載所需套件。
5. 按 F6 執行專案。

### 使用 Maven

在專案根目錄執行：

```bash
mvn clean javafx:run
```

## 作者

- 系級：資管一乙
- 姓名：徐品潔
