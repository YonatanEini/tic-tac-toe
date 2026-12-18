# הסבר מלא לאפליקציית Tic Tac Toe

מדריך הכנה להגנה בעל פה. כל קטע קוד מצוטט כמו שהוא בקבצים, ואחריו הסבר: מה השורה עושה ולמה היא כתובה ככה.

---

## 1. איך האפליקציה עובדת

כשפותחים את האפליקציה, Android מחפש ב-`AndroidManifest.xml` את ה-Activity שמסומנת כ-`LAUNCHER` ומפעיל את `MainActivity`. ב-`onCreate` היא קוראת ל-`setContent`, ושם מוגדר כל ה-UI ב-Compose: `MaterialTheme`, בתוכו `Surface`, ובתוכו `GameScreen()`. `GameScreen` מקבלת `GameViewModel` דרך `viewModel()`, קוראת ממנו את המצב (`board`, `currentPlayer`, `winner`) ומעבירה אותו למטה ל-`GameContent` ול-`Board`, שרק מציגים אותו.

כשלוחצים על משבצת, ה-`Surface` של המשבצת קורא ל-`onCellClick(index)`. ה-lambda הזה מגיע בסוף ל-`viewModel.onCellClick`. הפונקציה בודקת שהמהלך חוקי, שמה רשימה חדשה ב-`board`, בודקת מנצח ומחליפה תור. מכיוון ש-`board`, `currentPlayer` ו-`winner` הם Compose state (`mutableStateOf`), Compose מזהה שהם השתנו ומריצה מחדש (recomposition) את ה-composables שקוראים אותם, והמסך מתעדכן.

למה סיבוב המסך לא מאפס את המשחק: בסיבוב Android הורס את ה-Activity ויוצר אותה מחדש (configuration change), ולכן `onCreate` ו-`setContent` רצים שוב. ה-`ViewModel` שורד שינויי configuration, ו-`viewModel()` מחזירה אחרי הסיבוב את אותו אובייקט בדיוק, עם אותו לוח. אם המצב היה נשמר ב-`remember` רגיל, הוא היה נעלם יחד עם ה-Activity והמשחק היה מתאפס. אפשרות אחרת הייתה `rememberSaveable`, שנשמר ב-Bundle, אבל בחרנו ב-ViewModel.

---

## 2. קובץ אחרי קובץ

### 2.1 `MainActivity.kt`

```kotlin
package com.example.tictactoe
```
החבילה (package) שהקובץ שייך אליה. כל קבצי הקוד באותה חבילה, ולכן הם רואים אחד את השני בלי `import`. למשל `MainActivity` קוראת ל-`GameScreen` בלי לייבא אותה.

```kotlin
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
```
ה-imports של המחלקות והפונקציות שמשמשות בקובץ: `Bundle` (הפרמטר של `onCreate`), `ComponentActivity` (מחלקת הבסיס), `setContent` (חיבור Compose ל-Activity), ו-`fillMaxSize`, `MaterialTheme`, `Surface`, `Modifier` מ-Compose.

```kotlin
class MainActivity : ComponentActivity() {
```
`MainActivity` יורשת מ-`ComponentActivity`. זו ה-Activity הבסיסית של AndroidX שתומכת ב-Compose (דרך `setContent`) ובמחזור חיים ו-ViewModel. אין צורך ב-`AppCompatActivity` כי אין לנו Views או XML themes של AppCompat.

```kotlin
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
```
`onCreate` נקראת כשה-Activity נוצרת: בפתיחה, וגם אחרי כל סיבוב מסך. חובה לקרוא ל-`super.onCreate`, כי שם ה-Activity מבצעת את האתחול שלה. `savedInstanceState` הוא `Bundle?` (יכול להיות `null`). אנחנו לא משתמשים בו, כי המצב נמצא ב-ViewModel.

```kotlin
        setContent {
```
`setContent` קובעת שתוכן המסך הוא Compose ולא קובץ layout ב-XML. כל מה שבתוך הסוגריים הוא composable.

```kotlin
            MaterialTheme {
```
עוטף את כל ה-UI בערכת העיצוב של Material 3: צבעים (`colorScheme`), טיפוגרפיה (`typography`) וצורות (`shapes`). ב-`GameScreen.kt` אנחנו קוראים מכאן `MaterialTheme.typography.headlineMedium`, `MaterialTheme.shapes.medium` ועוד.

```kotlin
                // Surface gives the theme's background and text colors.
                Surface(Modifier.fillMaxSize()) {
                    GameScreen()
                }
```
`Surface` שממלא את כל המסך (`fillMaxSize`) צובע את הרקע בצבע הרקע של ה-theme, וקובע את צבע הטקסט ברירת המחדל שמתאים לרקע (content color). בלי זה הרקע היה בא מה-theme של החלון וצבע הטקסט לא היה מתואם ל-Material 3. בתוכו קוראים ל-`GameScreen()` בלי פרמטרים, ולכן ה-ViewModel מגיע מערך ברירת המחדל `viewModel()`.

---

### 2.2 `GameViewModel.kt`

