# Tasarım sistemi: Gün Döngüsü

Giriş ve anasayfa ekranları bu rehbere uyar. Kararlar 2026-11-29'da kullanıcıyla verildi ve eski koyu/neon mor temanın yerini alır.

**Seçimler:** tepeler manzarası, anasayfada üst bant, tam ekran manzara üstünde cam giriş kartı, yeni renkli ajanda logosu, alışkanlıklarda büyüyen bitkiler. Açık ve koyu tema birlikte; ilk açılışta cihaz ayarı izlenir. Animasyon dengeli.

Maketler: https://claude.ai/artifact/6TpCams8gDMgww93aViM69

## Kurulum

`web/src/main.jsx` içinde, `styles.css`'ten **sonra**:

```js
import './design/tokens.css'
```

Bu satır tüm uygulamanın renklerini ve yazı tiplerini değiştirir; anasayfa işiyle eklendi. Aşağıdaki bileşenler bu dosya yüklü varsayar.

## Karşılama sayfası

`web/src/pages/Landing.jsx`, giriş yapmamış ziyaretçi içindir ve şimdilik yalnızca `#welcome` adresinde görünür. Giriş bağlanırken `App.jsx` içinde oturum yoksa `<Landing onLogin={…}/>` gösterilir; `onLogin` giriş ekranını açar. Üst bölümü manzarayı kullanır.

## Kurallar

| Rol | Açık | Koyu | Değişken |
|---|---|---|---|
| Zemin | `#eef3fb` | `#0e1430` | `--bg` |
| Kart | `#ffffff` | `#18204a` | `--surface` |
| Yazı | `#142043` | `#edf0ff` | `--text` |
| Ana vurgu | `#3d5afe` | `#8c9eff` | `--accent` |
| İkinci vurgu (süs, dolgu) | `#ff8a5c` | `#ffa27a` | `--accent-2` |
| Bağlantı yazısı | `#0b7285` | `#66d9e8` | `--info` |

- Başlık Sora, metin DM Sans. Yazı tipleri Google Fonts'tan yüklenir; internet yoksa sistem yazı tipi kullanılır.
- Bileşenlerde sabit renk yerine değişken kullan. Manzara renkleri istisnadır, temaya değil saate bağlıdır.
- `--accent-2` ile açık zeminde yazı yazma.
- Parlama (neon) efekti yok.
- Manzara yalnızca giriş ekranında ve anasayfa bandında. Diğer sayfalar sade kalır.
- Hareket: açılışta yumuşak yükselme, bulut, yıldız, bitki salınımı. `prefers-reduced-motion` açıksa kapanır.

Gün dilimleri: sabah 06–11, öğle 11–17, akşam 17–20, gece 20–06 (yerel saat).

## Bileşenler (`web/src/design/`)

```jsx
// Giriş: form ve oturum mantığı children olarak verilir.
<AuthLayout>
  <form onSubmit={…}>
    <label>E-posta<input type="email" /></label>
    <label>Şifre<input type="password" /></label>
    <button className="btn primary">Giriş yap</button>
  </form>
</AuthLayout>

// Anasayfa üst bandı
<HeroBanner name={ad} subtitle={tarih} summary="3 görevden 1 tanesi tamam." actions={…} />

// Alışkanlık bitkisi: 0 tohum, 1–2 filiz, 3–13 yapraklı, 14+ çiçek
<HabitPlant streak={h.currentStreak} />
```

`Landscape`, `AuthLayout` ve `HeroBanner` isteğe bağlı `hour` alır; yalnızca önizleme ve test içindir.

## Logo

`assets/logo/logo.svg`, web favicon ve apple-touch-icon yeni renklerde. **Masaüstü** (Dock ikonu, `AppIcon.icns`, `app.css` teması) henüz eski görünümde.
