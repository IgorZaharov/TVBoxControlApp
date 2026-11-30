# Google Play release guide

This guide tells you how to fill every field in Google Play Console for the first release of Tiny TVBox Remote Control (Android, package `com.tvboxremote.app`). Do the steps in order. Each text field has the text to paste and its character limit. The English (United States) text is first, then the Ukrainian text.

The store images are in this folder:

| Folder | What it contains |
|---|---|
| `screenshots/en`, `screenshots/uk` | Eight phone screenshots, 1080 × 1920 px (9:16), PNG without alpha |
| `feature-graphic/en`, `feature-graphic/uk` | Feature graphic, 1024 × 500 px, PNG without alpha. This is the header banner of the listing. |
| `icon-512.png` | The store icon, 512 × 512 px |

The images come from the same generator as the App Store images. To change a text or a screen, edit `tools/store_art/store_art.html`, then run this command in the repository folder:

```powershell
python tools/store_art/build_store_art.py
```

Google Play has no separate "search banner". Play search shows the icon, the name, the rating and, for some searches, the first screenshots or the feature graphic. Thus the first three screenshots and the feature graphic do the work of a search banner.

## 0. Fix these items before you start

These items stop the release or the review. Fix them first.

1. Target API level 36: done. Since August 31, 2026, Google Play accepts new apps only if they target Android 16 (API level 36) or higher. `android/app/build.gradle.kts` now has `compileSdk = 36` and `targetSdk = 36`. Android 16 changes some behavior for these apps. On a large screen (a tablet or an open foldable), it ignores the portrait lock, so the remote can turn to landscape. Test the app on an Android 16 phone, and on a tablet if you can. The receiver (`android/receiver`) still targets API 35. It is not on Google Play, so the rule does not apply to it.
2. Play Protect instructions: done. The hint `guide4_blocked` in the receiver install guide no longer tells the user to turn off Play Protect. It now tells the user to install the receiver with ADB and gives the GitHub address. Google's Device and Network Abuse policy does not allow apps that help users get around security protections, and a reviewer could read the old hint that way. The receiver README on GitHub still has the Play Protect steps.
3. The privacy policy is public: https://igorzaharov.github.io/TVBoxControlApp/privacy/. The support page is https://igorzaharov.github.io/TVBoxControlApp/. The Pages workflow (`.github/workflows/pages.yml`) publishes them from `legal/` and `site/`.
4. Test the Android app on a real TV box, over Wi-Fi and over Bluetooth. The README says that no app was tested on a box yet.
5. Make sure that the screenshots show the real app. The phone screens are drawn from `docs/UI_SPEC.md`. Google can remove a listing with screenshots that do not show the app as it is. If a screen is different, take a screenshot on the phone, save it as `tools/store_art/real/<en or uk>/<name>.png`, and run the build script again. The names for Google Play are `remote`, `devices`, `keyboard`, `mouse`, `controller`, `ir`, and `widgets`.
6. Make the app bundle. The Release workflow (`.github/workflows/release.yml`) signs `app-release.aab` with your upload key. See `docs/RELEASE_SIGNING.md`. Each upload needs a higher version code than the one before.

### If your developer account is a new personal account

If you made a personal developer account after November 13, 2023, Google does not let you release to production at once. You must first run a closed test with at least 12 testers who stay opted in for 14 days in a row. Then you apply for production access on the Dashboard. Start the closed test early (step 6), because the 14 days are the slowest part of the release. An organization account does not have this requirement.

## 1. Create the app