```kotlin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
```
`getValue` ו-`setValue` דרושים כדי שהמילה `by` (property delegate) תעבוד עם `mutableStateOf`: הם מה שמאפשר לכתוב `board` במקום `board.value`. `ViewModel` היא מחלקת הבסיס מ-AndroidX Lifecycle.

```kotlin
// The ViewModel survives screen rotation, so the board is not reset.
class GameViewModel : ViewModel() {
```
ירושה מ-`ViewModel` היא מה שגורם לאובייקט לשרוד סיבוב מסך. ה-Activity שומרת אותו ב-`ViewModelStore` שלא נמחק ב-configuration change. הוא נמחק רק כשהמשתמש באמת סוגר את ה-Activity.

```kotlin
    // 9 cells, index = row * 3 + column. "" = empty, otherwise "X" or "O".
    var board by mutableStateOf(List(9) { "" })
        private set
```
- `List(9) { "" }` יוצרת רשימה של 9 איברים. ה-lambda מחשבת ערך לכל אינדקס, וכאן הערך הוא תמיד מחרוזת ריקה. כלומר לוח ריק.
- הלוח הוא רשימה שטוחה של 9 תאים ולא מערך דו-ממדי. תא בשורה `row` ובעמודה `col` נמצא באינדקס `row * 3 + col`. למשל שורה 1, עמודה 2 נותנת `1*3+2 = 5`.
- `mutableStateOf(...)` יוצר Compose state: ערך ש-Compose עוקב אחריו. כל composable שקורא את `board` יעבור recomposition כשהערך יוחלף.
- `by` הוא property delegation. קריאה וכתיבה של `board` עוברות דרך ה-state בלי לכתוב `.value`.
- `private set`: את ה-getter כולם יכולים לקרוא (המסך קורא `viewModel.board`), אבל רק קוד בתוך `GameViewModel` יכול לשנות. כך המסך לא יכול לשנות את הלוח ישירות, והוא חייב לעבור דרך `onCellClick`. כל הלוגיקה נשארת במקום אחד.
- הסוג של `board` הוא `List<String>`, רשימה לקריאה בלבד. אי אפשר לשנות איבר בתוכה, רק להחליף את כל הרשימה (הסבר בהמשך).

```kotlin
    var currentPlayer by mutableStateOf("X")
        private set
```
השחקן שתורו עכשיו. X מתחיל. אותו דפוס: state ש-Compose רואה, ונכתב רק מתוך ה-ViewModel.

```kotlin
    // null while playing, then "X", "O" or "Draw".
    var winner by mutableStateOf<String?>(null)
        private set
```
`null` אומר שהמשחק עדיין רץ. `"X"` או `"O"` אומר שיש מנצח, ו-`"Draw"` אומר תיקו. צריך לכתוב את הסוג `<String?>` במפורש, כי מ-`null` לבד Kotlin לא יכולה לנחש שזה אמור להיות מחרוזת.

#### `onCellClick`

```kotlin
    fun onCellClick(index: Int) {
        if (board[index] != "" || winner != null) return
```
שמירה (guard) עם `return` מוקדם: אם המשבצת תפוסה, או שהמשחק כבר נגמר (`winner` לא `null`), הפונקציה יוצאת ולא עושה כלום. זו הדרישה "לחיצה על משבצת תפוסה או אחרי סוף המשחק לא עושה כלום". ה-`return` המוקדם חוסך עוד רמת קינון של `if`.

```kotlin
        board = board.toMutableList().apply { set(index, currentPlayer) }
```
- `toMutableList()` יוצרת עותק חדש של הרשימה שאפשר לשנות.
- `apply { set(index, currentPlayer) }` שמה `"X"` או `"O"` במקום `index` בעותק. `apply` מחזירה את האובייקט עצמו, כלומר את הרשימה החדשה.
- התוצאה נכתבת ל-`board`. זו השמה של רשימה חדשה ל-state.

למה לא לשנות את הרשימה הקיימת במקום? Compose מזהה שינוי רק כשמבצעים השמה של ערך חדש ל-state. אם משנים איבר בתוך אותו אובייקט רשימה, ה-state עדיין מחזיק את אותו אובייקט, Compose לא מקבל הודעה, והמסך לא מתעדכן. לכן יוצרים רשימה חדשה ומשימים אותה, ו-Compose רואה ערך חדש ומבצע recomposition. (בנוסף, `board` הוא `List` לקריאה בלבד, אז שינוי במקום ממילא לא היה מתקמפל.)

```kotlin
        winner = findWinner(board)
```
בודקים את הלוח החדש: מחזיר `"X"`/`"O"` אם יש שורה מלאה, `"Draw"` אם הלוח מלא בלי מנצח, ו-`null` אם המשחק ממשיך.

```kotlin
        if (winner == null) currentPlayer = if (currentPlayer == "X") "O" else "X"
    }
```
מחליפים תור רק אם המשחק לא נגמר. אחרי ניצחון אין תור הבא, ולכן `currentPlayer` נשאר כמו שהוא. ה-`if ... else` הפנימי הוא ביטוי (expression) ב-Kotlin שמחזיר ערך, בדומה לאופרטור טרנרי בשפות אחרות.

