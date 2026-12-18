# Release notes — Vocabulary Builder 4.7 (66)

**Previous committed version:** 4.6 (65). Last written Play notes were 4.5.2 (64).

## Play Console “What’s new” (user-facing)

```
<en-GB>
Pick the days you want a study reminder, and allow notifications so it can arrive.
In practice, the choices stay on screen, and a wrong answer shows the word's definition.
The Favourites practice button comes back when you scroll up.
The app now draws edge to edge under the status bar.
</en-GB>
<de-DE>
Wähle die Tage für deine Lernerinnerung und erlaube Benachrichtigungen, damit sie ankommt.
Beim Üben bleiben die Antwortmöglichkeiten sichtbar, und eine falsche Antwort zeigt die Definition des Wortes.
Die Übungs-Schaltfläche bei den Favoriten kommt zurück, wenn du nach oben scrollst.
Die App reicht jetzt bis unter die Statusleiste.
</de-DE>
<es-419>
Elige los días del recordatorio de estudio y permite las notificaciones para que pueda llegar.
En la práctica, las opciones siguen en pantalla y una respuesta incorrecta muestra la definición de la palabra.
El botón de práctica en Favoritos vuelve cuando te desplazas hacia arriba.
La app ahora llega hasta debajo de la barra de estado.
</es-419>
<es-ES>
Elige los días en los que quieres un recordatorio de estudio y permite las notificaciones para que pueda llegar.
En la práctica, las opciones siguen en pantalla y una respuesta incorrecta muestra la definición de la palabra.
El botón de práctica en Favoritos vuelve al desplazarte hacia arriba.
La aplicación ahora se extiende por debajo de la barra de estado.
</es-ES>
<es-US>
Elige los días del recordatorio de estudio y permite las notificaciones para que pueda llegar.
En la práctica, las opciones se quedan en pantalla y una respuesta incorrecta muestra la definición de la palabra.
El botón de práctica en Favoritos vuelve cuando te desplazas hacia arriba.
La app ahora llega hasta debajo de la barra de estado.
</es-US>
<fr-FR>
Choisissez les jours de votre rappel d'étude et autorisez les notifications pour qu'il puisse arriver.
Pendant la pratique, les choix restent à l'écran et une mauvaise réponse affiche la définition du mot.
Le bouton d'entraînement des favoris réapparaît lorsque vous remontez la liste.
L'application s'affiche désormais bord à bord sous la barre d'état.
</fr-FR>
<ja-JP>
学習リマインダーを受け取る曜日を選び、届くように通知を許可してください。
練習では選択肢が画面に残り、間違えるとその単語の意味が表示されます。
お気に入りの練習ボタンは、上にスクロールすると戻ります。
アプリはステータスバーの下まで、画面いっぱいに表示されます。
</ja-JP>
<ko-KR>
학습 알림을 받을 요일을 고르고, 알림이 오도록 알림을 허용하세요.
연습에서는 선택지가 화면에 남고, 틀리면 단어의 뜻이 표시됩니다.
즐겨찾기에서 연습 버튼은 위로 스크롤하면 다시 나타납니다.
앱이 상태 표시줄 아래까지 화면 가장자리에 맞춰 표시됩니다.
</ko-KR>
<pt-BR>
Escolha os dias do lembrete de estudo e permita as notificações para que ele chegue.
Na prática, as opções ficam na tela e uma resposta errada mostra a definição da palavra.
O botão de prática em Favoritos volta quando você rola para cima.
O app agora vai de ponta a ponta até embaixo da barra de status.
</pt-BR>
<zh-HK>
你可以選擇學習提醒的日子，並允許通知，提醒才會送達。
練習時，選項會留在畫面上；答錯會顯示該詞的解釋。
「我的最愛」的練習按鈕在向上捲動時會重新出現。
應用程式現在會延伸至狀態列下方，貼齊畫面邊緣。
</zh-HK>
```

## Technical summary

### Platform & build
- Target / compile SDK remains **API 36**
- Android Gradle Plugin **8.9.1**, Gradle **8.11.1**
- Java 17
- Release signing via local `keystore.properties` (not committed)
- `free`, `pro`, `huawei`, and `huaweiPro` flavors unchanged
- This launch is **4.7**, version code **66**

### This update
- Study reminder can be limited to selected weekdays. The app requests notification permission before the first schedule
- Reminders stay inexact. No `USE_EXACT_ALARM`
- Practice shows the answer choices, keeps the same question after a wrong answer while the definition is open, and hides the next button during the quiz
- Quiz cards use the same 16dp side inset as the word card
- The Favorites practice button returns to its place when the list scrolls up

### Still true from 4.6
- Status bar color and insets go through `StatusBarBlend`
- Settings theme label is “Follow System”

## Before upload
- [ ] `keystore.properties` is present on the machine that builds the release. It is not in git
- [ ] Confirm version code **66** is not already used in Play Console
- [ ] Build a new signed `free` AAB. Do not upload `app/free/release/app-free-release.aab` from the repo, and do not upload the Huawei flavors
- [ ] In Play Console, paste the “What’s new” text above into the release notes for this launch
- [ ] Confirm target API **36** and do not declare an advertising ID
