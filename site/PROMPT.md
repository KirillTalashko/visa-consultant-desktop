Recreate this page as ONE self-contained HTML file (inline CSS + JS). Match it
pixel-faithfully. Do not invent extra sections, extra pages, extra copy, or a
different visual language. The entire website is this single full-viewport
screen: a typographic cover for a Windows desktop app. There is nothing below
the fold and nothing to scroll to on desktop.

════════════════════════════════════════════════════════════════
CRITICAL — PAPER, NOT GLASS (this is where one-shot gens fail)
════════════════════════════════════════════════════════════════

The visual language is warm paper with hairline rules and exactly one accent
(a calm blue). It is NOT a dark SaaS hero, NOT glassmorphism, NOT a gradient.

DO NOT do any of the following (these are the usual mistakes):
- adding box-shadow / drop-shadow to the card or the buttons — separation is a
  1px hairline border and a change of surface tone, never a shadow
- putting a gradient, mesh, blur blob, noise layer or background image behind
  the page — the ground is one flat warm color
- centering the headline — the whole left column is flush left, ragged right
- setting the headline in the body sans — headlines are SERIF, that is the
  single strongest signal of this identity
- using the accent blue for small body text (it is 4.5:1 on the cream ground,
  right at the limit) — the accent is for fills, dots, borders, the mark and
  the link underline; small tinted text uses var(--on-accent-wash)
- stretching the case card to the full height of the hero row — it is a
  480u-tall block whose TOP aligns with the top of the headline
- turning the case card into a working form (inputs, selects, submit)
- adding a second section, a footer nav, a cookie banner, or a scroll cue
- guessing gaps between the four proof cells — the grid is fixed, 300u cells
  with a 40u gutter, spanning the full 1320u content width
- writing the headline as “специалист,<br>который” with no space around the
  <br> — the <br> is hidden below the desktop breakpoint and the words then
  collapse into “специалист,который”. Put a space before every <br class="lb">.
- declaring :hover without an @media (hover:hover) guard — on a touch screen
  the accent state sticks after a tap and the dark pill stays blue

VISUAL CHECK (desktop screenshot):
  One screen, no scrollbar. Four horizontal bands, top to bottom: header,
  hairline, hero (two columns), proof strip pinned to the bottom above its own
  hairline.
  Left column is flush left and reaches roughly 60% of the width; the case card
  occupies the right column and its top edge lines up with the cap height of
  the headline.
  The blue accent appears in exactly four places: the brand mark, the link underline
  under “Как устроена память”, one status dot in the card, and the “в работе”
  pill. Everything else is ink, muted ink, and paper.
  The four proof cells sit on one baseline; their serif values line up.

════════════════════════════════════════════════════════════════
PRODUCT
════════════════════════════════════════════════════════════════
AdventAI Desktop — “Визовый специалист”. A Windows desktop app (Compose for
Desktop) whose selling point is an explicit memory model: it remembers the
case, not just the last few messages.
<title>AdventAI — Визовый специалист</title>
<meta name="description" content="Десктопный AI-агент для визовых дел: помнит дело между сессиями, собирает чек-лист документов и умеет работать полностью локально.">
viewport: width=device-width, initial-scale=1, viewport-fit=cover
Language: ru. All copy is Russian.

ASSETS
None. No images, no video, no icons from a CDN. Every graphic element is text,
a hairline rule, a dot, or one inline SVG mark. This is a deliberate constraint,
not an omission — do not add stock imagery to “fill” the page.

FONTS (Google Fonts, cyrillic subset required)
  Source Serif 4  — display role (headline, brand wordmark, card title, proof values)
  Inter           — body, UI, buttons, captions
  JetBrains Mono  — meta lines, statuses, numbers
  --font-display: "Source Serif 4", Georgia, serif
  --font-text:    Inter, "Segoe UI", system-ui, sans-serif
  --font-mono:    "JetBrains Mono", ui-monospace, Consolas, monospace
Weights actually used (do not synthesize others): 400, 500, 600.
body: -webkit-font-smoothing:antialiased; text-rendering:optimizeLegibility