#### `playAgain`

```kotlin
    fun playAgain() {
        board = List(9) { "" }
        currentPlayer = "X"
        winner = null
    }
```
מחזירה את שלושת ערכי ה-state להתחלה: לוח ריק, X מתחיל, אין מנצח. כל השמה היא שינוי state, ולכן המסך מתעדכן מיד.

#### `lines` ו-`findWinner`

```kotlin
private val lines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
    listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
)
```
כל 8 הקווים המנצחים, כשלושה אינדקסים בלוח: 3 שורות, 3 עמודות, 2 אלכסונים. זה משתנה ברמת הקובץ (top-level), מחוץ למחלקה, כי הוא קבוע ולא תלוי במצב של משחק. `private` אומר שהוא נראה רק בתוך הקובץ הזה. הפסיק אחרי האיבר האחרון (trailing comma) מותר ב-Kotlin.

```kotlin
fun findWinner(board: List<String>): String? {
```
פונקציה top-level "טהורה": מקבלת לוח ומחזירה תוצאה, בלי לשנות שום דבר. היא לא `private` ולא בתוך ה-ViewModel, ולכן הבדיקות ב-`GameTest` יכולות לקרוא לה ישירות עם כל לוח שרוצים.

```kotlin
    for ((a, b, c) in lines) {
```
destructuring: כל איבר ב-`lines` הוא רשימה של 3 מספרים, וה-`(a, b, c)` מפרק אותה לשלושה משתנים. זה עובד כי ל-`List` ב-Kotlin יש פונקציות `component1()`, `component2()`, `component3()`.

```kotlin
        if (board[a] != "" && board[a] == board[b] && board[a] == board[c]) return board[a]
    }
```
קו מנצח הוא קו שבו התא הראשון לא ריק, ושלושת התאים שווים. אם מצאנו כזה, מחזירים את הסימן שבו (`"X"` או `"O"`). הבדיקה `board[a] != ""` חשובה: בלעדיה שלושה תאים ריקים היו נחשבים "שווים" והפונקציה הייתה מחזירה `""` כמנצח.

```kotlin
    return if ("" in board) null else "Draw"
}
```
מגיעים לכאן רק אם אף קו לא מנצח. `"" in board` שקול ל-`board.contains("")`, כלומר האם נשארה משבצת ריקה. אם כן, המשחק ממשיך (`null`). אם לא, הלוח מלא בלי מנצח, וזה `"Draw"`.

למה בודקים ניצחון לפני תיקו? במהלך התשיעי הלוח מתמלא, אבל אותו מהלך יכול גם לסגור שורה. אם היינו בודקים קודם "הלוח מלא" היינו מחזירים תיקו בטעות. מכיוון שהלולאה רצה קודם, ניצחון במהלך האחרון מזוהה כניצחון (יש לזה בדיקה: `winOnLastMoveIsWinNotDraw`).

---

### 2.3 `GameScreen.kt`

ה-imports בראש הקובץ הם רכיבי layout (`Column`, `Row`, `Box`, `Arrangement`), modifiers (`aspectRatio`, `fillMaxHeight`, `fillMaxSize`, `padding`), רכיבי Material 3 (`Button`, `Surface`, `Text`, `MaterialTheme`), `Composable`, `Alignment`, `Modifier`, נגישות (`semantics`, `contentDescription`, `liveRegion`, `LiveRegionMode`), `Preview`, היחידה `dp`, והפונקציה `viewModel`.

המבנה בקובץ הוא state hoisting:
- `GameScreen` היא stateful: היא מחזיקה את ה-ViewModel וקוראת ממנו את המצב.
- `GameContent` ו-`Board` הן stateless: הן מקבלות את המצב כפרמטרים ואת האירועים כ-lambdas. הן רק מציגות ו"מדווחות למעלה" על לחיצות, ולא מחליטות כלום. היתרונות: קל לבדוק אותן, אפשר להציג אותן ב-Preview, ויש מקור אמת אחד למצב (ה-ViewModel).

#### `GameScreen`

```kotlin
// Stateful: reads the state from the ViewModel and passes it down (state hoisting).
@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
```
- `@Composable` מסמן פונקציה שמתארת UI. מותר לקרוא לה רק מתוך composable אחר.
- `viewModel: GameViewModel = viewModel()` הוא פרמטר עם ערך ברירת מחדל. אם לא מעבירים ViewModel (כמו ב-`MainActivity`), `viewModel()` מביאה אותו מה-`ViewModelStoreOwner` הנוכחי, שהוא ה-Activity. בפעם הראשונה היא יוצרת אותו, ובכל פעם אחר כך (גם אחרי סיבוב) מחזירה את אותו מופע. בזכות הפרמטר אפשר גם להעביר ViewModel מבחוץ.

```kotlin
    val status = when (viewModel.winner) {
        null -> "${viewModel.currentPlayer}'s turn"
        "Draw" -> "Draw!"
        else -> "${viewModel.winner} wins!"
    }
```
מחשב את שורת הסטטוס לפי `winner`: אם אין מנצח, "X's turn" או "O's turn". אם תיקו, "Draw!". אחרת, "X wins!" או "O wins!". `when` הוא ביטוי שמחזיר ערך. `${...}` הוא string template. מכיוון שקוראים כאן את `winner` ו-`currentPlayer`, Compose יודעת להריץ את `GameScreen` מחדש כשהם משתנים.

