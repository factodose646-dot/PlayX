import React, { useState } from 'react';
import { Check, Copy, FolderGit2, Layers, Play, RotateCcw, Smartphone } from 'lucide-react';
import { PlayXLogoMark } from './PlayXLogoMark';

type PreviewStageMode = 'welcome' | 'splash' | 'icon';
type AdaptiveMask = 'squircle' | 'circle' | 'monochrome';

interface ColorToken {
  name: string;
  hex: string;
  role: string;
}

const COLOR_TOKENS: ColorToken[] = [
  { name: 'Obsidian Canvas', hex: '#08090D', role: 'Primary window & splash background' },
  { name: 'Deep Charcoal', hex: '#10121A', role: 'Base surface & media stage' },
  { name: 'Elevated Slate', hex: '#171A26', role: 'Controls & structural containers' },
  { name: 'Electric Purple', hex: '#8B5CF6', role: 'Primary brand & active focus accent' },
  { name: 'Kinetic Cyan', hex: '#06B6D4', role: 'Secondary highlight & audio-video prism' },
  { name: 'Crisp Snow', hex: '#F4F6FB', role: 'Primary high-contrast typography' },
];

interface ModuleSpec {
  pkg: string;
  summary: string;
}

const ANDROID_MODULES: ModuleSpec[] = [
  { pkg: 'app', summary: 'PlayXApplication, MainActivity, SplashScreen API, Material 3 theme, Hilt root DI' },
  { pkg: 'player', summary: 'Media3 ExoPlayerFactory, MediaSessionService, RenderersFactory & FFmpeg bridge' },
  { pkg: 'video', summary: 'VideoPlaybackConfig, DefaultTrackSelector preferences, aspect & PiP contracts' },
  { pkg: 'audio', summary: 'AudioFocusPolicy, gapless & becoming-noisy config, background session contract' },
  { pkg: 'library', summary: 'MediaStoreDataSource (API 26–35) and Storage Access Framework coordinator' },
  { pkg: 'playlist', summary: 'Room database entities, PlaylistRepository, and QueueManagerContract' },
  { pkg: 'settings', summary: 'DataStore Preferences repository and DecoderPreference persistence' },
  { pkg: 'permissions', summary: 'API-aware MediaStore, Android 14 partial access, notification, and SAF checks' },
];

