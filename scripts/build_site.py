#!/usr/bin/env python3
"""Generate the static OPlay GitHub Pages site in site/index.html; no runtime dependencies."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SITE = ROOT / 'site'
BASE = 'https://yatinmanjunath8.github.io/OPlay/'
REPO = 'https://github.com/Yatinmanjunath8/OPlay'
RELEASES = f'{REPO}/releases'
VERSION = '0.1.0'

HTML = f'''<!doctype html>
<html lang="en" dir="ltr">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>OPlay · Wireless CarPlay for Ola S1 Pro Gen 1</title>
  <meta name="description" content="Wireless Apple CarPlay for the Ola S1 Pro Gen 1 head unit with a Liquid Glass telemetry bar, live vehicle data, Park-mode controls, and riding safety lock.">
  <meta name="theme-color" content="#080d14">
  <link rel="icon" href="./assets/icon.png">
  <link rel="stylesheet" href="./assets/site.css">
  <script src="./assets/downloads.js" defer></script>
  <link rel="canonical" href="{BASE}">
  <meta property="og:title" content="OPlay — Wireless CarPlay for Ola S1 Pro Gen 1">
  <meta property="og:description" content="Liquid Glass top telemetry bar, live vehicle data, Park-mode Lock & Trunk controls, and clean Wi-Fi Direct teardown.">
  <meta property="og:image" content="{BASE}assets/carplay.png">
  <meta property="og:url" content="{BASE}">
  <meta property="og:type" content="website">
  <style>
    :root {{
      --glass-bg: rgba(20, 30, 44, 0.72);
      --glass-border: rgba(166, 201, 255, 0.16);
      --accent: #a6c9ff;
      --accent-soft: rgba(166, 201, 255, 0.12);
    }}
    body {{
      background: radial-gradient(circle at 20% 0%, #132238 0%, #080d14 55%);
    }}
    .feature-grid {{
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 18px;
      margin: 28px 0 48px;
    }}
    .feature-card {{
      background: var(--glass-bg);
      border: 1px solid var(--glass-border);
      border-radius: 18px;
      padding: 22px;
      backdrop-filter: blur(12px);
    }}
    .feature-card h3 {{
      margin: 0 0 8px;
      font-size: 17px;
      color: #eef3fb;
    }}
    .feature-card p {{
      margin: 0;
      font-size: 14px;
      color: #b9c7da;
    }}
    .tag-row {{
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 14px;
    }}
    .pill {{
      font-size: 12px;
      font-weight: 600;
      padding: 5px 10px;
      border-radius: 999px;
      background: var(--accent-soft);
      border: 1px solid var(--glass-border);
      color: var(--accent);
    }}
  </style>
</head>
<body>
  <main>
    <header>
      <a class="brand" href="./">
        <img src="./assets/icon.png" width="56" height="56" alt="OPlay icon">
        <span>
          <strong>OPlay</strong>
          <small>Wireless CarPlay for Ola S1 Pro Gen 1 · by Yatinmanjunath8</small>
        </span>
      </a>
      <nav class="languages" aria-label="Links">
        <a href="#features">Features</a>
        <a href="#install">Install</a>
        <a href="{RELEASES}">Releases</a>
        <a href="{REPO}">GitHub ↗</a>
      </nav>
    </header>

    <section class="hero">
      <div class="meta">
        <span class="badge">OLA S1 PRO GEN 1 · v<bdi>{VERSION}</bdi></span>
        <span class="downloads" hidden><bdi></bdi> downloads</span>
      </div>
      <h1>Wireless CarPlay.<br>Built for the Ola Dash.</h1>
      <p class="intro">
        OPlay brings wireless Apple CarPlay to the Ola S1 Pro Gen 1 head unit (Android 10, 1280×768)
        with a transparent Liquid Glass top telemetry bar, live CAN/vehicle data, Park-mode controls,
        and automatic riding safety lock.
      </p>
      <div class="actions">
        <a class="button" href="{RELEASES}/latest">Download Latest APK <span aria-hidden="true">↓</span></a>
        <a class="button secondary" href="#install">How to install</a>
      </div>
      <p class="promise">No jailbreak, dongle, or external server required.</p>
      <p class="note">
        Install on the <strong>Ola head unit</strong> (<code>com.yatinmanjunath.display</code>), not on your iPhone.
        Works standalone or alongside <strong>OpenDash</strong> without interfering with dashboard CAN/HHMIS signals.
      </p>
    </section>

    <section class="gallery">
      <h2>On the Scooter</h2>
      <div class="screens">
        <figure>
          <a href="./assets/carplay.png">
            <img src="./assets/carplay.png" width="1280" height="768" loading="lazy" alt="OPlay running wireless Apple CarPlay on the Ola S1 Pro Gen 1 head unit">
          </a>
          <figcaption>Parked mode: Liquid Glass telemetry bar with Park-only Lock &amp; Trunk controls and Homescreen icon.</figcaption>
        </figure>
        <figure>
          <a href="./assets/carplay-drive.png">
            <img src="./assets/carplay-drive.png" width="1280" height="768" loading="lazy" alt="OPlay in Normal drive mode on the Ola S1 Pro Gen 1 head unit">
          </a>
          <figcaption>Drive mode: Lock &amp; Trunk hide automatically outside Park while Speed, Range, Mode, and Battery stay visible.</figcaption>
        </figure>
        <figure>
          <a href="./assets/home.png">
            <img src="./assets/home.png" width="1280" height="768" loading="lazy" alt="OPlay home screen on the Ola S1 Pro Gen 1 head unit">
          </a>
          <figcaption>OPlay wireless CarPlay launcher on the 1280×768 Ola S1 Pro Gen 1 display.</figcaption>
        </figure>
      </div>
    </section>

    <section id="features">
      <span class="eyebrow">WHAT WE ADDED</span>
      <h2>Tailored for the Ola S1 Pro Gen 1</h2>
      <div class="feature-grid">
        <article class="feature-card">
          <h3>Liquid Glass Top Bar &amp; SafeArea</h3>
          <p>Transparent pill-based top overlay (Speed, Range, Mode, Battery, Lock, Trunk) with CarPlay SafeArea insets so Maps and Phone UI sit cleanly underneath.</p>
          <div class="tag-row"><span class="pill">54 dp Overlay</span><span class="pill">Cached Drawables</span></div>
        </article>
        <article class="feature-card">
          <h3>Live Vehicle Data &amp; EV Routing</h3>
          <p>Binds cleanly to <code>VehicleParserService</code> for real-time speed, range, drive mode (including Easy Park), and battery SOC + iAP2 EV status for Apple Maps.</p>
          <div class="tag-row"><span class="pill">Zero HHMIS Hijack</span><span class="pill">iAP2 EV Status</span></div>
        </article>
        <article class="feature-card">
          <h3>Park-Mode Lock &amp; Trunk</h3>
          <p>Lock and Trunk controls appear only when parked and stationary via <code>ICommanderService</code>. Trunk turns red when open and triggers a moving TRUNK alert.</p>
          <div class="tag-row"><span class="pill">Park-Only</span><span class="pill">Safety Alerts</span></div>
        </article>
        <article class="feature-card">
          <h3>Riding Safety &amp; Telltales</h3>
          <p>CarPlay touch locks automatically while moving (<code>speed &gt; 0</code> or <code>motorRpm &gt; 80</code>); Back and Close hide to reveal indicators, HI/LO beam, and Stand/Cruise/Regen/Hold badges.</p>
          <div class="tag-row"><span class="pill">Touch Lock</span><span class="pill">OpenDash Icons</span></div>
        </article>
        <article class="feature-card">
          <h3>Wireless-Only &amp; Clean Teardown</h3>
          <p>Wired USB prompts removed. Closing (✕) or locking immediately returns to HOME, tears down Wi-Fi Direct, and drops audio Bluetooth while keeping Vehicle BLE intact.</p>
          <div class="tag-row"><span class="pill">Wi-Fi Direct</span><span class="pill">BT Cleanup</span></div>
        </article>
        <article class="feature-card">
          <h3>7&quot; Display &amp; Audio Tuning</h3>
          <p><code>115%</code> default CarPlay UI scaling (with <code>130%</code> preset), <code>CarBluetoothAudio</code> enabled by default, auto-reconnect on open, and a generic scooter Homescreen icon.</p>
          <div class="tag-row"><span class="pill">115% UI Scale</span><span class="pill">Auto-Reconnect</span></div>
        </article>
      </div>
    </section>

    <div class="grid">
      <section class="card" id="install">
        <span class="eyebrow">01</span>
        <h2>Install on your scooter</h2>
        <ol>
          <li>While parked, download the latest signed APK from <a href="{RELEASES}">GitHub Releases</a> and install it via OpenDash Apps or ADB/gRPC.</li>
          <li>Open <strong>OPlay</strong> and grant Bluetooth, Wi-Fi/Location, and Microphone permissions.</li>
          <li>Pair your iPhone with the head unit and tap <strong>Connect phone</strong> (or enable auto-reconnect in Settings).</li>
          <li>Approve the CarPlay prompt on your iPhone; OPlay scales the 7&quot; screen to 115% automatically.</li>
        </ol>
        <p class="note">Package ID: <code>com.yatinmanjunath.display</code>. Release builds keep a consistent signing key so updates install cleanly over previous versions.</p>
      </section>

      <section class="card">
        <span class="eyebrow">02</span>
        <h2>Latest Stability Updates</h2>
        <ul>
          <li>Removed single-slot HHMIS beam callback hijacking so <strong>OpenDash</strong> keeps live telemetry and numbers immediately after exiting OPlay.</li>
          <li>Hardened <code>OlaVehicleSource</code> with dead-binder recovery, deduplicated state updates, and zero debug log spam.</li>
          <li>Instant HOME transition on Close (✕) and Lock before async Wi-Fi Direct teardown.</li>
          <li>In-app update checker points directly to <code>Yatinmanjunath8/OPlay</code>.</li>
        </ul>
        <a href="{RELEASES}">View releases &amp; APKs ↗</a>
      </section>
    </div>

    <section class="signing">
      <h2>Credits &amp; Licenses</h2>
      <p>
        Forked from <a href="https://github.com/shihabal3amri/DiPlay">shihabal3amri/DiPlay</a> (GPL-3.0) and
        <a href="https://github.com/shilapi/xcertplay">xcertplay</a> (GPL-3.0). Clean-room
        <code>vehicleparser</code> AIDL interfaces from <a href="https://github.com/abhi245y/ola-dash-sdk">ola-dash-sdk</a>.
        Not affiliated with Apple Inc. or Ola Electric.
      </p>
    </section>

    <footer>
      <nav>
        <a href="{REPO}">Source code</a>
        <a href="{RELEASES}">Releases</a>
        <a href="{REPO}/blob/main/CHANGELOG.md">Changelog</a>
        <a href="{REPO}/issues">Report an issue</a>
      </nav>
      <p>OPlay · Maintained by Yatinmanjunath8 for Ola S1 Pro Gen 1.</p>
    </footer>
  </main>
</body>
</html>
'''

(SITE / 'index.html').write_text(HTML, encoding='utf-8', newline='\n')
print('Generated OPlay site/index.html')