```kotlin
    GameContent(
        board = viewModel.board,
        status = status,
        gameOver = viewModel.winner != null,
        onCellClick = viewModel::onCellClick,
        onPlayAgain = viewModel::playAgain,
    )
}
```
מעבירים למטה רק נתונים פשוטים ופונקציות, לא את ה-ViewModel עצמו:
- `gameOver = viewModel.winner != null` נותן `true` אם יש מנצח או תיקו.
- `viewModel::onCellClick` הוא function reference (הפניה לפונקציה) של המתודה על האובייקט הזה. הסוג שלה `(Int) -> Unit`, בדיוק מה ש-`GameContent` מצפה לו. זה שקול ל-`{ index -> viewModel.onCellClick(index) }`.
- `viewModel::playAgain` מהסוג `() -> Unit`.

#### `GameContent`

```kotlin
// Stateless: only shows what it gets and reports clicks up.
@Composable
fun GameContent(
    board: List<String>,
    status: String,
    gameOver: Boolean,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
```
כל מה שהיא צריכה מגיע כפרמטר: הלוח, הטקסט, האם המשחק נגמר, ושני callbacks. `(Int) -> Unit` הוא סוג של פונקציה שמקבלת `Int` ולא מחזירה כלום. `modifier: Modifier = Modifier` היא המוסכמה ב-Compose: מי שקורא לפונקציה יכול להעביר modifier, וברירת המחדל היא `Modifier` ריק.

```kotlin
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
```
- `Column` מסדר את הילדים אחד מתחת לשני (`Row` מסדר אותם אחד ליד השני).
- `fillMaxSize().padding(16.dp)`: תופס את כל המסך עם שוליים של 16dp. `dp` היא יחידה שלא תלויה בצפיפות המסך.
- `horizontalAlignment = Alignment.CenterHorizontally` ממרכז כל ילד לרוחב.
- `Arrangement.spacedBy(16.dp, Alignment.CenterVertically)` שם רווח של 16dp בין הילדים וממרכז את כל הקבוצה לגובה. Alignment הוא יישור בציר הניצב לכיוון ה-layout, ו-Arrangement הוא סידור לאורך הכיוון.

```kotlin
        Text(
            status,
            style = MaterialTheme.typography.headlineMedium,
            // TalkBack reads the new status (turn / result) when it changes.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
```
שורת הסטטוס בגודל כותרת מה-theme. `semantics { liveRegion = LiveRegionMode.Polite }` הופך את הטקסט ל-live region: כשהוא משתנה ("O's turn", "X wins!") קורא המסך TalkBack מקריא אותו אוטומטית, בלי שהמשתמש יצטרך לגעת בו. `Polite` אומר שההקראה מחכה שהקראה קודמת תסתיים ולא קוטעת אותה.

```kotlin
        // weight(fill = false): the board takes the space left, so it also fits in landscape.
        Board(board, onCellClick, Modifier.weight(1f, fill = false))
```
`weight(1f)` בתוך `Column` נותן ללוח את הגובה שנשאר אחרי שהטקסט והכפתור נמדדו. `fill = false` אומר שהלוח לא חייב למלא את כל הגובה הזה, רק לא לעבור אותו. זה חשוב ב-landscape: הגובה קטן, ובלי `weight` לוח ריבועי ברוחב מלא היה גבוה מהמסך, דוחף את הכפתור החוצה ונחתך. עם `weight` הלוח מוגבל לגובה שנשאר.

```kotlin
        if (gameOver) {
            Button(onClick = onPlayAgain) { Text("Play again") }
        }
    }
}
```
ב-Compose מראים או מסתירים רכיב עם `if` רגיל. כש-`gameOver` הוא `false` הכפתור פשוט לא נמצא בעץ ה-UI. כשהמשחק נגמר, recomposition מוסיפה אותו. לחיצה עליו קוראת ל-`onPlayAgain`, שהוא `viewModel::playAgain`.

#### `Board`

```kotlin
@Composable
fun Board(board: List<String>, onCellClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.aspectRatio(1f, matchHeightConstraintsFirst = true)) {
```
- `aspectRatio(1f)` שומר על הלוח ריבועי (רוחב = גובה).
- `matchHeightConstraintsFirst = true` אומר לחשב את הגודל קודם לפי הגובה המותר. ב-landscape הגובה הוא המגבלה, ולכן הלוח לוקח את הגובה שנשאר ומחשב ממנו את הרוחב. ברירת המחדל מתחילה מהרוחב, וזה היה נותן ריבוע ברוחב כל המסך, גבוה מדי. יחד עם `weight(1f, fill = false)` הלוח נכנס גם ב-portrait וגם ב-landscape.
- ה-`modifier` שמגיע מבחוץ (עם ה-`weight`) הוא הבסיס, ואליו מוסיפים את `aspectRatio`.

