# Tasarım sistemi: Sıcak Ajanda

Uygulama, giriş ekranı ve açılış sayfası bu rehbere uyar. Kararlar 2026-11-29'da kullanıcıyla verildi. Bu sistem önceki "Gün Döngüsü" ve neon mor temanın yerini alır.

**Fikir:** premium bir kâğıt ajandanın dijital hali. Krem kâğıt, koyu mürekkep, serif başlık.
**Katmanlar:** açılış sayfasında saate göre sabahtan geceye değişen gün sahnesi; uygulamada ölçülü ödül anları (mürekkep damgası, seri alevi, "+10", haftalık özet). Finans ekranları sade kalır.
**Tema:** açık (kâğıt) ve koyu ("gece defteri") birlikte; ilk açılışta cihaz ayarı izlenir.
**İllüstrasyon:** özgün illüstrasyonları bir illüstratör çizecek. O gelene kadar kodla çizilmiş yer tutucular var. Çizim listesi: `docs/ILLUSTRASYON.md`.

Önizleme: https://claude.ai/artifact/92b1cW8M4v5A44wxQUpeVq

## Kurulum

`web/src/main.jsx` içinde `styles.css`'ten sonra `import './design/tokens.css'` (eklendi).

## Renkler

| Rol | Açık | Koyu | Değişken |
|---|---|---|---|
| Zemin (kâğıt) | `#f8f4ec` | `#1d1916` | `--bg` |
| Kart (sayfa) | `#fffdf8` | `#26211d` | `--surface` |
| Yazı (mürekkep) | `#2b2420` | `#f1e9dc` | `--text` |
| Ana vurgu (kiremit) | `#c2502f` | `#c2502f` | `--accent` |
| Alışkanlık (adaçayı) | `#5f7f5a` | `#9cbf93` | `--sage`, `--accent-2`, `--leaf` |
| Finans rakamları (lacivert) | `#1f2e4a` | `#a9bde0` | `--navy` |
| Bağlantı yazısı | `#2f4a7a` | `#a9bde0` | `--info` |

- Kiremit düğme üstünde yazı her zaman `--on-accent` (krem). Kontrast 4.7:1.
- Kiremidi küçük metin rengi olarak koyu zeminde kullanma; metin vurgusu için `--info`.
- Parlama (glow) ve gradyanlı yazı yok.

## Yazı

- Başlık: **Fraunces** (600). Metin: **DM Sans**. İkisi de Türkçe karakterleri destekliyor; Google Fonts'tan yüklenir.
- Rakamlar hizalı: `font-variant-numeric: tabular-nums`.

## Yüzeyler

- `.paper`: nokta desenli kâğıt. Giriş kartı, açılış sayfası, haftalık özet ve öne çıkan kartlarda kullanılır. **Finans ve yoğun listelerde kullanılmaz.**
- `.ink-underline`: el çizimi alt çizgi, başlıkta tek kelime öbeği için.
- Kartlar sıcak tonlu hafif gölge alır (`--shadow`).

## Hareket

Açılışta yumuşak yükselme, manzarada renk geçişi, gece yıldızlar, bitki salınımı, damga basma, alev titremesi, haftalık özette bir kez konfeti. `prefers-reduced-motion` açıksa hepsi durur.

Gün dilimleri: sabah 06–11, öğle 11–17, akşam 17–20, gece 20–06 (yerel saat).

## Bileşenler (`web/src/design/`)

```jsx
<AuthLayout>…form…</AuthLayout>                 // giriş: manzara + kâğıt kart
<HeroBanner name subtitle summary actions />    // Bugün üst bandı
<Landscape hour className>…</Landscape>         // saate göre manzara (yer tutucu)
<HabitPlant streak={n} />                       // 0 tohum, 1–2 filiz, 3–13 yapraklı, 14+ çiçek

import { InkStamp, StreakFlame, RewardToast, WeekSummary } from './design/Rewards.jsx'
<InkStamp done={h.doneOnDate} onToggle={(v) => …} label="Okuma" />
<StreakFlame days={h.currentStreak} />
<RewardToast trigger={sayac}>+10</RewardToast>  // trigger değişince bir kez görünür
<WeekSummary daysDone={6} action={…}>17 görev tamamlandı…</WeekSummary>
```

Ödül bileşenleri hazır ama henüz Bugün ve Alışkanlıklar sayfalarına bağlanmadı.

## Açılış sayfası

`web/src/pages/Landing.jsx`, şimdilik `#welcome` adresinde. Yapı: gün sahneli ilk ekran ve örnek Bugün kartı, bölüm listesi (`MODULES` dizisi; yeni özellik = yeni satır), hesap açmadan alışkanlık denemesi, sade finans bölümü, sık sorulanlar, kapanış.

Henüz karar verilmediği için sayfada **fiyat, deneme süresi ve yasal metin bağlantıları yok.** "Ücretsiz dene" şimdilik giriş ekranını açar.

## Logo

Kiremit zemin, krem ajanda, mürekkep halkalar, adaçayı ayraç. `assets/logo/logo.svg`, web favicon ve apple-touch-icon güncellendi. **Masaüstü uygulaması** (Dock ikonu, `AppIcon.icns`, `app.css`) hâlâ eski görünümde.
