# Singular In-Game (Fabric mod)

Lunar tarzı **oyun içi** HUD modu — Minecraft'ın **içinde** çalışır (launcher'dan ayrı bir yazılımdır).

Şu an içerir:
- **FPS** göstergesi
- **Koordinatlar** (XYZ)
- **CPS** (saniyedeki sol tık)
- **Zoom** tuşu (varsayılan **C**)
- **Menü** (varsayılan **Sağ Shift**): oyun içinde açılır — HUD öğelerini aç/kapat, zoom FOV ayarı
- **HUD Editörü**: menüden "HUD Düzenle" → öğeleri **sürükleyip taşı**, konumlar kaydedilir

> ⚠️ **Önemli — bu bir başlangıç iskeletidir.** Kod doğru yazıldı ama derlenip oyun içinde
> test edilmedi (bunun için senin bilgisayarında Java 21 + Gradle + Minecraft gerekiyor).
> Minecraft sürümleri arasında bazı API isimleri (ör. `HudRenderCallback`, `getFov`,
> `getCurrentFps`) değişebilir; derleme hatası alırsan hedef sürümünün karşılıklarını
> https://fabricmc.net/develop adresinden kontrol et.

## En kolay yol: GitHub otomatik derlesin (elle Gradle gerekmez)

Bu projede hazır bir **GitHub Actions** var (`.github/workflows/build.yml`):

1. Bu klasörü GitHub'da `singular-ingame-mod` adıyla yeni bir depoya yükle (launcher'ı yüklediğin hesapla).
2. Her push'ta Action modu otomatik **derler** — derleme hatası varsa Actions sekmesinde kırmızı görünür (sürüm-uyum sorununu böyle yakalarsın).
3. Sürüm çıkarmak için bir **etiket (tag)** at:
   ```
   git tag v0.1.0
   git push origin v0.1.0
   ```
   Action, derlenen `.jar`'ı otomatik bir **Release** olarak yayınlar.
4. Artık Singular Client'ta **Oyun içi modlar → "Singular HUD — KUR"** düğmesi bu jar'ı Fabric profiline tek tıkla indirip kurar. Kimse elle jar kopyalamaz.

> Depo adını `gradle.properties`/`fabric.mod.json` ile aynı tutmana gerek yok; launcher
> deposu `src/core/defaults.ts` içindeki `DEFAULT_INGAME_MOD_REPO` ile eşleşmeli
> (şu an `ahmetcinarsahin7-eng/singular-ingame-mod`).

## Elle derleme (opsiyonel)

1. **Java 21** kurulu olmalı (`java -version`).
2. Bu klasörde Gradle wrapper oluştur (bir kez):
   ```
   gradle wrapper
   ```
   (Sistemde `gradle` yoksa: https://gradle.org/install veya IntelliJ IDEA + Fabric.)
3. Derle:
   ```
   ./gradlew build        # Windows: gradlew.bat build
   ```
4. Çıktı: `build/libs/singular-ingame-0.1.0.jar`

## Test etme

- Geliştirme sırasında oyunu modla başlat:
  ```
  ./gradlew runClient
  ```
- Veya `.jar`'ı bir **Fabric** profilinin `mods` klasörüne at (Fabric API ile birlikte).
  Singular Client'ta: Fabric'li bir profil oluştur → `mods` klasörünü aç → jar'ı kopyala.

## Hedef sürümü değiştirme

`gradle.properties` içindeki `minecraft_version`, `yarn_mappings`, `loader_version`,
`fabric_version` değerlerini https://fabricmc.net/develop adresinden hedef sürümüne göre güncelle.

## Yol haritası (eklenebilecekler)

- Keystrokes göstergesi (tuş kutuları)
- Armor/eşya dayanıklılık HUD'u
- Ping göstergesi
- HUD öğelerini sürükle-bırak (HUD editörü)
- JSON config dosyası + ModMenu ayar ekranı
- Renk/boyut/konum ayarları

MIT lisansı.