Open [Play Console](https://play.google.com/console), then All apps, then Create app.

| Field | Value | Note |
|---|---|---|
| App name | `Tiny TVBox Remote Control` | 25 of 30 characters. The name on the phone stays "TVBox Remote" (`app_name`). |
| Default language | English (United States) – en-US | |
| App or game | App | |
| Free or paid | Free | You cannot change a free app to paid later. |
| Declarations | Select both: Developer Program Policies, and US export laws | The app uses only the standard encryption of Android (TLS), so the export declaration is true. |

## 2. Main store listing

Open Grow users, then Store presence, then Main store listing. Fill the English text. Then click Manage translations, add Ukrainian – uk, and fill the same fields in Ukrainian.

### App details

| Field | English (United States) | Ukrainian |
|---|---|---|
| App name (30) | `Tiny TVBox Remote Control` | `Tiny TVBox Remote Control` |
| Short description (80) | see below | see below |
| Full description (4000) | see below | see below |

Short description, English (79 characters):

```
Remote, keyboard, gyro mouse and gamepad for Android TV boxes. Wi-Fi, Bluetooth
```

Short description, Ukrainian (80 characters):

```
Пульт, клавіатура, гіромиша й геймпад для приставок Android TV. Wi-Fi, Bluetooth
```

Full description, English:

```
Tiny TVBox Remote Control turns your Android phone into a remote control for Android TV and Google TV devices. It connects over Wi-Fi or Bluetooth. There is no account to create and there are no ads.

Remote control
• Large D-pad with OK, Back, Home and Menu keys
• Power button that shows if the TV is on or off
• Volume up, volume down and mute
• Media keys: play/pause, rewind, fast forward, previous, next, channel up and down, input, guide, search, all apps and settings

Wi-Fi or Bluetooth
• Wi-Fi: the app finds the TV devices on your network. Pair once with the code that the TV shows. The connection is encrypted.
• Bluetooth: the phone connects to the box as a remote, keyboard, mouse and game controller. The box needs no extra app.

Keyboard
• Type on the TV with your phone keyboard
• Search, type Wi-Fi passwords and sign in to apps much faster
• Text in any language over Wi-Fi

Gyro mouse
• Move the phone to move a cursor on the TV, or use the touch pad
• Tap to click, drag with two fingers to scroll
• Over Bluetooth, the mouse works with no extra app. Over Wi-Fi, it needs the free TVBox Remote Receiver app on the box. The app shows you how to install it.

Game controller
• Turn the phone sideways for a full gamepad: D-pad, two sticks, A B X Y, L1 L2 R1 R2, Select and Start
• Over Bluetooth, the box sees a standard gamepad
• Move and resize each control in the layout editor

IR buttons
• Three buttons that send IR codes, for example to turn on the TV, change its input or control a soundbar
• Pick a key from the code list (Samsung, LG, Sony, Panasonic, Philips) or type a code (NEC, Sony, RC5, Panasonic, Pronto hex)
• Only on phones with an IR emitter

Home screen widgets
• A 3 × 3 widget and a compact 4 × 2 widget with D-pad, Power, Back and Home
• A press goes to the box without opening the app
• Swipe the widget to go to the next box

Make it yours
• Dark, light or system theme
• Blue, green, orange, red or rainbow accent
• Gradient, leather or satin background
• Haptics, press sound and keep screen on

Privacy
The app does not collect any data. It talks only to the TV devices on your local network and the devices that you connect with Bluetooth.

Requirements
• An Android TV or Google TV device: a TV box, a streaming stick or a TV
• For Wi-Fi: the phone and the TV device on the same network
• Android 9 or later

Android TV and Google TV are trademarks of Google LLC. This app is not made, endorsed or sponsored by Google.
```

Full description, Ukrainian:

```
Tiny TVBox Remote Control перетворює ваш Android-телефон на пульт для пристроїв Android TV і Google TV. Застосунок працює через Wi-Fi або Bluetooth. Не потрібно створювати акаунт, і немає реклами.

Пульт
• Велика хрестовина з кнопками OK, «Назад», «Додому» і «Меню»
• Кнопка живлення показує, увімкнений телевізор чи ні
• Гучніше, тихіше і вимкнення звуку
• Медіаклавіші: відтворення і пауза, перемотування назад і вперед, попередній і наступний, канали, вхід, гід, пошук, усі застосунки і налаштування

Wi-Fi або Bluetooth
• Wi-Fi: застосунок знаходить телевізори і приставки у вашій мережі. Підключіть один раз за кодом, який показує телевізор. З’єднання зашифроване.
• Bluetooth: телефон підключається до приставки як пульт, клавіатура, миша і геймпад. Приставці не потрібен додатковий застосунок.

Клавіатура
• Вводьте текст на телевізорі з клавіатури телефона
• Пошук, паролі Wi-Fi і вхід у застосунки набагато швидше
• Текст будь-якою мовою через Wi-Fi

Гіромиша
• Рухайте телефоном, щоб рухати курсор на телевізорі, або користуйтеся сенсорною панеллю
• Торкніться, щоб натиснути, проведіть двома пальцями, щоб прокрутити
• Через Bluetooth миша працює без додаткового застосунку. Через Wi-Fi потрібен безкоштовний застосунок TVBox Remote Receiver на приставці. Застосунок покаже, як його встановити.

Геймпад
• Поверніть телефон, щоб отримати повний геймпад: хрестовина, два стіки, A B X Y, L1 L2 R1 R2, Select і Start
• Через Bluetooth приставка бачить стандартний геймпад
• Переміщуйте кнопки і змінюйте їх розмір у редакторі розкладки

ІЧ-кнопки
• Три кнопки, які надсилають ІЧ-коди, наприклад щоб увімкнути телевізор, змінити вхід або керувати саундбаром
• Виберіть клавішу зі списку кодів (Samsung, LG, Sony, Panasonic, Philips) або введіть код (NEC, Sony, RC5, Panasonic, Pronto hex)
• Лише на телефонах з ІЧ-передавачем

Віджети на головному екрані
• Віджет 3 × 3 і компактний віджет 4 × 2 з хрестовиною, живленням, «Назад» і «Додому»
• Натискання йде на приставку без відкриття застосунку
• Проведіть по віджету, щоб перейти до наступної приставки

Налаштуйте під себе
• Темна, світла або системна тема
• Синій, зелений, помаранчевий, червоний або райдужний акцент
• Фон: градієнт, шкіра або сатин
• Вібровідгук, звук натискання і екран без вимкнення

Конфіденційність
Застосунок не збирає жодних даних. Він зв’язується лише з телевізорами у вашій локальній мережі і з пристроями, які ви підключили через Bluetooth.

Вимоги
• Пристрій Android TV або Google TV: приставка, стрімінговий стік або телевізор
• Для Wi-Fi: телефон і телевізор в одній мережі
• Android 9 або новіша

Android TV і Google TV — торговельні марки Google LLC. Цей застосунок не створений, не схвалений і не спонсорований Google.
```

The description has no all-caps headings, no emoji, and no words such as "best", "free" or "#1". The Google Play metadata policy does not allow them in a way that misleads or spams.

### Graphics

| Field | File | Rules |
|---|---|---|
| App icon | `icon-512.png` | 512 × 512 px PNG, up to 1 MB. Google Play adds the round corners and the shadow. |
| Feature graphic | `feature-graphic/en/feature-graphic-1024x500.png` | 1024 × 500 px, JPEG or 24-bit PNG without alpha. For Ukrainian, upload the file from `feature-graphic/uk`. |
| Video | Leave it empty, or a YouTube link | Optional. The feature graphic is the cover of the video. |
| Phone screenshots | The eight files from `screenshots/en` (Ukrainian: `screenshots/uk`) | 2 to 8 screenshots. Google promotes an app in more places if it has at least 4 screenshots of at least 1080 px. These are 1080 × 1920 px. |
| 7-inch and 10-inch tablet screenshots | Leave them empty | Optional. Add them only if you test the app on tablets. |
| Chromebook, Android TV, Wear OS, Android XR | Leave them empty | The phone app is not for these devices. |

Upload the screenshots in this order. The first three show in more places than the others.

| # | File | Message |
|---|---|---|
| 1 | `01-remote.png` | The remote for your TV box |
| 2 | `02-wifi-bluetooth.png` | Wi-Fi or Bluetooth |
| 3 | `03-keyboard.png` | Type on the TV from your phone |
| 4 | `04-gyro-mouse.png` | Point and click with the gyro mouse |
| 5 | `05-controller.png` | Play with a game controller |
| 6 | `06-ir-buttons.png` | Turn on the TV with IR |
| 7 | `07-widgets.png` | A remote on your home screen |
| 8 | `08-themes.png` | Make it yours |

Click Save.

## 3. Store settings

Open Grow users, then Store presence, then Store settings.

| Field | Value | Note |
|---|---|---|
| App or game | App | |
| Category | Tools | Other remote control apps are in Tools. |
| Tags | Up to 5 tags that match the app, for example remote control and TV tags | Click Manage tags and select from Google's list. |
| Email address | `igor.zakharov.dev@gmail.com` | Required. Users see it on the listing. |
| Phone number | Leave it empty | Optional |
| Website | `https://igorzaharov.github.io/TVBoxControlApp/` | Optional, but it helps users trust the app. |
| External marketing | On | Google can show the app in ads outside Google Play. |

## 4. App content

Open Policy and programs, then App content. Fill every declaration. The Dashboard shows the open ones.

| Declaration | Answer | Note |
|---|---|---|
| Privacy policy | `https://igorzaharov.github.io/TVBoxControlApp/privacy/` | Required for every app |
| App access | All functionality is available without any access restrictions | The app has no login. |
| Ads | No, my app does not contain ads | |
| Content rating | See "Content rating" below | |
| Target audience and content | Age groups 13–15, 16–17, 18 and over. "Could your store listing unintentionally appeal to children?" No. | If you select an age under 13, the Families policy applies, with more rules. |
| News apps | No | |
| Data safety | See "Data safety" below | |
| Government apps | No | |
| Financial features | My app doesn't provide any financial features | |
| Health apps | My app does not have any health features | |
| Advertising ID | No | The manifest has no `AD_ID` permission, and the app has no ad or analytics library. |
| Foreground service permissions | See below, if Play Console asks | |

### Content rating

Click Start questionnaire.

1. Email address: your email. IARC sends the rating certificate to it.
2. Category: "All Other App Types". This is the category for utility apps that are not games, social apps or reference apps. If the list has other names, select the category for utility or other apps.
3. Answer No to each question: violence, fear, sexuality, gambling, language, controlled substances, crude humor, user-generated content, user interaction and chat, sharing of location, digital purchases, unrestricted internet access.
4. Click Save, then Submit.

The result is PEGI 3, ESRB Everyone, USK 0, and the lowest rating in the other systems.

### Data safety

1. Data collection and security: "Does your app collect or share any of the required user data types?" Select No.
2. Click Next until Preview, then Submit.

The listing then says "No data collected" and "No data shared with third parties". This agrees with the privacy policy. The app sends key presses and text only to the user's own TV device on the local network or over Bluetooth. The developer and third parties never get this data. If Google asks about it, reply that the data goes from the user's phone to the user's TV device, as a remote control does, and that the developer has no server.

### Foreground service

The widget sends key presses from a short foreground service (`WidgetPressService`, type `shortService`). If Play Console shows the foreground service declaration, give these answers:

| Field | Answer |
|---|---|
| Type | Short service |
| Functionality | Home screen widget key press |
| Description | `The home screen widget sends the pressed remote key (for example OK or Volume up) to the user's TV box. A short foreground service sends the key, because Android blocks network access of an app in the background. The service stops 8 seconds after the last press.` |
| Effect if the system stops it | `The key press from the widget does not reach the TV box. The user must open the app to send the key.` |
| Video | Optional. A 30-second screen recording of a widget press that changes the TV. |

## 5. Upload the app bundle

Open Test and release, then Setup, then App signing. Keep the default: Google Play signs the app (Play App Signing), and you upload with your upload key. The Release workflow uses that upload key.

An app that Google Play signs has a different signature from the release APK that you sign. Thus a phone cannot update a release APK from GitHub to the Google Play version, or the other way around. The user must uninstall one first. Each build kind updates only the same kind.

## 6. Closed test (new personal accounts)

1. Open Test and release, then Testing, then Closed testing. Click Create track, or use the Alpha track.
2. Countries or regions: select the countries of your testers.
3. Testers: make an email list with at least 12 Google accounts. Save.
4. Click Create release. Upload `app-release.aab`.
5. Release name: `1.0.0 (version code)`. Play Console fills it in from the bundle.
6. Release notes: see below.
7. Click Next, then Save and publish. Google reviews the test release, usually in a few days.
8. Send the opt-in link to the testers. Each tester opens it, accepts, and installs the app from Google Play.
9. Ask the testers to use the app during the 14 days. Google asks how you tested the app when you apply for production access.
10. After 14 days with at least 12 opted-in testers, open the Dashboard and click Apply for production. Answer the questions about the test.

If your account does not need the closed test, you can skip to step 7. Google still recommends an internal test (up to 100 testers, no review wait) to make sure that the bundle installs.

## 7. Production release

1. Open Test and release, then Production, then Countries / regions. Click Add countries / regions and select all of them.
2. Click Create new release. Upload `app-release.aab`, or click Add from library to use the bundle of the closed test.
3. Release notes (500 characters for each language):

```
<en-US>
First release.
</en-US>
<uk>
Перший випуск.
</uk>
```

4. Click Next. Read the warnings. Fix any errors.
5. Click Save, then Send changes for review (Publishing overview).
6. The review takes from a few hours to a few days, longer for a new app. You get an email when it is done.

To choose the day the app goes live, turn on Managed publishing in Publishing overview before you send the changes. Then click Publish after Google approves them.

## Text for later updates

Release notes (500) for the next version:

```
<en-US>
• <the most important change>
• <a fix that users asked for>
</en-US>
<uk>
• <найважливіша зміна>
• <виправлення, про яке просили користувачі>
</uk>
```

## Sources

- [Target API level requirements](https://developer.android.com/google/play/requirements/target-sdk)
- [Target API level requirements, Play Console Help](https://support.google.com/googleplay/android-developer/answer/11926878)
- [Foreground service requirements, Play Console Help](https://support.google.com/googleplay/android-developer/answer/13392821)
- [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Store listing graphic assets, Play Console Help](https://support.google.com/googleplay/android-developer/answer/9866151)
- [Device and Network Abuse policy](https://support.google.com/googleplay/android-developer/answer/9888379)