PALETTE (from the app's own design tokens — copy exactly)
Light — “бумага”
  --paper:#FAF9F5   --surface:#FFFFFF   --paper-deep:#F0EEE6
  --rule:#E3E1D8    --rule-soft:#EAE8DF
  --ink:#1F1E1D     --ink-muted:#6B6A63
  --accent:#2F6BED  --accent-hot:#5286F2
  --accent-wash:#E7EEFD  --on-accent-wash:#1E4699
  status: ok #4F7A3A · uploaded #2F6BED · missing #B26A00 · pending #6B6A63
Dark — “тёплый уголь”
  --paper:#22211E   --surface:#2B2A27   --paper-deep:#1D1C1A
  --rule:#3A3833    --rule-soft:#33322E
  --ink:#ECEAE3     --ink-muted:#A3A199
  --accent:#6FA0F5  --accent-hot:#8AB4F8
  --accent-wash:#1E2C4A  --on-accent-wash:#BBD3FB
  status: ok #79A863 · uploaded #6FA0F5 · missing #D08A2E · pending #A3A199
Theme handling: define the light palette on bare :root; redefine tokens in
@media (prefers-color-scheme:dark) guarded as :root:not([data-theme="light"]);
redefine them again under :root[data-theme="dark"]. body sets an explicit
background from a token. No color may be declared only inside a media block.

REFERENCE LAYOUT (DESKTOP)
Frame 1560 × 1008. 1 unit (--u) = 1 reference px.
:root {
  --u: min(0.06410256vw, 0.10752688vh);   /* 100/1560 and 100/930 */
}
Why two different denominators: the width divisor is the true frame width, the
height divisor is the height of the *composition core* (930), not of the frame.
That lets the block grow a little on short-and-wide screens without ever being
clipped. The composition scales as one block; it is never re-flowed on desktop.

CSS VARIABLES (copy exactly)
  --pad-x:120; --pad-top:44; --pad-bottom:52;
  --head-h:44; --mark:34; --mark-r:10; --brand-fs:19; --brand-gap:12;
  --divider-x:268; --divider-h:24; --sub-fs:13.5;
  --navcta-w:140; --navcta-h:44; --navcta-r:22; --navcta-fs:14.5;
  --rule-top-y:128;
  --col-left-w:660; --col-right-x:880; --col-right-w:560;
  --h1-y:214; --h1-fs:60; --h1-lh:1.09; --h1-ls:-0.021em;
  --sub-y:452; --subhead-fs:18.5; --subhead-lh:1.6; --subhead-w:560;
  --act-y:606; --btn-w:248; --btn-h:54; --btn-r:27; --btn-fs:16; --link-x:392;
  --note-y:690; --note-fs:12.5;
  --card-y:214; --card-h:480; --card-r:20; --card-pad:30;
  --row-h:52; --dot:8;
  --proof-rule-y:814; --proof-y:843; --cell-w:300; --cell-gap:40;
  /* the proof strip is pinned to the bottom by flex, not by a hard y;
     814/843 are the values measured in the built page at 1440×900 */
  --proof-val-fs:26; --proof-cap-fs:13;

PAGE STRUCTURE
.stage (position:fixed; inset:0; background:var(--paper); overflow:hidden)
  .frame (absolute inset:0; display:flex; flex-direction:column;
          padding: calc(var(--pad-top)*var(--u)) calc(var(--pad-x)*var(--u))
                   calc(var(--pad-bottom)*var(--u)))
    header.nav      (height var(--head-h); flex; align-items:center; justify-content:space-between)
    .rule.rule-top  (1px, --rule, margin-top so its center lands on y=128)
    main.hero       (flex:1; display:grid; grid-template-columns: calc(660*var(--u)) 1fr;
                     column-gap: calc(100*var(--u)); align-content:start)
      .col-text     (flush left, max-width calc(620*var(--u)))
      aside.case    (justify-self:end; width calc(560*var(--u)); height calc(480*var(--u)))
    footer.proof    (flex:none; the hairline then a 4-column grid)

HEADER
  Brand: inline SVG mark 34×34, radius 10, fill var(--accent), with a white
  9u-wide rounded glyph inside (a stylised page corner). Then the wordmark
  “AdventAI” in Source Serif 4, 19u, weight 600, letter-spacing -0.015em.
  Then a 1px vertical hairline 24u tall at x=268, color var(--rule).
  Then “Визовый специалист” in Inter, 13.5u, weight 500, color var(--ink-muted),
  letter-spacing 0.02em.
  Right side: mono meta “v1.0 · Windows 10/11”, 11.5u, var(--ink-muted), then a
  pill 140×44u, radius 22u, background var(--ink), text var(--paper), Inter
  14.5u weight 500, label “Скачать”. Gap between meta and pill: 20u.
  Pill hover: background var(--accent); transition .18s ease.

HAIRLINE
  Full content width (1320u), 1px, var(--rule), centered on y=128.

HERO — LEFT COLUMN
  h1, Source Serif 4, 60u, weight 600, line-height 1.09, letter-spacing -0.021em,
  color var(--ink), три строки с жёсткими переносами:
    “Визовый специалист,” / “который помнит” / “ваше дело”
  (use <br class="lb">; .lb{display:none} below the desktop breakpoint)

  Subhead, Inter 18.5u, weight 400, line-height 1.6, color var(--ink-muted),
  max-width 560u, top edge at y=452:
    “Агент держит дело целиком: цель поездки, ограничения, собранные документы
     и решения, принятые в прошлых сессиях. Историю не приходится
     пересказывать заново.”

  Actions row at y=606, height 54u, align-items:center, gap 24u:
    – primary pill 248×54u, radius 27u, background var(--ink), text var(--paper),
      Inter 16u weight 500: “Скачать для Windows”. Hover: var(--accent).
    – text link, Inter 16u weight 500, color var(--ink), with a 1.5u underline
      in var(--accent) at 6u offset: “Как устроена память →”.
      Hover: color var(--accent).

  Mono note at y=690, JetBrains Mono 12.5u, var(--ink-muted):
    “.exe или .msi · данные хранятся локально в ~/.adventai”
    (no file size — do not invent numbers that nobody measured)

HERO — RIGHT COLUMN (the case card)
  Card 560×480u, radius 20u, background var(--surface), border 1px var(--rule),
  padding 30u, NO shadow. Top aligned with the headline (y=214).
  Contents, top to bottom:
    – label row: JetBrains Mono 11u, uppercase, letter-spacing .14em,
      var(--ink-muted): “ТЕКУЩЕЕ ДЕЛО”. On the right, a pill h=26u radius 13u,
      background var(--accent-wash), text var(--on-accent-wash), Inter 12u: “в работе”.
    – title: Source Serif 4 23u weight 600: “Шенген · Италия · туризм”
    – meta: Inter 13u var(--ink-muted): “Подача 18 сентября · консульство в Москве”
    – hairline var(--rule-soft) across the card's inner width
    – five rows sharing the card's remaining height equally (.rows{flex:1},
      .row{flex:1}) — that lands at ~55u each inside the 480u card — separated
      by a var(--rule-soft) hairline:
        dot 8u ● + document name (Inter 15u, var(--ink)) on the left,
        status word (JetBrains Mono 12u) on the right in the dot's color.
        Загранпаспорт            — проверен   (ok)
        Фотографии 35×45 мм      — проверен   (ok)
        Бронь отеля              — загружен   (uploaded, accent blue)
        Медицинская страховка    — не хватает (missing, amber)
        Справка с работы         — нужен      (pending, muted)
    – footer line: JetBrains Mono 12u var(--ink-muted):
      “3 из 5 собрано · обновлено сегодня”
  The card is presentational. No inputs, no checkboxes, no click handlers.