```kotlin
        for (row in 0..2) {
            Row(Modifier.weight(1f)) {
                for (col in 0..2) {
                    val index = row * 3 + col
```
שתי לולאות רגילות של Kotlin בונות 3 שורות של 3 משבצות. `0..2` הוא טווח כולל: 0, 1, 2. כל `Row` מקבל `weight(1f)` בתוך ה-`Column`, ולכן כל שורה מקבלת שליש מהגובה. `index = row * 3 + col` ממיר שורה ועמודה לאינדקס ברשימה השטוחה.

```kotlin
                    Surface(
                        onClick = { onCellClick(index) },
```
`Surface` עם `onClick` הוא משבצת לחיצה: הוא מטפל בלחיצה, מציג אפקט לחיצה (ripple), ומסומן לנגישות כרכיב לחיץ. ה-lambda קורא ל-`onCellClick` עם האינדקס של המשבצת הזו. `Board` לא משנה כלום בעצמו, היא רק מדווחת למעלה איזו משבצת נלחצה.

```kotlin
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp)
```
- `weight(1f)` בתוך `Row` נותן לכל משבצת שליש מהרוחב.
- `fillMaxHeight()` ממלא את גובה השורה.
- `padding(4.dp)` מרווח קטן בין המשבצות, כדי שייראו כמשבצות נפרדות.

```kotlin
                            // so TalkBack can name an empty cell
                            .semantics { contentDescription = "Row ${row + 1}, column ${col + 1}, ${board[index].ifEmpty { "empty" }}" },
```
תיאור לקורא המסך TalkBack, למשל "Row 1, column 3, X" או "Row 2, column 2, empty". בלי זה משבצת ריקה לא מכילה טקסט, ו-TalkBack לא היה יודע מה להקריא. `row + 1` כי משתמשים סופרים מ-1 ולא מ-0. `ifEmpty { "empty" }` היא פונקציה של `String` ב-Kotlin: אם המחרוזת ריקה מחזירה `"empty"`, אחרת את המחרוזת עצמה.

```kotlin
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
```
פינות מעוגלות וצבע רקע מה-theme, כדי שהמשבצת תהיה שונה מהרקע.

```kotlin
                        Box(contentAlignment = Alignment.Center) {
                            Text(board[index], style = MaterialTheme.typography.displayMedium)
                        }
```
`Box` ממרכז את הטקסט בתוך המשבצת. הטקסט הוא `"X"`, `"O"` או ריק, בגודל גדול (`displayMedium`).

#### `@Preview`

```kotlin
@Preview(showBackground = true)
@Composable
fun GameContentPreview() {
    MaterialTheme {
        GameContent(
            board = listOf("X", "O", "X", "", "O", "", "", "", ""),
            status = "X's turn",
            gameOver = false,
            onCellClick = {},
            onPlayAgain = {},
        )
    }
}
```
`@Preview` מאפשר ל-Android Studio להציג את המסך בחלון ה-Preview בלי להריץ אמולטור. `showBackground = true` מוסיף רקע לבן. בזכות ה-state hoisting אפשר להעביר ל-`GameContent` לוח לדוגמה ו-lambdas ריקים (`{}`) בלי ViewModel. זו דוגמה טובה ליתרון של composable שהוא stateless. הפונקציה הזו לא רצה באפליקציה עצמה.

---

### 2.4 `GameTest.kt` (בדיקות יחידה)

הקובץ נמצא ב-`app/src/test`, ולכן הבדיקות רצות על ה-JVM במחשב (`./gradlew test`), בלי מכשיר או אמולטור. משתמשים ב-JUnit 4: `@Test` מסמן פונקציית בדיקה, `assertEquals(expected, actual)` בודקת שהערכים שווים, ו-`assertNull` בודקת שהערך `null`. חלק מהבדיקות כתובות כ-expression body (`fun x() = ...`), כלומר פונקציה של שורה אחת.

```kotlin
    @Test
    fun emptyBoardHasNoWinner() = assertNull(findWinner(List(9) { "" }))
```
בלוח ריק אין מנצח והמשחק ממשיך, לכן `null` (ולא `""`, ולא `"Draw"`).

```kotlin
    @Test
    fun columnWins() = assertEquals("O", findWinner(listOf("O", "X", "", "O", "X", "", "O", "", "X")))
```
O נמצא באינדקסים 0, 3, 6, שהם העמודה השמאלית. בודק שניצחון בעמודה מזוהה.

```kotlin
    @Test
    fun fullBoardWithoutLineIsDraw() =
        assertEquals("Draw", findWinner(listOf("X", "O", "X", "X", "O", "O", "O", "X", "X")))
```
לוח מלא בלי אף קו של שלושה זהים מחזיר `"Draw"`.

```kotlin
    @Test
    fun winOnLastMoveIsWinNotDraw() =
        assertEquals("X", findWinner(listOf("X", "O", "X", "O", "X", "O", "O", "X", "X")))
```
הלוח מלא, אבל ל-X יש אלכסון 0, 4, 8. התוצאה חייבת להיות `"X"` ולא `"Draw"`. זו הבדיקה שמוכיחה שבודקים ניצחון לפני תיקו.

