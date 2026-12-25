// MiCasa usage-log report. Paste into the browser console on the Home Assistant page (logged in),
// or run through any tool that can execute JS there. Reads sensor.vesta_log_* history (kept 30 days).
(async (days = 7) => {
  const h = document.querySelector('home-assistant').hass;
  const start = new Date(Date.now() - days * 864e5).toISOString();
  const ids = Object.keys(h.states).filter(k => k.startsWith('sensor.vesta_log_'));
  if (!ids.length) return 'No MiCasa log yet — open MiCasa with "Send usage log" on.';
  const hist = await h.callApi('GET', `history/period/${start}?filter_entity_id=${ids.join(',')}`);
  const ev = [];
  hist.flat().forEach(s => (s.attributes?.events || []).forEach(e => ev.push({ dev: s.attributes.device, v: s.attributes.v, t: e[0], type: e[1], d: e[2] || {} })));
  const seen = new Set(), E = ev.filter(e => { const k = e.dev + e.t + e.type + JSON.stringify(e.d); if (seen.has(k)) return false; seen.add(k); return true; });
  const by = t => E.filter(e => e.type === t);
  const pct = (a, p) => { if (!a.length) return null; const s = [...a].sort((x, y) => x - y); return s[Math.min(s.length - 1, Math.floor(p * s.length))]; };
  const stat = a => ({ n: a.length, median: pct(a, .5), p90: pct(a, .9) });
  const cmd = by('cmd'), fails = cmd.filter(e => e.d.ok === 0);
  const perLight = {}; cmd.forEach(e => { const k = e.d.id, x = perLight[k] || (perLight[k] = { n: 0, fail: 0, ms: [] }); x.n++; if (e.d.ok === 0) x.fail++; else x.ms.push(e.d.ms); });
  const count = (arr, f) => arr.reduce((m, e) => { const k = f(e); m[k] = (m[k] || 0) + 1; return m; }, {});
  return {
    period_days: days, events: E.length, devices: count(E, e => e.dev + ' ' + e.v),
    opens: by('open').length,
    connect: { ok: stat(by('conn').filter(e => e.d.ok).map(e => e.d.ms)), failures: by('conn').filter(e => !e.d.ok).map(e => e.d.e), via: count(by('conn'), e => e.d.h) },
    resync: stat(by('sync').filter(e => e.d.ok !== 0).map(e => e.d.ms)),
    live_drops: by('ws_drop').length,
    light_commands: { ...stat(cmd.filter(e => e.d.ok !== 0).map(e => e.d.ms)), failed: fails.length, local_vs_cloud_ms: { local: stat(cmd.filter(e => e.d.loc && e.d.ok !== 0).map(e => e.d.ms)), cloud: stat(cmd.filter(e => !e.d.loc && e.d.ok !== 0).map(e => e.d.ms)) } },
    worst_lights: Object.entries(perLight).map(([k, x]) => ({ light: k, cmds: x.n, failed: x.fail, median_ms: pct(x.ms, .5) })).sort((a, b) => b.failed - a.failed || (b.median_ms || 0) - (a.median_ms || 0)).slice(0, 8),
    media: { ...stat(by('media').filter(e => e.d.ok !== 0).map(e => e.d.ms)), failed: by('media').filter(e => e.d.ok === 0).length },
    cameras: count(by('cam'), e => e.d.c + (e.d.ok ? (e.d.au ? ' live+sound' : ' live, no sound') : ' FAILED')),
    cry_alerts: by('cry').length, cry_dismissed_fast: by('cry_dismiss').filter(e => e.d.after < 15).length,
    tabs: count(by('view'), e => e.d.to), scenes: count(by('scene'), e => e.d.n),
    errors: count([...by('err'), ...by('rej')], e => e.d.m),
    bluray: by('bd').map(e => e.d.from + '→' + e.d.to),
  };
})();