PROOF STRIP (pinned to the bottom of the frame)
  Hairline 1px var(--rule) at y=856, full 1320u width.
  Grid of 4 cells, 300u each, 40u gutter, top edge y=884:
    value: Source Serif 4 26u weight 600, var(--ink)
    caption: Inter 13u, line-height 1.4, var(--ink-muted), 8u below the value
      “3 слоя”     — “память диалога, задачи и профиля хранится раздельно”
      “5 режимов”  — “сборка контекста переключается чипом в композере”
      “0 запросов” — “в облако, когда включена локальная модель”
      “Σ токенов”  — “расход виден под каждым ответом и за сессию”

ENTRANCE (once on first paint; never loops; not scroll-bound)
Head script: document.documentElement.classList.add('anim')
Only under prefers-reduced-motion: no-preference.
  --e-primary: cubic-bezier(.16,1,.3,1)
  --e-soft:    cubic-bezier(.22,1,.36,1)
@keyframes
  e-down     opacity 0, translateY(-5u)                → none
  e-up       opacity 0, translateY(6u)                 → none
  e-mark     opacity 0, scale(.9)                      → none
  e-focus    opacity 0, translateY(14u), blur(6u)      → none / blur 0
  e-panel    opacity 0, translateY(18u) scale(.985)    → none
  e-rule     scaleX(0) from the left                   → scaleX(1)
  e-row      opacity 0, translateY(4u)                 → none