```kotlin
    @Test
    fun xWinsAndTakenCellIsIgnored() {
        val game = GameViewModel()
```
בודק את ה-ViewModel עצמו. יוצרים אותו ישירות עם `GameViewModel()`, כי אין לו פרמטרים, ו-`mutableStateOf` עובד גם בלי מסך.

```kotlin
        game.onCellClick(0) // X
        game.onCellClick(0) // taken: ignored, still O's turn
        assertEquals("O", game.currentPlayer)
```
X משחק במשבצת 0. לחיצה נוספת על 0 (תפוסה) צריכה להתעלם, ולכן התור עדיין של O. אם הלחיצה לא הייתה מתעלמת, התור היה עובר בחזרה ל-X.

```kotlin
        listOf(3, 1, 4, 2).forEach(game::onCellClick) // O, X, O, X -> X has 0,1,2
        assertEquals("X", game.winner)
```
ארבעה מהלכים: O ב-3, X ב-1, O ב-4, X ב-2. ל-X יש עכשיו 0, 1, 2 (השורה העליונה), ולכן `winner` הוא `"X"`. `forEach(game::onCellClick)` מפעילה את `onCellClick` על כל מספר ברשימה (שוב function reference).

```kotlin
        game.onCellClick(8) // game over: ignored
        assertEquals("", game.board[8])
```
אחרי שהמשחק נגמר, לחיצה על משבצת ריקה (8) לא עושה כלום. המשבצת נשארת ריקה.

```kotlin
        game.playAgain()
        assertEquals(List(9) { "" }, game.board)
        assertEquals("X", game.currentPlayer)
        assertNull(game.winner)
    }
```
`playAgain` מאפסת הכל: לוח ריק, X מתחיל, אין מנצח.

---

### 2.5 `AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
```
קובץ ה-manifest מתאר ל-Android את האפליקציה. זה קובץ ה-XML היחיד בפרויקט, כי Android מחייב אותו. אין בו `package`, כי שם החבילה מוגדר ב-Gradle (`namespace`).

```xml
    <application
        android:label="Tic Tac Toe"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
```
- `android:label` הוא השם שמופיע מתחת לאייקון ובכותרת האפליקציה.
- `android:theme` הוא theme מובנה של מערכת Android (הקידומת `@android:`), לא קובץ שלנו. `NoActionBar` כי לא רוצים פס כותרת מעל המסך. ה-theme הזה משפיע רק על החלון עצמו, וכל העיצוב בתוך המסך בא מ-`MaterialTheme` של Compose. בזכות theme מובנה לא צריך תיקיית `res/` בכלל: אין `styles.xml`, אין `strings.xml` ואין layouts. בגלל שאין `android:icon`, המערכת מציגה אייקון ברירת מחדל.

```xml
        <activity
            android:name=".MainActivity"
            android:exported="true">
```
רושם את `MainActivity`. הנקודה בתחילת `.MainActivity` אומרת "בתוך ה-namespace", כלומר `com.example.tictactoe.MainActivity`. `android:exported="true"` אומר שאפליקציות אחרות (כאן ה-launcher של הטלפון) מורשות להפעיל את ה-Activity. מ-Android 12 (API 31) חובה לכתוב את זה במפורש לכל Activity שיש לה `intent-filter`, אחרת הבנייה נכשלת.

```xml
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
```
`MAIN` אומר שזו נקודת הכניסה של האפליקציה, ו-`LAUNCHER` אומר להציג אותה ברשימת האפליקציות של הטלפון. כשלוחצים על האייקון, זו ה-Activity שנפתחת.

למה אין קבצי layout ב-XML? כל ה-UI כתוב ב-Jetpack Compose, בקוד Kotlin. Compose מחליפה את מערכת ה-Views וה-layouts הישנה, וזו גם דרישת התרגיל.

---

### 2.6 קבצי Gradle והגדרות (בקצרה)

**`settings.gradle.kts`**
- `pluginManagement { repositories {...} }` קובע מאיפה מורידים plugins: `google()` (plugins של Android), `mavenCentral()`, `gradlePluginPortal()`.
- `dependencyResolutionManagement` קובע מאיפה מורידים ספריות: `google()` ו-`mavenCentral()`. `FAIL_ON_PROJECT_REPOS` אוסר על מודול להגדיר repositories משלו, כדי שכל ההגדרה תהיה במקום אחד.
- `rootProject.name = "TicTacToe"` הוא שם הפרויקט, ו-`include(":app")` מוסיף את המודול היחיד, `app`.

**`build.gradle.kts` (בשורש)**
```kotlin
    alias(libs.plugins.android.application) apply false
