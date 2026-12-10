# Stash

An Android app for the links you save and then forget.

You share a post or video from Instagram, YouTube, TikTok, X, Reddit,
Pinterest, Facebook, Threads or Vimeo to **Stash**. It saves the link, gives it
a category, and later reminds you about the saves you never opened.

Stash does not log in to any of these sites and does not scrape them. Links come
in only through the Android share sheet. Everything stays on the phone in a
local database. No account, no analytics, no server of ours.

Kotlin, Jetpack Compose, Material 3, dark theme. One activity, one ViewModel.

## Download

Debug APK: [Releases](https://github.com/falsecloud/stash/releases/latest), or
the [download page](https://stash-download-dv68gy.freebuff.site).

Open the APK on the phone, allow installs from the browser when Android asks,
and tap install. Android 8.0 (API 26) or newer.

## What it does

- **Save from the share sheet.** Share a link from any app and pick Stash.
  The link saves, a short toast confirms it, and the share screen closes so you
  land back in the app you came from.
- **Home list.** Saves show as compact rows with a thumbnail, a category pill,
  the caption, the site and the age. Filter with the category chips.
- **Resurface.** A small strip at the top holds the three oldest saves you never
  opened. Tap one to open the post.
- **Actions.** Tap a row to open the link in the app for that site, or in the
  browser when the app is not installed. Tap the pill to change the category.
  The `⋮` menu marks a save done or deletes it.
- **Reminders.** WorkManager posts "3 saves you forgot about" at the time and
  frequency you pick. Tapping the notification opens the Resurface strip.

## Supported sites

| Site | Caption and thumbnail |
| --- | --- |
| Instagram, YouTube, TikTok, Reddit, Pinterest, Vimeo | yes, from the site's public oEmbed |
| X, Threads, Facebook | no, the shared text stays as the caption |
| anything else | no, the link still saves and opens |

Stash reads the site from the link, not from the share sheet, so it works with
web links too (`youtube.com`, `m.youtube.com`, `youtu.be`, short TikTok links,
`redd.it`, `pin.it` and so on).

## Build

You need JDK 17 and the Android SDK with platform 34 and build-tools 34.0.0.
Android Studio installs both. On a bare machine, set `ANDROID_HOME` first.

```bash
./gradlew assembleDebug
```

The APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

Install it with a cable:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or copy the APK to the phone, tap it, and allow installs from that app.

Versions pinned in this repo: Android Gradle plugin 8.5.2, Kotlin 1.9.24,
Compose BOM 2024.06.00, Room 2.6.1, WorkManager 2.9.0, OkHttp 4.12.0,
Coil 2.6.0.

## How it works

A share creates the row straight away with the bare link and a keyword
category, so saving never waits on the network. Caption, thumbnail and the
optional AI category are filled in afterwards on an app-wide coroutine scope,
which outlives the activity that the share flow closes.

```
app/src/main/java/com/example/stash/
  MainActivity.kt        share sheet entry, link extraction, toast, finish()
  StashApp.kt            database, settings, repository, app-wide scope
  data/Save.kt           Room entity: id, url, caption, thumbnailUrl, category,
                         status (NEW / SEEN / DONE), createdAt, lastRemindedAt
  data/SaveDao.kt        queries, including resurface and oldest unopened
  data/StashDatabase.kt  database v1 plus the enum converter
  data/Categorizer.kt    categorize(caption, url) with keyword rules
  data/SaveRepository.kt save, dedupe, enrich from oEmbed, optional AI
  data/Settings.kt       reminder time and days, worker URL, AI switch
  net/OEmbed.kt          caption and thumbnail lookup per site
  net/AiCategorizer.kt   calls the optional worker
  ui/                    Home, Settings, theme, ViewModel
  reminder/              WorkManager worker, channel, scheduling
  util/Links.kt          extractUrl, openLink
  util/Platforms.kt      the sites Stash knows: hosts, labels, app packages
worker/                  Cloudflare Worker for the optional AI category
download-site/           the small static page that serves the APK
```

Categories: `recipes`, `fitness`, `travel`, `fashion`, `tech`, `memes`,
`ideas`, `other`. Ties fall back to `other`.

## Captions and thumbnails

`OEmbed` asks the site's public oEmbed endpoint for the caption and thumbnail
right after a save: `instagram.com/api/v1/oembed/` (unofficial),
`youtube.com/oembed`, `tiktok.com/oembed`, `reddit.com/oembed`,
`pinterest.com/oembed.json` and `vimeo.com/api/oembed.json`. No key is used.
These endpoints can fail, rate limit or change. When they do, the save keeps the
shared text and nothing breaks.

## Optional AI categories

This part needs your own Cloudflare account and your own Anthropic API key. The
key lives only in the Worker. No key is in the app.

```bash
cd worker
npm install
npx wrangler login
npx wrangler secret put ANTHROPIC_API_KEY
npx wrangler deploy
```

`wrangler` prints a URL like `https://stash-categorize.you.workers.dev`. Paste
it in **Settings → AI categories** and turn the switch on. If the call fails,
the keyword rules win.

The model is set in `worker/wrangler.toml` and defaults to `claude-haiku-5-5`.
Change it there, or leave it.

## Reminders

Settings has the time, and Off / Daily / Every 3 days / Weekly. The worker picks
up to three saves with status `NEW` that are older than three days and posts one
notification. Android may delay a periodic job to save battery, so the time is
approximate. Android 13+ asks for notification permission on first launch.

## Limits

- The oEmbed endpoint is unofficial and may stop working.
- Reminders are best effort, not exact.
- One phone, one user. There is no sync and no backup.
- X, Threads and Facebook have no public oEmbed, so those saves have no
  thumbnail unless the site appears in the shared text.
- Not affiliated with Instagram, YouTube, TikTok, X, Reddit, Pinterest,
  Facebook, Threads or Vimeo.

## Download page

`download-site/` holds the APK page: one HTML file, a tiny Worker that serves
the APK with the right content type, and the manifest used to deploy it. The
APK itself is not committed (see `.gitignore`). To rebuild the page, build the
app, copy the APK to `download-site/assets/stash-debug.apk`, and deploy.
