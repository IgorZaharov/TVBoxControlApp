# App Store release guide

This guide tells you how to fill every field in App Store Connect for the first release of Tiny TVBox Remote Control (iOS 1.0). Do the steps in order. Each text field has the text to paste and its character limit. The English (U.S.) text is first, then the Ukrainian text, because the app has these two languages.

The store images are in this folder:

| Folder | What it contains |
|---|---|
| `screenshots/en`, `screenshots/uk` | Seven iPhone 6.9" screenshots, 1320 × 2868 px, PNG without alpha |
| `creative/en`, `creative/uk` | Product page header (3840 × 1646 px) and search results artwork (3840 × 2560 px) |
| `preview/en`, `preview/uk` | A preview of the app in App Store search. It is for you only. Do not upload it. |
| `icon-1024.png` | The App Store icon. Xcode puts it in the build, so you do not upload it. |

To change a text or a screen, edit `tools/store_art/store_art.html`, then run this command in the repository folder:

```powershell
python tools/store_art/build_store_art.py
```

## 0. Fix these items before you start

These items stop the upload or the review. Fix them first.

1. Make sure that the build has the privacy manifests. The app uses `UserDefaults`, which Apple calls a "required reason API". If the build has no `PrivacyInfo.xcprivacy` file that gives the reason, App Store Connect refuses the build (error ITMS-91053). The manifests are `ios/Resources/PrivacyInfo.xcprivacy` (app) and `ios/Widget/PrivacyInfo.xcprivacy` (widget), and `ios/project.yml` adds them to the bundles. If you use a new required reason API in the code, add it to both files.
2. The privacy policy and the terms of use are public: https://igorzaharov.github.io/TVBoxControlApp/privacy/ and https://igorzaharov.github.io/TVBoxControlApp/terms/. The Pages workflow (`.github/workflows/pages.yml`) publishes them from `legal/` each time they change on `main`.
3. The support page is public: https://igorzaharov.github.io/TVBoxControlApp/. It has the contact email (igor.zakharov.dev@gmail.com) and answers to common questions. Its source is `site/index.md`.
4. Test the iOS app on a real TV box. The README says that no app was tested on a box yet. The reviewer can reject an app that does not work as the description says.
5. Make sure that the screenshots show the real app. The phone screens in the screenshots are drawn from `docs/UI_SPEC.md`. Apple rejects screenshots that do not show the app as it is (guideline 2.3.3). Compare each screenshot with the app on an iPhone. If a screen is different, take a screenshot on the iPhone, save it as `tools/store_art/real/<en or uk>/<name>.png`, and run the build script again. The real screenshot then replaces the drawn screen inside the phone frame. The names are `remote`, `pairing`, `keyboard`, `mouse`, `controller`, and `widgets`.
6. Record a short demo video (1 to 3 minutes) on a real TV box. Upload it as an unlisted video and keep the link for step 5 (App Review Information). The reviewer does not have a TV box, so without the video the review takes longer or fails.
7. Upload a build. The Release workflow (`.github/workflows/release.yml`) signs the app and sends it to TestFlight. See `docs/RELEASE_SIGNING.md`.

## 1. Create the app record