animation-fill-mode: both
  mark          e-mark   .62s primary  .06s
  wordmark+sub  e-down   .58s soft     .06s
  header meta   e-down   .50s soft     .16s
  header pill   e-down   .55s soft     .22s
  top hairline  e-rule   .60s soft     .28s
  h1            e-focus 1.00s primary  .30s
  subhead       e-up     .55s soft     .58s
  actions       e-up     .55s soft     .66s
  mono note     e-up     .50s soft     .74s
  case card     e-panel  .90s primary  .62s
  card rows     e-row    .45s soft     .96s, stagger +0.06s (5 rows)
  proof hairline e-rule  .60s soft    1.10s
  proof cells   e-up     .55s soft    1.18s, stagger +0.06s
will-change: transform, opacity on .h1 and .case while animating.
After the last cell's animationend OR a 2800ms timeout: remove class "anim"
from <html>. prefers-reduced-motion: reduce → animation/transition duration .01ms.

RESPONSIVE — implement all three architectures

1) DESKTOP (default, min-width 1181px and min-height 600px)
   Unit-scaled 1560×1008 composition exactly as above. html,body{height:100%;
   overflow:hidden} — the page must not scroll. Two-column hero, proof strip
   pinned to the bottom.

2) TABLET: @media (max-width:1180px) and (min-width:601px)
   --u: 1px. The page becomes a fluid single-column document and MAY scroll.
   .stage{position:static} .frame{position:static; padding: clamp(24px,4vh,44px)
   clamp(28px,5vw,64px)}
   .hero{grid-template-columns:1fr; row-gap:clamp(28px,5vh,48px)}
   .case{justify-self:stretch; width:auto; height:auto}
   .lb{display:none} — the headline reflows naturally
   h1: clamp(38px,5.6vw,56px)  subhead: clamp(16px,2vw,18.5px); max-width:62ch
   proof: grid-template-columns: repeat(2, 1fr); row-gap 22px
   Header keeps one row: brand left, pill right; the mono meta is hidden below 820px.

3) COMPACT: @media (max-width:600px)
   --u: 1px. Single column, scrolls.
   padding: max(20px, env(safe-area-inset-top)) clamp(18px,5vw,28px)
            max(24px, env(safe-area-inset-bottom))
   h1: clamp(30px,8.4vw,42px); line-height 1.12
   The header “Визовый специалист” subtitle and the divider are hidden; the pill
   stays. Actions become a column: the primary pill goes full-width (height 52),
   the text link sits under it.
   Card padding 20px; row height 48px; the status word stays on the same row as
   the document name — do not wrap it onto a second line.
   proof: grid-template-columns:1fr; each cell is a row with the value and the
   caption side by side is NOT allowed — value above, caption below, 18px gap.

INTERACTION
Links are href="#". Nothing submits. The card is a static rendering of app
state. The only JavaScript is the entrance class and its teardown.

ACCESSIBILITY
:focus-visible { outline:2px solid var(--accent); outline-offset:3px; border-radius:4px }
The mark carries aria-label “AdventAI”. The status dots are not the only carrier
of meaning — the status word is spelled out next to every one of them.

OUTPUT
One HTML file. One screen. Warm paper, hairline rules, one accent.
Do not add a second section below the fold.
