# 👋🧩 Sankaku Patches

Morphe patches for the Sankaku app (`com.sankakucomplex.channel.black`), written for version 4.29. More patches can be added over time.

## ❓ About

- **Enable video cache**: turns on the video player's built-in disk cache, which the app never enables, so a video you already watched plays from storage instead of downloading again. Cached videos stay in the app's private cache folder.
- **Disable upgrade popup**: stops the "Want unlimited access? Get Sankaku Infinite!" popup.
- **Disable OTA updates**: stops the app from downloading new app code in the background, which would undo the popup patch. Selected automatically with Disable upgrade popup.

Don't combine **Disable upgrade popup** with another patch bundle's patch for the same popup (for example HellveticaStandard's *Disable Infinite Upgrade Popup*). Pick one, or patching fails. The popup and OTA byte signatures come from [HellveticaPatches](https://github.com/HellveticaStandard/HellveticaPatches) by HellveticaStandard (GPL-3.0).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Cr0w4444/Sankaku-patches

<a href="https://morphe.software/add-source?github=Cr0w4444/Sankaku-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0-dev.2](https://github.com/Cr0w4444/Sankaku-patches/releases/tag/v1.0.0-dev.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Sankaku**](PATCHES.md#sankaku-comsankakucomplexchannelblack) | 3 | `4.29` | [`com.sankakucomplex.channel.black`](https://play.google.com/store/apps/details?id=com.sankakucomplex.channel.black) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Sankaku Patches are licensed under the [GNU General Public License v3.0](LICENSE)
