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
  <title>OPlay · Wireless CarPlay for Ola Electric Scooters</title>
  <meta name="description" content="Wireless Apple CarPlay for Ola electric scooters with a Liquid Glass telemetry bar, live vehicle data, Park-mode controls, and riding safety lock.">
  <meta name="theme-color" content="#080d14">
  <link rel="icon" href="./assets/icon.png">
  <link rel="stylesheet" href="./assets/site.css">
  <script src="./assets/downloads.js" defer></script>
  <link rel="canonical" href="{BASE}">
  <meta property="og:title" content="OPlay — Wireless CarPlay for Ola Electric Scooters">
  <meta property="og:description" content="Liquid Glass top telemetry bar, live vehicle data, Park-mode Lock & Trunk controls, and clean Wi-Fi Direct teardown.">
  <meta property="og:image" content="{BASE}assets/carplay.png">
  <meta property="og:url" content="{BASE}">
  <meta property="og:type" content="website">
  <style>
    :root {{
      --glass-bg: rgba(20, 30, 44, 0.72);
      --glass-border: rgba(166, 201, 255, 0.18);
      --accent: #a6c9ff;
      --accent-soft: rgba(166, 201, 255, 0.12);
    }}
    body {{
      background: radial-gradient(circle at 20% 0%, #132238 0%, #080d14 55%);
    }}
    .showcase {{
      margin: 44px 0 56px;
      background: var(--glass-bg);
      border: 1px solid var(--glass-border);
      border-radius: 22px;
      padding: 28px;
      backdrop-filter: blur(12px);
    }}
    .showcase-head {{
      margin-bottom: 20px;
    }}
    .showcase-head h2 {{
      margin: 0 0 6px;
    }}
    .showcase-head p {{
      margin: 0;
      color: #b9c7da;
      font-size: 15px;
    }}
    .annotated-frame {{
      position: relative;
      border-radius: 16px;
      overflow: hidden;
      border: 1px solid #2c3d53;
      background: #0b111a;
    }}
    .annotated-frame img {{
      width: 100%;
      height: auto;
      display: block;
    }}
    .callout-ring {{
      position: absolute;
      border: 2.5px solid #ffd60a;
      border-radius: 999px;
      box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.55), 0 0 18px rgba(255, 214, 10, 0.45);
      pointer-events: none;
    }}
    .callout-ring.blue {{
      border-color: #64b4ff;
      box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.55), 0 0 18px rgba(100, 180, 255, 0.45);
    }}
    .callout-ring.green {{
      border-color: #30d158;
      box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.55), 0 0 18px rgba(48, 209, 88, 0.45);
    }}
    .callout-ring.red {{
      border-color: #ff453a;
      box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.55), 0 0 18px rgba(255, 69, 58, 0.45);
    }}
    .pin {{
      position: absolute;
      width: 24px;
      height: 24px;
      border-radius: 999px;
      background: #ffd60a;
      color: #0b111a;
      font-size: 12px;
      font-weight: 800;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.65);
      transform: translate(-50%, -50%);
      pointer-events: none;
    }}
    .pin.blue {{ background: #64b4ff; }}
    .pin.green {{ background: #30d158; }}
    .pin.red {{ background: #ff453a; color: #fff; }}
    .callout-legend {{
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
      gap: 14px;
      margin-top: 20px;
    }}
    .legend-item {{
      display: flex;
      gap: 12px;
      align-items: flex-start;
      background: rgba(12, 18, 28, 0.72);
      border: 1px solid rgba(166, 201, 255, 0.14);
      border-radius: 14px;
      padding: 14px 16px;
    }}
    .legend-badge {{
      flex-shrink: 0;
      width: 24px;
      height: 24px;
      border-radius: 999px;
      background: #ffd60a;
      color: #0b111a;
      font-size: 12px;
      font-weight: 800;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-top: 2px;
    }}
    .legend-badge.blue {{ background: #64b4ff; }}
    .legend-badge.green {{ background: #30d158; }}
    .legend-badge.red {{ background: #ff453a; color: #fff; }}
    .legend-item strong {{
      display: block;
      font-size: 14px;
      color: #eef3fb;
      margin-bottom: 3px;
    }}
    .legend-item p {{
      margin: 0;
      font-size: 13px;
      color: #b9c7da;
      line-height: 1.45;
    }}
    .feature-grid {{
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
      gap: 18px;
      margin: 24px 0 48px;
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
    @media (max-width: 700px) {{
      .showcase {{ padding: 18px; }}
      .pin {{ width: 20px; height: 20px; font-size: 11px; }}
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
          <small>Wireless CarPlay for Ola Electric Scooters · by Yatinmanjunath8</small>
        </span>
      </a>
      <nav class="languages" aria-label="Links">
        <a href="#showcase">Features</a>
        <a href="#safety">Safety</a>
        <a href="#install">Install</a>
        <a href="{RELEASES}">Releases</a>
        <a href="{REPO}">GitHub ↗</a>
      </nav>
    </header>

    <section class="hero">
      <div class="meta">
        <span class="badge">OLA ELECTRIC SCOOTERS · v<bdi>{VERSION}</bdi></span>
        <span class="downloads" hidden><bdi></bdi> downloads</span>
      </div>
      <h1>Wireless CarPlay.<br>Built for the Ola Dash.</h1>
      <p class="intro">
        OPlay brings wireless Apple CarPlay to Ola electric scooter head units (Android 10, 1280×768)
        with a transparent Liquid Glass top telemetry bar, live CAN/vehicle data, Park-mode controls,
        and automatic riding safety lock.
      </p>
      <div class="actions">
        <a class="button" href="{RELEASES}/latest">Download Latest APK <span aria-hidden="true">↓</span></a>
        <a class="button secondary" href="#showcase">Explore Features</a>
      </div>
      <p class="promise">No jailbreak, dongle, or external server required.</p>
      <p class="note">
        Install on the <strong>Ola head unit</strong> (<code>com.yatinmanjunath.display</code>), not on your iPhone.
        Keeps dashboard CAN/HHMIS signals untouched on exit.
      </p>
    </section>

    <section class="showcase" id="showcase">
      <div class="showcase-head">
        <span class="eyebrow">01 · PARKED &amp; TELEMETRY BAR</span>
        <h2>Liquid Glass Overlay &amp; Park Controls</h2>
        <p>CarPlay wallpaper extends cleanly behind the 54 dp floating bar while CarPlay SafeArea keeps Maps and Phone controls unobstructed underneath.</p>
      </div>
      <div class="annotated-frame">
        <img src="./assets/carplay.png" width="1280" height="768" loading="lazy" alt="OPlay Parked mode with annotated Liquid Glass top bar controls">
        <!-- 1: Back button -->
        <div class="callout-ring blue" style="left:1.3%; top:2.2%; width:4.2%; height:7.2%;"></div>
        <div class="pin blue" style="left:3.4%; top:11.6%;">1</div>
        <!-- 2: Lock button -->
        <div class="callout-ring" style="left:27.4%; top:2.2%; width:4.6%; height:7.2%;"></div>
        <div class="pin" style="left:29.7%; top:11.6%;">2</div>
        <!-- 3: Speed | Range | Mode pill -->
        <div class="callout-ring blue" style="left:32.4%; top:2.0%; width:23.0%; height:7.6%;"></div>
        <div class="pin blue" style="left:43.9%; top:11.8%;">3</div>
        <!-- 4: Battery pill -->
        <div class="callout-ring green" style="left:55.8%; top:2.0%; width:10.6%; height:7.6%;"></div>
        <div class="pin green" style="left:61.1%; top:11.8%;">4</div>
        <!-- 5: Trunk & Close -->
        <div class="callout-ring blue" style="left:67.2%; top:2.2%; width:4.6%; height:7.2%;"></div>
        <div class="pin blue" style="left:69.5%; top:11.6%;">5</div>
        <div class="callout-ring red" style="left:93.9%; top:2.2%; width:4.5%; height:7.2%;"></div>
        <div class="pin red" style="left:96.1%; top:11.6%;">6</div>
      </div>
      <div class="callout-legend">
        <div class="legend-item">
          <span class="legend-badge blue">1</span>
          <div><strong>Back to Dashboard</strong><p>Returns to the scooter dashboard / launcher without tearing down your active CarPlay session.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge">2</span>
          <div><strong>Park-Only Lock</strong><p>Visible only when parked &amp; stationary. Locks the scooter, drops audio BT, and returns HOME.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge blue">3</span>
          <div><strong>Speed · Range · Mode Pill</strong><p>Live <code>VehicleParserService</code> telemetry with color-coded Normal, Sport, Hyper, Eco &amp; Easy Park badges.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge green">4</span>
          <div><strong>Battery SOC Pill</strong><p>Live percentage fill + charging indicator, plus iAP2 EV battery/range for Apple Maps routing.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge blue">5</span>
          <div><strong>Park-Only Trunk</strong><p>Opens the boot via <code>ICommanderService</code>; turns red when open and triggers a moving TRUNK alert.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge red">6</span>
          <div><strong>Clean Close (✕)</strong><p>Returns straight to HOME, tears down Wi-Fi Direct, and disconnects audio Bluetooth cleanly.</p></div>
        </div>
      </div>
    </section>

    <section class="showcase">
      <div class="showcase-head">
        <span class="eyebrow">02 · DRIVE MODE &amp; HOMESCREEN</span>
        <h2>Center-Pinned Layout &amp; Scooter Launcher</h2>
        <p>Outside Park, Lock and Trunk hide automatically while the telemetry and battery pills stay mathematically pinned at center—zero horizontal shift on throttle.</p>
      </div>
      <div class="annotated-frame">
        <img src="./assets/carplay-drive.png" width="1280" height="768" loading="lazy" alt="OPlay Drive mode with center-pinned telemetry pill and Homescreen icon">
        <!-- Center telemetry + battery -->
        <div class="callout-ring blue" style="left:32.2%; top:1.8%; width:34.8%; height:8.0%; border-radius:24px;"></div>
        <div class="pin blue" style="left:49.6%; top:12.2%;">1</div>
        <!-- Homescreen icon -->
        <div class="callout-ring green" style="left:14.7%; top:43.8%; width:8.2%; height:14.5%; border-radius:22px;"></div>
        <div class="pin green" style="left:18.8%; top:61.0%;">2</div>
      </div>
      <div class="callout-legend">
        <div class="legend-item">
          <span class="legend-badge blue">1</span>
          <div><strong>Center-Locked Telemetry</strong><p><code>RelativeLayout</code> center anchoring keeps Speed, Range, Mode, and Battery steady as telltales appear.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge green">2</span>
          <div><strong>Homescreen Shortcut</strong><p>Generic scooter icon labeled <strong>Homescreen</strong> inside CarPlay to jump back to your scooter dash anytime.</p></div>
        </div>
      </div>
    </section>

    <section class="showcase">
      <div class="showcase-head">
        <span class="eyebrow">03 · WIRELESS LAUNCHER</span>
        <h2>Wireless-Only Setup &amp; 7&quot; Scaling</h2>
        <p>Built exclusively for wireless Wi-Fi Direct CarPlay on Ola electric scooters—wired USB prompts removed, auto-reconnect and 115% UI scale enabled out of the box.</p>
      </div>
      <div class="annotated-frame">
        <img src="./assets/home.png" width="1280" height="768" loading="lazy" alt="OPlay wireless CarPlay launcher screen">
        <!-- Connect phone -->
        <div class="callout-ring blue" style="left:5.5%; top:45.0%; width:50.5%; height:15.2%; border-radius:28px;"></div>
        <div class="pin blue" style="left:30.7%; top:63.2%;">1</div>
        <!-- Settings -->
        <div class="callout-ring green" style="left:61.6%; top:26.2%; width:35.2%; height:14.6%; border-radius:28px;"></div>
        <div class="pin green" style="left:79.2%; top:43.6%;">2</div>
      </div>
      <div class="callout-legend">
        <div class="legend-item">
          <span class="legend-badge blue">1</span>
          <div><strong>One-Tap Wi-Fi Direct</strong><p>Auto-reconnects on open or Bluetooth link; remembers your paired iPhone with no USB cable needed.</p></div>
        </div>
        <div class="legend-item">
          <span class="legend-badge green">2</span>
          <div><strong>7&quot; Display &amp; Audio Defaults</strong><p><code>115%</code> UI scale (with <code>130%</code> preset) and <code>CarBluetoothAudio</code> enabled to avoid media pause conflicts.</p></div>
        </div>
      </div>
    </section>

    <section id="safety">
      <span class="eyebrow">04 · RIDING SAFETY &amp; UNDER THE HOOD</span>
      <h2>Automatic Protections While Moving</h2>
      <div class="feature-grid">
        <article class="feature-card">
          <h3>Riding Touch Lock</h3>
          <p>CarPlay touch input locks automatically whenever <code>speed &gt; 0</code> or <code>motorRpm &gt; 80</code> so accidental taps never distract you on the move.</p>
          <div class="tag-row"><span class="pill">Motion Gated</span><span class="pill">Zero Distraction</span></div>
        </article>
        <article class="feature-card">
          <h3>Moving Telltales &amp; Alerts</h3>
          <p><code>Back</code> and <code>Close</code> hide while riding to reveal <code>◀</code>/<code>▶</code> turn indicators, <code>HI</code>/<code>LO</code> beam lamps, and <code>STAND</code>, <code>CRUISE</code>, <code>REGEN</code>, <code>HOLD</code>, and moving <code>TRUNK</code> badges.</p>
          <div class="tag-row"><span class="pill">Telltale Badges</span><span class="pill">Live Beams</span></div>
        </article>
        <article class="feature-card">
          <h3>Zero HHMIS Hijacking</h3>
          <p>Uses multi-client-safe <code>VehicleParserService</code> binding without stealing the dashboard's single HHMIS callback slot, so cluster numbers stay live when you exit.</p>
          <div class="tag-row"><span class="pill">Multi-Client Safe</span><span class="pill">Dead-Binder Recovery</span></div>
        </article>
        <article class="feature-card">
          <h3>Clean Bluetooth Cleanup</h3>
          <p><code>OlaBluetoothCleanup</code> disconnects only scooter audio Bluetooth on Close/Lock while leaving Vehicle BLE untouched for phone/key connectivity.</p>
          <div class="tag-row"><span class="pill">Audio BT Only</span><span class="pill">BLE Safe</span></div>
        </article>
      </div>
    </section>

    <div class="grid">
      <section class="card" id="install">
        <span class="eyebrow">05</span>
        <h2>Install on your scooter</h2>
        <ol>
          <li>While parked, download the latest signed APK from <a href="{RELEASES}">GitHub Releases</a>.</li>
          <li>Install the APK on the scooter head unit (via your launcher/Apps manager or ADB/gRPC).</li>
          <li>Package ID is <code>com.yatinmanjunath.display</code>; future releases keep the same signing key so updates install cleanly over previous versions.</li>
        </ol>
        <a href="{RELEASES}">View releases &amp; APKs ↗</a>
      </section>

      <section class="card" id="setup">
        <span class="eyebrow">06</span>
        <h2>Setup after installation (Wi-Fi Direct recommended)</h2>
        <ol>
          <li>Open <strong>OPlay</strong> while parked and grant the requested <strong>Bluetooth</strong>, <strong>Wi-Fi / Location</strong>, and <strong>Microphone</strong> permissions.</li>
          <li>In <strong>Settings → Connection</strong>, select <strong>Wi-Fi Direct (Recommended)</strong> — this gives the fastest, most reliable wireless CarPlay link without configuring a hotspot.</li>
          <li>Keep the scooter's Wi-Fi switch and Bluetooth turned on, pair your iPhone with the scooter, and tap <strong>Connect phone</strong> (or enable <strong>Auto-reconnect</strong>).</li>
          <li>Approve the CarPlay prompt on your iPhone. Keep <strong>115% UI Scale</strong> and <strong>CarBluetoothAudio</strong> enabled for the best 7&quot; experience.</li>
        </ol>
      </section>
    </div>

    <section class="signing">
      <h2>Tested On &amp; Credits</h2>
      <p>
        <strong>Tested on:</strong> Ola S1 Pro Gen 1.
      </p>
      <p>
        Forked from <a href="https://github.com/shihabal3amri/DiPlay">shihabal3amri/DiPlay</a> (GPL-3.0) and
        <a href="https://github.com/shilapi/xcertplay">xcertplay</a> (GPL-3.0). Top bar and telltale icons credited to
        <a href="https://github.com/abhijithvijayan/opendash">OpenDash</a>; clean-room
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
      <p>OPlay · Maintained by Yatinmanjunath8 for Ola electric scooters · Tested on Ola S1 Pro Gen 1.</p>
    </footer>
  </main>
</body>
</html>
'''

(SITE / 'index.html').write_text(HTML, encoding='utf-8', newline='\n')
print('Generated OPlay site/index.html')