Open [App Store Connect](https://appstoreconnect.apple.com), then Apps, then the + button, then New App.

| Field | Value | Note |
|---|---|---|
| Platforms | iOS | |
| Name | `Tiny TVBox Remote Control` | 25 of 30 characters. The name must be unique on the App Store. If it is taken, try `TVBox Remote Control: Tiny`. |
| Primary Language | English (U.S.) | |
| Bundle ID | `com.tvboxremote.ios` | Register it first in Certificates, Identifiers & Profiles (see `docs/RELEASE_SIGNING.md`). |
| SKU | `TVBOXREMOTE-IOS` | Your own ID. Customers do not see it. You cannot change it later. |
| User Access | Full Access | |

## 2. App Information

Open the app, then General, then App Information.

### Localizable information

Do the English (U.S.) fields first. Then select Ukrainian in the language menu at the top right, add it, and fill the same fields in Ukrainian.

| Field | English (U.S.) | Ukrainian |
|---|---|---|
| Name (30) | `Tiny TVBox Remote Control` | `Tiny TVBox Remote Control` |
| Subtitle (30) | `TV box remote, keyboard, mouse` (30) | `Пульт, клавіатура, миша для ТВ` (30) |

Keep the name the same in both languages. The brand name stays in English (see `docs/UI_SPEC.md`).

### General information

| Field | Value | Note |
|---|---|---|
| Bundle ID | `com.tvboxremote.ios` | Already set |
| Primary Language | English (U.S.) | |
| Category, Primary | Utilities | Remote control apps are in Utilities. |
| Category, Secondary | Entertainment | Optional |
| Content Rights | "No, it does not contain, show, or access third-party content" | The app shows only its own content. |
| License Agreement | Apple's Standard License Agreement | You can use `legal/TERMS_OF_USE.md` as a custom license later. |

### Age Rating

Click Set Up Age Rating (or Edit). Give these answers. The result is 4+.

| Section | Answer |
|---|---|
| Features: parental controls, age assurance | No |
| Mature or suggestive themes, violence, profanity, horror, alcohol, tobacco, drugs, sexual content, nudity | None for every item |
| Medical or wellness topics | No |
| Simulated gambling, contests, loot boxes | No / None |
| Unrestricted web access | No |
| User-generated content, messaging or chat, social media functions | No |
| Advertising | No |
| Shared location (new content descriptor) | No |

Apple changes this questionnaire often. If a new question appears, the true answer for this app is "No" or "None". The app has no web view, no chat, no ads, and no accounts.

## 3. Pricing and Availability

Open Monetization (or Pricing and Availability).

| Field | Value | Note |
|---|---|---|
| Price | Free (USD 0.00) | |
| Availability | All countries or regions, except China mainland | China mainland needs an ICP filing number. If you do not have one, remove China mainland. |
| iPhone and iPad Apps on Apple Silicon Macs | Off | A Mac has no gyroscope, and the app is made for a phone in the hand. |
| Apple Vision Pro | Off | The same reason |
| Pre-order | Off | |

For the European Union, Apple asks for your trader status under the Digital Services Act (Business, then Digital Services Act). If you do not declare it, the app is not available in EU countries. If you are a trader, Apple shows your address, phone, and email on the product page.

## 4. App Privacy

Open App Privacy.

| Field | Value |
|---|---|
| Privacy Policy URL | `https://igorzaharov.github.io/TVBoxControlApp/privacy/` |
| Privacy Choices URL | Leave it empty |
| Data collection | Click Get Started, then select "No, we do not collect data from this app". Publish. |

The product page then shows "Data Not Collected". This is true for this app: it has no analytics, no crash reporting, no ads, and no server (see the privacy policy).

### Accessibility (optional)

App Store Connect can show accessibility features on the product page. Declare only the features that you tested on an iPhone. From `docs/UI_SPEC.md`, these are likely: Dark Interface, Sufficient Contrast, Reduced Motion. Declare VoiceOver and Larger Text only after you test them.

## 5. The version page (iOS App 1.0)

Open Distribution, then iOS App, then 1.0 Prepare for Submission. Fill each section for English (U.S.), then for Ukrainian.

### Previews and Screenshots

1. Select iPhone, then the 6.9" Display tab.
2. Drag the seven files from `screenshots/en` into the box, in this order. App Store search shows the first three, so the order is important.
3. Select Ukrainian in the language menu and upload the files from `screenshots/uk`.

| # | File | Message |
|---|---|---|
| 1 | `01-remote.png` | The remote for your TV box |
| 2 | `02-pairing.png` | Pair once with a code |
| 3 | `03-keyboard.png` | Type on the TV from your phone |
| 4 | `04-gyro-mouse.png` | Point and click with the gyro mouse |
| 5 | `05-controller.png` | Play with a game controller |
| 6 | `06-widgets.png` | A remote on your Home Screen |
| 7 | `07-themes.png` | Make it yours |

You do not need other iPhone sizes. App Store Connect scales the 6.9" screenshots to the smaller displays. You do not need iPad screenshots, because the app is for iPhone only (`TARGETED_DEVICE_FAMILY: "1"`).

App Previews (video) are optional. You can add one later.

### Promotional Text (170)

You can change this text at any time without a new review.

English:

```
Control your TV box from your iPhone: D-pad, volume, keyboard, gyro mouse, game controller and Home Screen widgets. No ads, no account, no data collection.
```

Ukrainian:

```
Керуйте ТВ-приставкою з iPhone: хрестовина, гучність, клавіатура, гіромиша, геймпад і віджети. Без реклами, без акаунта, без збору даних.
```

### Description (4000)

English:

```
Tiny TVBox Remote Control turns your iPhone into a remote control for Android TV and Google TV devices. It connects over your Wi-Fi network. There is no account to create and there are no ads.

REMOTE
• Large D-pad with OK, Back, Home and Menu keys
• Power button that shows if the TV is on or off
• Volume up, volume down and mute
• Media keys: play/pause, rewind, fast forward, previous, next, channel up and down, input, guide, search, all apps and settings

KEYBOARD
• Type on the TV with the iPhone keyboard
• Search, type Wi-Fi passwords and sign in to apps much faster
• Text in any language

GYRO MOUSE
• Move the iPhone to move a cursor on the TV, or use the touch pad
• Tap to click, drag with two fingers to scroll
• Needs the free TVBox Remote Receiver app on the TV box. The app shows you how to install it.

GAME CONTROLLER
• Turn the phone sideways for a full gamepad: D-pad, two sticks, A B X Y, L1 L2 R1 R2, Select and Start
• Move and resize each control in the layout editor

HOME SCREEN WIDGETS
• Medium and large widgets with D-pad, Power, Back and Home
• A press goes to the TV box without opening the app

MAKE IT YOURS
• Dark, light or system theme
• Blue, green, orange, red or rainbow accent
• Gradient, leather or satin background
• Haptics, press sound and keep screen on

EASY PAIRING
The app finds the TV devices on your Wi-Fi. Pair once with the code that the TV shows. The connection is encrypted.

PRIVACY
The app does not collect any data. It talks only to the TV devices on your local network.

REQUIREMENTS
• An Android TV or Google TV device: a TV box, a streaming stick or a TV
• The iPhone and the TV device on the same Wi-Fi network
• iOS 16 or later. Widgets need iOS 17 or later.

Android TV and Google TV are trademarks of Google LLC. This app is not made, endorsed or sponsored by Google.
```

Ukrainian:

```
Tiny TVBox Remote Control перетворює iPhone на пульт для пристроїв Android TV і Google TV. Застосунок працює через вашу мережу Wi-Fi. Не потрібно створювати акаунт, і немає реклами.

ПУЛЬТ
• Велика хрестовина з кнопками OK, «Назад», «Додому» і «Меню»
• Кнопка живлення показує, увімкнений телевізор чи ні
• Гучніше, тихіше і вимкнення звуку
• Медіаклавіші: відтворення і пауза, перемотування назад і вперед, попередній і наступний, канали, вхід, гід, пошук, усі застосунки і налаштування

КЛАВІАТУРА
• Вводьте текст на телевізорі з клавіатури iPhone
• Пошук, паролі Wi-Fi і вхід у застосунки набагато швидше
• Текст будь-якою мовою

ГІРОМИША
• Рухайте iPhone, щоб рухати курсор на телевізорі, або користуйтеся сенсорною панеллю
• Торкніться, щоб натиснути, проведіть двома пальцями, щоб прокрутити
• Потрібен безкоштовний застосунок TVBox Remote Receiver на приставці. Застосунок покаже, як його встановити.

ГЕЙМПАД
• Поверніть телефон, щоб отримати повний геймпад: хрестовина, два стіки, A B X Y, L1 L2 R1 R2, Select і Start
• Переміщуйте кнопки і змінюйте їх розмір у редакторі розкладки

ВІДЖЕТИ НА ЕКРАНІ «ДОДОМУ»
• Середній і великий віджети з хрестовиною, живленням, «Назад» і «Додому»
• Натискання йде на приставку без відкриття застосунку

НАЛАШТУЙТЕ ПІД СЕБЕ
• Темна, світла або системна тема
• Синій, зелений, помаранчевий, червоний або райдужний акцент
• Фон: градієнт, шкіра або сатин
• Вібровідгук, звук натискання і екран без вимкнення

ПРОСТЕ ПІДКЛЮЧЕННЯ
Застосунок знаходить телевізори і приставки у вашій мережі Wi-Fi. Підключіть один раз за кодом, який показує телевізор. З’єднання зашифроване.

КОНФІДЕНЦІЙНІСТЬ
Застосунок не збирає жодних даних. Він зв’язується лише з телевізорами у вашій локальній мережі.

ВИМОГИ
• Пристрій Android TV або Google TV: приставка, стрімінговий стік або телевізор
• iPhone і телевізор в одній мережі Wi-Fi
• iOS 16 або новіша. Віджетам потрібна iOS 17 або новіша.

Android TV і Google TV — торговельні марки Google LLC. Цей застосунок не створений, не схвалений і не спонсорований Google.
```

### Keywords (100)

Separate the words with commas and no spaces. Do not repeat words from the name or the subtitle (tiny, tvbox, remote, control, tv, box, keyboard, mouse), because Apple already uses them for search.

English:

```
smart,set-top,streaming,stick,gamepad,controller,gyro,air,widget,media,typing,volume,player
```

Ukrainian:

```
приставка,телевізор,смарт,геймпад,джойстик,гіроскоп,аеромиша,віджет,медіа,гучність,стрімінг
```

Apple guideline 2.3.7 does not allow trademarked terms in metadata only to get search traffic. The English list has no brand names. "android tv" and "google tv" are the words that people search for most. The description says that the app works with them, and App Store search also reads the description of some apps. If you add `android,google` to the English keywords, the reviewer can ask you to remove them. The Ukrainian list has no brand names either. It does not repeat "пульт", because the Ukrainian subtitle has it.

### Support URL, Marketing URL

| Field | Value |
|---|---|
| Support URL | `https://igorzaharov.github.io/TVBoxControlApp/` |
| Marketing URL | Optional. Leave it empty, or use the same page. |

### Version and Copyright

| Field | Value |
|---|---|
| Version | `1.0.0` (the same as `MARKETING_VERSION` in `ios/project.yml`) |
| Copyright | `2026 Igor Zakharov` |
| Routing App Coverage File | Not needed |

### Build

Click Add Build and select the build that the Release workflow uploaded. App Store Connect does not ask about encryption, because `Info.plist` has `ITSAppUsesNonExemptEncryption = false`. This is correct: the app uses only the encryption of iOS (TLS, CryptoKit, Security).

### Game Center

Off.

### App Review Information

| Field | Value |
|---|---|
| Sign-In Required | Off. The app has no accounts. |
| Contact: First Name, Last Name, Phone, Email | Yours. Apple uses them only to reach you during the review. |
| Notes | The text below. Put your video link in it. |
| Attachment | Optional. You can attach the demo video file here instead of a link. |

Notes:

```
This app is a remote control for Android TV and Google TV devices on the local Wi-Fi network. It needs such a device to show its functions.

Demo video on a real TV box: <VIDEO LINK>
The video shows pairing, the remote keys, the keyboard, the gyro mouse, the game controller and the Home Screen widget.

To test with a device:
1. Connect the iPhone and an Android TV or Google TV device (for example a Chromecast with Google TV) to the same Wi-Fi network.
2. Open the app and allow Local Network access.
3. Tap the name at the top, select the TV device, and type the 6-character code that the TV shows.
Without a TV device, a press on a key opens the Devices screen, because there is nothing to send the key to.

Permissions:
- Local Network: to find and control the TV device.
- Motion: only for the gyro mouse.

The gyro mouse needs a separate companion app on the TV box (TVBox Remote Receiver, an Android TV app). The iPhone app only shows its download link and helps the TV box download it. Nothing is downloaded or run on the iPhone.

No sign-in, no in-app purchases, no ads, no data collection.
```

### Version Release

Select "Manually release this version". After Apple approves the app, you choose the day it goes live.

## 6. Creative assets: header banner and search banner

Apple calls these assets "Product page header" and "Search results". The files are in `creative/en` and `creative/uk`.

| Asset | File | Size | Safe area (centered) |
|---|---|---|---|
| Product page header (21:9) | `product-page-header-3840x1646.png` | 3840 × 1646 px | 1646 × 661 px |
| Search results (3:2) | `search-results-3840x2560.png` | 3840 × 2560 px | 2168 × 1030 px |

The text and the feature icons are inside the safe area. Apple crops everything outside the safe area on small screens, so the phones at the sides show only on large screens.

Apple added these assets recently, and the App Store Connect menu for them can be different in your account. Look for a creative assets section in the App Store tab of the app (Apple's help page is "Manage your App Store assets"). If your account does not show the section, Apple has not opened it to your app yet. Keep the files for later. The search results artwork is not a replacement for screenshots 1 to 3: App Store search shows the screenshots when there is no artwork.

## 7. Submit

1. Make sure that each section has no red warning: App Information, Pricing and Availability, App Privacy, and the 1.0 version page in both languages.
2. On the 1.0 page, click Add for Review, then Submit for Review.
3. The review usually takes one to three days. If Apple asks a question, the message is in App Review, and you get an email.

## Text for later updates

What's New (4000) is not shown for version 1.0. For the next version, use this pattern:

```
• <the most important change>
• <a fix that users asked for>
Thank you for your feedback. Write to us from the Help screen.
```

## Sources

- [Screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/screenshot-specifications)
- [Creative assets specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/creative-assets-specifications)
- [Updated age ratings in App Store Connect](https://developer.apple.com/news/?id=ks775ehf)
- [App Store Review Guidelines](https://developer.apple.com/app-store/review/guidelines/)
- [Privacy manifest files](https://developer.apple.com/documentation/bundleresources/privacy-manifest-files)