```
מצהיר על שלושת ה-plugins ועל הגרסאות שלהם פעם אחת, בלי להפעיל אותם בשורש (`apply false`). הם מופעלים רק במודול `app`.

**`app/build.gradle.kts`**
- `plugins`:
  - `android.application` הוא Android Gradle Plugin, שבונה APK.
  - `kotlin.android` מקמפל Kotlin לאנדרואיד.
  - `kotlin.compose` הוא ה-Compose compiler plugin. מ-Kotlin 2.0 הוא plugin נפרד, והוא מה שהופך פונקציות `@Composable` לקוד שיודע לבצע recomposition.
- `namespace = "com.example.tictactoe"`: החבילה של הקוד ושל המחלקה `R` (שם מחליף ל-`package` ב-manifest).
- `compileSdk = 34`: גרסת ה-API של Android (14) שמולה מקמפלים. זה קובע אילו APIs זמינים בקוד.
- `applicationId`: המזהה הייחודי של האפליקציה במכשיר ובחנות.
- `minSdk = 24`: הגרסה הנמוכה ביותר שהאפליקציה תותקן עליה (Android 7.0).
- `targetSdk = 34`: הגרסה שהאפליקציה נבדקה מולה. המערכת מפעילה את ההתנהגויות של הגרסה הזו.
- `versionCode = 1` הוא מספר גרסה פנימי (מספר שלם שעולה בכל שחרור), ו-`versionName = "1.0"` הוא מה שהמשתמש רואה.
- `compileOptions` ו-`kotlinOptions` עם 17: מקמפלים ל-Java 17.
- `buildFeatures { compose = true }` מפעיל תמיכה ב-Compose במודול.
- `dependencies`:
  - `implementation(platform(libs.androidx.compose.bom))`: ה-Compose BOM (Bill of Materials). הוא קובע גרסאות תואמות לכל ספריות Compose, ולכן ב-catalog אין גרסה ל-`material3`, `ui-tooling` ו-`ui-tooling-preview`.
  - `material3`: רכיבי Material 3 (`Button`, `Surface`, `Text`, `MaterialTheme`). דרכו מגיעות גם ספריות הבסיס של Compose (runtime, ui, foundation).
  - `ui-tooling-preview`: האנוטציה `@Preview`.
  - `debugImplementation(ui-tooling)`: הכלים ש-Android Studio צריך כדי לצייר את ה-Preview. נכלל רק בגרסת debug ולא נכנס לגרסה הסופית.
  - `activity-compose`: `ComponentActivity.setContent`, החיבור בין Activity ל-Compose.
  - `lifecycle-viewmodel-compose`: הפונקציה `viewModel()` ל-Compose. דרכה מגיעה גם המחלקה `ViewModel`.
  - `testImplementation(junit)`: JUnit 4, רק לבדיקות.

**`gradle/libs.versions.toml` (version catalog)**
קובץ אחד שמרכז את כל הגרסאות והספריות:
- `[versions]`: AGP 8.5.2, Kotlin 2.0.21, Compose BOM 2024.06.00 וכו'.
- `[libraries]`: שמות קצרים לספריות. מקף בשם הופך לנקודה ב-Gradle, למשל `androidx-material3` הופך ל-`libs.androidx.material3`.
- `[plugins]`: שמות קצרים ל-plugins. שני ה-plugins של Kotlin חולקים את אותה גרסה (`version.ref = "kotlin"`), כי ה-Compose compiler חייב להתאים לגרסת Kotlin.

היתרון: משנים גרסה במקום אחד, ואין גרסאות כתובות בקבצי ה-build.

**`gradle.properties`**
- `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8`: זיכרון ל-Gradle וקידוד קבצים.
- `android.useAndroidX=true`: משתמשים בספריות AndroidX.
- `android.nonTransitiveRClass=true`: מחלקת `R` של כל מודול מכילה רק את המשאבים שלו. ברירת מחדל מודרנית, ואצלנו כמעט לא רלוונטי כי אין `res/`.
- `kotlin.code.style=official`: סגנון הקוד הרשמי של Kotlin.

**`.gitignore`**
לא מכניסים ל-git: תוצרי בנייה (`build/`, `.gradle/`, `.kotlin/`), `local.properties` (הנתיב ל-SDK במחשב הספציפי), קבצי Android Studio (`.idea/`, `*.iml`), `captures/`, הקלטות מסך (`*.mp4`) ו-`.DS_Store` של Mac.

**`.gitattributes`**
`gradlew` נשמר עם סופי שורה LF, כדי שירוץ ב-Linux וב-Mac. קבצי `.bat` נשמרים עם CRLF, כדי שירוצו ב-Windows.

---

## 3. שאלות שהמרצה עלול לשאול

**1. מה קורה כשמסובבים את המסך?**
ה-Activity נהרסת ונוצרת מחדש, ו-`onCreate` ו-`setContent` רצים שוב. `viewModel()` מחזירה את אותו `GameViewModel`, שלא נהרס, ולכן הלוח, התור והמנצח נשארים.

**2. למה ViewModel ולא `remember`?**
`remember` שומר ערך רק כל עוד ה-composition קיים. בסיבוב ה-Activity וה-composition נהרסים והערך הולך לאיבוד. ViewModel שורד שינויי configuration. בנוסף, הלוגיקה של המשחק מופרדת מה-UI ואפשר לבדוק אותה ב-unit test. (אפשרות אחרת הייתה `rememberSaveable`.)

**3. מה זה state hoisting?**
העלאת המצב למעלה, לרכיב שמעל. `GameContent` ו-`Board` לא מחזיקים מצב: הם מקבלים את הנתונים כפרמטרים ואת האירועים כ-lambdas (`onCellClick`, `onPlayAgain`). המצב נמצא במקום אחד (ה-ViewModel), והנתונים זורמים למטה ואירועים זורמים למעלה. בזכות זה אפשר להשתמש בהם ב-`@Preview` עם נתונים לדוגמה.

**4. מה זה recomposition?**
כש-state ש-composable קרא משתנה, Compose מריצה את ה-composable מחדש עם הערכים החדשים ומעדכנת רק את מה שהשתנה במסך. אצלנו `board`, `currentPlayer` ו-`winner` הם `mutableStateOf`, ולכן כל השמה אליהם גורמת ל-recomposition.

**5. למה יוצרים רשימה חדשה ל-`board` במקום לשנות תא?**
Compose מזהה שינוי רק כשמשימים ערך חדש ל-state. שינוי בתוך אותה רשימה לא מודיע ל-Compose, והמסך לא היה מתעדכן. `toMutableList().apply { set(...) }` יוצרת עותק חדש ומשימה אותו.

**6. מה קורה אם לוחצים על משבצת תפוסה?**
כלום. השורה הראשונה ב-`onCellClick` היא `if (board[index] != "" || winner != null) return`, והפונקציה יוצאת לפני שמשהו משתנה. אותו דבר אחרי סוף המשחק. הבדיקה `xWinsAndTakenCellIsIgnored` בודקת את שני המקרים.

**7. איך מזהים תיקו? ומה אם הניצחון קורה במהלך התשיעי?**
`findWinner` בודקת קודם את 8 הקווים. רק אם אין מנצח היא בודקת `"" in board`: אם אין משבצת ריקה, זה `"Draw"`. מכיוון שהניצחון נבדק קודם, ניצחון במהלך האחרון מזוהה כניצחון ולא כתיקו.

**8. איך יודעים מי ניצח?**
עוברים על `lines`, 8 שלשות של אינדקסים (3 שורות, 3 עמודות, 2 אלכסונים). אם שלושת התאים לא ריקים ושווים, מחזירים את הסימן שבהם.

**9. למה אין קבצי XML חוץ מה-manifest?**
כל ה-UI כתוב ב-Compose בקוד Kotlin, אז אין layouts. ה-theme של החלון הוא theme מובנה של Android (`@android:style/Theme.Material.Light.NoActionBar`), ולכן אין צורך ב-`styles.xml`. השם כתוב ישירות ב-manifest. ה-manifest הוא חובה של Android.

**10. מה עושה ה-Compose BOM?**
קובע סט גרסאות שנבדקו ביחד לכל ספריות Compose. מציינים גרסה אחת (BOM `2024.06.00`), וספריות כמו `material3` ו-`ui-tooling` מקבלות ממנו גרסאות תואמות, בלי לכתוב גרסה לכל אחת.

**11. איך הייתם מוסיפים מונה ניצחונות?**
(זה לא קיים בקוד, זו תשובה היפותטית.) מוסיפים ל-`GameViewModel` שני משתנים כמו `var xWins by mutableStateOf(0)` עם `private set`, ומגדילים את המתאים ב-`onCellClick` אחרי `findWinner` כשהתוצאה היא `"X"` או `"O"`. ב-`playAgain` לא מאפסים אותם. מעבירים אותם דרך `GameScreen` כפרמטר ל-`GameContent` ומציגים ב-`Text`.

**12. מה שורד process death (כשהמערכת הורגת את האפליקציה ברקע)?**
כלום, ובכנות: ה-ViewModel לא שורד process death. הוא חי רק בזיכרון של התהליך, ואם המערכת הורגת את התהליך, המשחק מתחיל מחדש עם לוח ריק. כדי לשמור גם במקרה הזה צריך `SavedStateHandle` ב-ViewModel או `rememberSaveable`, שנשמרים ב-Bundle. התרגיל לא דרש את זה, הוא דרש רק שסיבוב לא יאפס את המשחק.

**13. מה עושה `viewModel::onCellClick`?**
זו הפניה לפונקציה (function reference) של המתודה על המופע הזה של ה-ViewModel. הסוג שלה `(Int) -> Unit`, כמו הפרמטר `onCellClick` של `GameContent`. זה שקול ל-`{ index -> viewModel.onCellClick(index) }`.

**14. למה `private set`?**
כדי שרק ה-ViewModel יוכל לשנות את המצב. המסך יכול לקרוא אותו, אבל כדי לשנות הוא חייב לקרוא ל-`onCellClick` או `playAgain`, ושם נמצאים כל הכללים (משבצת תפוסה, סוף משחק).

**15. איך הלוח נכנס במסך גם ב-landscape?**
`Modifier.weight(1f, fill = false)` נותן ללוח לכל היותר את הגובה שנשאר אחרי הטקסט והכפתור. `aspectRatio(1f, matchHeightConstraintsFirst = true)` שומר עליו ריבועי ומחשב את הגודל קודם לפי הגובה, ולכן הוא לא יוצא מהמסך.
