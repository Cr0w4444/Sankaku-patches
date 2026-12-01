# 👋🧩 Sankaku Patches

Morphe patches for the Sankaku app (`com.sankakucomplex.channel.black`), written for version 4.29. More patches can be added over time.

## ❓ About

The first patch, **Enable video cache**, turns on the video player's built-in disk cache. The app never enables it, so videos download again on every play. Cached videos stay in the app's private cache folder.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Cr0w4444/sankaku-cache-patches

<a href="https://morphe.software/add-source?github=Cr0w4444/sankaku-cache-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0-dev.1](https://github.com/Cr0w4444/sankaku-cache-patches/releases/tag/v1.0.0-dev.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Sankaku**](PATCHES.md#sankaku-comsankakucomplexchannelblack) | 1 | `4.29` | [`com.sankakucomplex.channel.black`](https://play.google.com/store/apps/details?id=com.sankakucomplex.channel.black) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Sankaku Patches are licensed under the [GNU General Public License v3.0](LICENSE)