export function PlayXBrandPreview() {
  const [stageMode, setStageMode] = useState<PreviewStageMode>('welcome');
  const [splashKey, setSplashKey] = useState(0);
  const [adaptiveMask, setAdaptiveMask] = useState<AdaptiveMask>('squircle');
  const [copiedHex, setCopiedHex] = useState<string | null>(null);

  const handleReplaySplash = () => {
    setStageMode('splash');
    setSplashKey((prev) => prev + 1);
  };

  const handleCopyHex = async (hex: string) => {
    try {
      await navigator.clipboard.writeText(hex);
      setCopiedHex(hex);
      window.setTimeout(() => {
        setCopiedHex((current) => (current === hex ? null : current));
      }, 1500);
    } catch {
      setCopiedHex(hex);
      window.setTimeout(() => setCopiedHex(null), 1500);
    }
  };

  const scrollToSection = (id: string) => {
    const el = document.getElementById(id);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  };

  return (
    <div className="min-h-screen bg-[#08090D] text-[#F4F6FB]">
      {/* Strict 3-zone Top Bar */}
      <header className="sticky top-0 z-30 border-b border-[#1E2233] bg-[#08090D]/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-8 px-6 py-3.5">
          <a
            href="#welcome"
            onClick={(e) => {
              e.preventDefault();
              scrollToSection('welcome');
            }}
            className="font-display text-xl font-bold tracking-tight text-[#F4F6FB] whitespace-nowrap shrink-0"
          >
            PlayX
          </a>

          <nav
            aria-label="Preview navigation"
            className="hidden md:flex items-center gap-7 text-sm font-medium text-[#9CA3BA]"
          >
            <button
              type="button"
              onClick={() => scrollToSection('welcome')}
              className="hover:text-[#F4F6FB] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Welcome
            </button>
            <button
              type="button"
              onClick={() => scrollToSection('palette')}
              className="hover:text-[#F4F6FB] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Brand Palette
            </button>
            <button
              type="button"
              onClick={() => scrollToSection('architecture')}
              className="hover:text-[#F4F6FB] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Android Modules
            </button>
            <button
              type="button"
              onClick={() => scrollToSection('build-guide')}
              className="hover:text-[#F4F6FB] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              Build Guide
            </button>
          </nav>

          <div className="flex items-center shrink-0">
            <button
              type="button"
              onClick={handleReplaySplash}
              className="inline-flex min-h-[40px] items-center gap-2 rounded-lg bg-[#8B5CF6] px-4 py-2 text-xs font-semibold text-[#F4F6FB] transition-colors hover:bg-[#7C3AED] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#22D3EE] whitespace-nowrap shrink-0 cursor-pointer"
            >
              <Play className="h-3.5 w-3.5 fill-current" aria-hidden="true" />
              <span>Preview Splash</span>
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6">
        {/* Hero / Welcome Stage Split */}
        <section
          id="welcome"
          className="grid grid-cols-1 items-stretch gap-10 py-12 lg:grid-cols-12 lg:py-16"
        >
          <div className="flex flex-col justify-between gap-8 lg:col-span-6">
            <div className="space-y-5">
              <p className="text-xs font-medium tracking-[0.18em] text-[#22D3EE]">
                ZAIDI INTERACTIVE · TEMPORARY WEB VISUAL PREVIEW
              </p>

              <h1 className="font-display max-w-xl text-balance text-4xl font-bold leading-[1.1] tracking-tight text-[#F4F6FB] sm:text-5xl">
                PlayX Native Android Media Foundation
              </h1>

              <p className="max-w-lg text-base leading-relaxed text-[#9CA3BA]">
                This browser screen renders the visual identity, splash choreography, and deep charcoal
                design tokens of PlayX. The actual Kotlin and Jetpack Android project remains untouched
                inside the native Gradle workspace.
              </p>

              <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-[#9CA3BA]">
                <span>Kotlin &amp; Jetpack Compose</span>
                <span aria-hidden="true">·</span>
                <span>Media3 ExoPlayer</span>
                <span aria-hidden="true">·</span>
                <span>MediaSessionService</span>
                <span aria-hidden="true">·</span>
                <span>MediaStore &amp; SAF</span>
              </div>
            </div>

            <div className="space-y-5 border-t border-[#1E2233] pt-6">
              <div className="space-y-2">
                <p className="text-xs font-medium text-[#9CA3BA]">Stage Mode</p>
                <div
                  role="tablist"
                  aria-label="Preview stage modes"
                  className="inline-flex rounded-xl bg-[#10121A] p-1 border border-[#23283B]"
                >
                  {(
                    [
                      { id: 'welcome', label: 'Welcome Screen' },
                      { id: 'splash', label: 'Splash Transition' },
                      { id: 'icon', label: 'Adaptive Icon' },
                    ] as const
                  ).map((tab) => {
                    const active = stageMode === tab.id;
                    return (
                      <button
                        key={tab.id}
                        type="button"
                        role="tab"
                        aria-selected={active}
                        onClick={() => {
                          setStageMode(tab.id);
                          if (tab.id === 'splash') {
                            setSplashKey((prev) => prev + 1);
                          }
                        }}
                        className={`min-h-[40px] rounded-lg px-4 py-2 text-xs font-medium transition-colors whitespace-nowrap shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-[#22D3EE] ${
                          active
                            ? 'bg-[#1C2133] text-[#F4F6FB]'
                            : 'text-[#9CA3BA] hover:text-[#F4F6FB]'
                        }`}
                      >
                        {tab.label}
                      </button>
                    );
                  })}
                </div>
              </div>

              <div className="flex flex-wrap items-center gap-4">
                <button
                  type="button"
                  onClick={() => scrollToSection('build-guide')}
                  className="inline-flex min-h-[44px] items-center gap-2 rounded-lg border border-[#2A3047] bg-[#151824] px-5 py-2.5 text-sm font-medium text-[#F4F6FB] transition-colors hover:border-[#8B5CF6] hover:bg-[#191D2C] whitespace-nowrap shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-[#22D3EE]"
                >
                  <Smartphone className="h-4 w-4 text-[#22D3EE]" aria-hidden="true" />
                  <span>How to Run Native Android App</span>
                </button>
              </div>
            </div>
          </div>

          {/* Right Column: Interactive Visual Stage */}
          <div className="lg:col-span-6">
            <div className="relative flex h-full min-h-[440px] flex-col justify-between overflow-hidden rounded-2xl border border-[#252A3B] bg-[#10121A] p-8">
              {/* Ambient Charcoal-Purple-Cyan Surface Glow */}
              <div
                aria-hidden="true"
                className="pointer-events-none absolute inset-0"
                style={{
                  background:
                    'radial-gradient(circle at 22% 18%, rgba(139, 92, 246, 0.16), transparent 52%), radial-gradient(circle at 82% 84%, rgba(6, 182, 212, 0.14), transparent 50%)',
                }}
              />

              <div className="relative z-10 flex items-center justify-between text-xs text-[#9CA3BA]">
                <span>
                  {stageMode === 'welcome' && 'Welcome Surface Preview'}
                  {stageMode === 'splash' && 'Android 12+ SplashScreen API'}
                  {stageMode === 'icon' && 'Adaptive Launcher Icon Masks'}
                </span>
                <span className="font-mono text-[#22D3EE]">com.zaidiinteractive.playx</span>
              </div>

              {stageMode === 'welcome' && (
                <div className="relative z-10 my-auto flex flex-col items-center py-8 text-center">
                  <div className="mb-6 flex h-24 w-24 items-center justify-center rounded-3xl bg-[#08090D] border border-[#282E42]">
                    <PlayXLogoMark size={72} />
                  </div>

                  <h2 className="font-display text-3xl font-bold tracking-tight text-[#F4F6FB]">
                    PlayX
                  </h2>
                  <p className="mt-1.5 text-xs font-semibold tracking-[0.22em] text-[#22D3EE]">
                    ZAIDI INTERACTIVE
                  </p>
                  <p className="mt-4 max-w-sm text-sm leading-relaxed text-[#9CA3BA]">
                    Next-gen local audio and video engine powered by AndroidX Media3, background
                    MediaSession playback, and extensible FFmpeg decoding.
                  </p>

                  <div className="mt-7 flex flex-wrap items-center justify-center gap-3">
                    <button
                      type="button"
                      onClick={handleReplaySplash}
                      className="inline-flex min-h-[44px] items-center gap-2 rounded-lg bg-[#8B5CF6] px-5 py-2.5 text-sm font-medium text-[#F4F6FB] transition-colors hover:bg-[#7C3AED] whitespace-nowrap shrink-0 cursor-pointer"
                    >
                      <RotateCcw className="h-4 w-4" aria-hidden="true" />
                      <span>Replay Splash</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setStageMode('icon')}
                      className="inline-flex min-h-[44px] items-center gap-2 rounded-lg border border-[#2A3047] bg-[#171A26] px-5 py-2.5 text-sm font-medium text-[#F4F6FB] transition-colors hover:border-[#22D3EE] whitespace-nowrap shrink-0 cursor-pointer"
                    >
                      <Layers className="h-4 w-4 text-[#22D3EE]" aria-hidden="true" />
                      <span>Inspect Launcher Icon</span>
                    </button>
                  </div>
                </div>
              )}

              {stageMode === 'splash' && (
                <div
                  key={splashKey}
                  className="animate-playx-splash relative z-10 my-auto flex flex-col items-center py-8 text-center"
                >
                  <div className="flex h-40 w-40 items-center justify-center rounded-full border-2 border-[#8B5CF6]/70 bg-[#08090D]">
                    <PlayXLogoMark size={96} />
                  </div>
                  <p className="mt-6 text-xs font-semibold tracking-[0.22em] text-[#A855F7]">
                    THEME.PLAYX.SPLASH
                  </p>
                  <p className="mt-2 max-w-sm text-sm text-[#9CA3BA]">
                    Mirrors <code className="text-[#F4F6FB]">ic_splash_logo.xml</code> centered inside
                    the Android 12+ circular safe zone on <code className="text-[#F4F6FB]">#08090D</code>.
                  </p>
                  <button
                    type="button"
                    onClick={handleReplaySplash}
                    className="mt-6 inline-flex min-h-[44px] items-center gap-2 rounded-lg border border-[#2A3047] bg-[#171A26] px-5 py-2.5 text-sm font-medium text-[#F4F6FB] transition-colors hover:border-[#8B5CF6] whitespace-nowrap shrink-0 cursor-pointer"
                  >
                    <RotateCcw className="h-4 w-4 text-[#22D3EE]" aria-hidden="true" />
                    <span>Trigger Reveal Again</span>
                  </button>
                </div>
              )}

              {stageMode === 'icon' && (
                <div className="relative z-10 my-auto flex flex-col items-center py-6 text-center">
                  <div
                    className={`flex h-36 w-36 items-center justify-center border border-[#2E344A] transition-all duration-200 ${
                      adaptiveMask === 'circle' ? 'rounded-full' : 'rounded-[34px]'
                    } ${
                      adaptiveMask === 'monochrome'
                        ? 'bg-[#1F2435]'
                        : 'bg-[#08090D]'
                    }`}
                  >
                    <PlayXLogoMark size={96} monochrome={adaptiveMask === 'monochrome'} />
                  </div>

                  <div className="mt-6 inline-flex rounded-xl bg-[#08090D] p-1 border border-[#23283B]">
                    {(
                      [
                        { id: 'squircle', label: 'Squircle' },
                        { id: 'circle', label: 'Circle' },
                        { id: 'monochrome', label: 'Themed Mono' },
                      ] as const
                    ).map((mask) => (
                      <button
                        key={mask.id}
                        type="button"
                        onClick={() => setAdaptiveMask(mask.id)}
                        className={`min-h-[38px] rounded-lg px-3.5 py-1.5 text-xs font-medium transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                          adaptiveMask === mask.id
                            ? 'bg-[#1C2133] text-[#F4F6FB]'
                            : 'text-[#9CA3BA] hover:text-[#F4F6FB]'
                        }`}
                      >
                        {mask.label}
                      </button>
                    ))}
                  </div>

                  <p className="mt-4 max-w-sm text-xs leading-relaxed text-[#9CA3BA]">
                    Defined natively in <code className="text-[#F4F6FB]">mipmap-anydpi-v26/ic_launcher.xml</code>{' '}
                    with dedicated foreground, background, and Android 13+ monochrome layers.
                  </p>
                </div>
              )}

              <div className="relative z-10 flex items-center justify-between border-t border-[#1E2233] pt-4 text-xs text-[#9CA3BA]">
                <span>Phase 1 Visual Preview</span>
                <span>0.1.0-alpha01</span>
              </div>
            </div>
          </div>
        </section>

        {/* Brand Palette Section */}
        <section id="palette" className="border-t border-[#1E2233] py-12">
          <div className="mb-8 flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
            <div>
              <h2 className="font-display text-2xl font-semibold tracking-tight text-[#F4F6FB]">
                Brand &amp; Theme Tokens
              </h2>
              <p className="mt-1 text-sm text-[#9CA3BA]">
                Deep charcoal surfaces paired with electric purple and cyan accents from{' '}
                <code className="text-[#F4F6FB]">Color.kt</code> and <code className="text-[#F4F6FB]">colors.xml</code>.
              </p>
            </div>
            <p className="text-xs text-[#9CA3BA]">Select any token to copy its hex value</p>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {COLOR_TOKENS.map((token) => {
              const isCopied = copiedHex === token.hex;
              return (
                <button
                  key={token.hex}
                  type="button"
                  onClick={() => handleCopyHex(token.hex)}
                  className="flex min-h-[76px] items-center justify-between gap-4 rounded-xl border border-[#23283B] bg-[#10121A] p-4 text-left transition-colors hover:border-[#8B5CF6] cursor-pointer focus-visible:outline-2 focus-visible:outline-[#22D3EE]"
                >
                  <div className="flex items-center gap-3.5 min-w-0">
                    <span
                      className="h-10 w-10 shrink-0 rounded-lg border border-[#2C324A]"
                      style={{ backgroundColor: token.hex }}
                      aria-hidden="true"
                    />
                    <div className="min-w-0">
                      <p className="text-sm font-medium text-[#F4F6FB] truncate">{token.name}</p>
                      <p className="text-xs text-[#9CA3BA] truncate">{token.role}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 font-mono text-xs text-[#22D3EE] shrink-0">
                    <span>{isCopied ? 'Copied' : token.hex}</span>
                    {isCopied ? (
                      <Check className="h-3.5 w-3.5" aria-hidden="true" />
                    ) : (
                      <Copy className="h-3.5 w-3.5 opacity-70" aria-hidden="true" />
                    )}
                  </div>
                </button>
              );
            })}
          </div>
        </section>

        {/* Native Android Module Map */}
        <section id="architecture" className="border-t border-[#1E2233] py-12">
          <div className="mb-8">
            <h2 className="font-display text-2xl font-semibold tracking-tight text-[#F4F6FB]">
              Modular Native Android Packages
            </h2>
            <p className="mt-1 text-sm text-[#9CA3BA]">
              Organized under <code className="text-[#F4F6FB]">app/src/main/java/com/zaidiinteractive/playx/</code>.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-x-10 gap-y-6 md:grid-cols-2">
            {ANDROID_MODULES.map((mod) => (
              <div
                key={mod.pkg}
                className="flex items-start justify-between gap-4 border-b border-[#1A1E2D] pb-5"
              >
                <div className="space-y-1">
                  <p className="font-mono text-sm font-medium text-[#A855F7]">{mod.pkg}</p>
                  <p className="text-sm leading-relaxed text-[#9CA3BA]">{mod.summary}</p>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Build & Run Native Android Guide */}
        <section id="build-guide" className="border-t border-[#1E2233] py-12">
          <div className="mb-8 flex items-start gap-3">
            <FolderGit2 className="mt-1 h-5 w-5 text-[#22D3EE] shrink-0" aria-hidden="true" />
            <div>
              <h2 className="font-display text-2xl font-semibold tracking-tight text-[#F4F6FB]">
                Building and Running the Native Android App
              </h2>
              <p className="mt-1 text-sm text-[#9CA3BA]">
                The AI Studio workspace runs a browser Vite server and does not include JDK 17 or the Android SDK.
                Export or clone the repository to a local Android workstation to compile and run PlayX.
              </p>
            </div>
          </div>

          <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
            <div className="rounded-xl border border-[#23283B] bg-[#10121A] p-6">
              <p className="text-xs font-semibold text-[#22D3EE]">01. Open in Android Studio</p>
              <p className="mt-2 text-sm leading-relaxed text-[#9CA3BA]">
                Install Android Studio Ladybug or newer with JDK 17 and Android SDK Platform 35, then open the
                repository root containing <code className="text-[#F4F6FB]">settings.gradle.kts</code>.
              </p>
            </div>

            <div className="rounded-xl border border-[#23283B] bg-[#10121A] p-6">
              <p className="text-xs font-semibold text-[#22D3EE]">02. Sync Gradle &amp; Wrapper</p>
              <p className="mt-2 text-sm leading-relaxed text-[#9CA3BA]">
                Allow Android Studio to download Gradle 8.10.2 and generate wrapper binaries, or run{' '}
                <code className="text-[#F4F6FB]">gradle wrapper</code> followed by{' '}
                <code className="text-[#F4F6FB]">./gradlew assembleDebug</code>.
              </p>
            </div>

            <div className="rounded-xl border border-[#23283B] bg-[#10121A] p-6">
              <p className="text-xs font-semibold text-[#22D3EE]">03. Deploy to Device</p>
              <p className="mt-2 text-sm leading-relaxed text-[#9CA3BA]">
                Connect an Android 8.0+ (API 26–35) device or emulator and run the <code className="text-[#F4F6FB]">app</code>{' '}
                configuration. Optionally add the FFmpeg AAR in <code className="text-[#F4F6FB]">app/libs/</code>.
              </p>
            </div>
          </div>
        </section>
      </main>

      <footer className="border-t border-[#1E2233] py-8">
        <div className="mx-auto flex max-w-6xl flex-col gap-2 px-6 text-xs text-[#6B728A] sm:flex-row sm:items-center sm:justify-between">
          <span>PlayX · ZAIDI INTERACTIVE</span>
          <span>Temporary browser visual preview — separate from the native Kotlin Android project</span>
        </div>
      </footer>
    </div>
  );
}
