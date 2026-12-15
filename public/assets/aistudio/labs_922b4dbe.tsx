import { useState, type ChangeEvent } from 'react';

const num = (s: string) => { const n = parseFloat(s); return Number.isFinite(n) && n > 0 ? n : NaN; };
const clean = (s: string) => s.replace(/[^0-9.]/g, '').slice(0, 7);
const fix = (n: number, d = 1) => (Number.isFinite(n) ? n.toFixed(d) : '-');
type Flag = 'Low' | 'Normal' | 'High';
const flag = (v: number, lo: number, hi: number): Flag | null => (Number.isNaN(v) ? null : v < lo ? 'Low' : v > hi ? 'High' : 'Normal');
const Tag = ({ t }: { t: Flag | null }) => (t ? <span className={`tag ${t === 'Normal' ? 'ok' : t === 'Low' ? 'low' : 'high'}`}>{t}</span> : null);

/* ---------- CBC ---------- */
export function CBCSim() {
  const [sex, setSex] = useState<'M' | 'F'>('M');
  const [v, setV] = useState({ hb: '14', rbc: '4.8', hct: '42', wbc: '7', plt: '250' });
  const on = (k: keyof typeof v) => (e: ChangeEvent<HTMLInputElement>) => setV((p) => ({ ...p, [k]: clean(e.target.value) }));
  const hb = num(v.hb), rbc = num(v.rbc), hct = num(v.hct), wbc = num(v.wbc), plt = num(v.plt);
  const m = sex === 'M';
  const mcv = (hct * 10) / rbc, mch = (hb * 10) / rbc, mchc = (hb / hct) * 100;
  const rows: [string, string, string, Flag | null][] = [
    ['Haemoglobin (g/dL)', v.hb || '-', m ? '13.5-17.5' : '12.0-15.5', flag(hb, m ? 13.5 : 12, m ? 17.5 : 15.5)],
    ['RBC (x10^12/L)', v.rbc || '-', m ? '4.5-5.9' : '4.1-5.1', flag(rbc, m ? 4.5 : 4.1, m ? 5.9 : 5.1)],
    ['Haematocrit (%)', v.hct || '-', m ? '41-53' : '36-46', flag(hct, m ? 41 : 36, m ? 53 : 46)],
    ['MCV (fL) = Hct x10 / RBC', fix(mcv), '80-100', flag(mcv, 80, 100)],
    ['MCH (pg) = Hb x10 / RBC', fix(mch), '27-33', flag(mch, 27, 33)],
    ['MCHC (g/dL) = Hb / Hct x100', fix(mchc), '32-36', flag(mchc, 32, 36)],
    ['WBC (x10^9/L)', v.wbc || '-', '4.0-11.0', flag(wbc, 4, 11)],
    ['Platelets (x10^9/L)', v.plt || '-', '150-400', flag(plt, 150, 400)],
  ];
  const lowHb = flag(hb, m ? 13.5 : 12, m ? 17.5 : 15.5) === 'Low' && Number.isFinite(mcv);
  const hint = !lowHb ? '' : mcv < 80 ? 'Low Hb with low MCV: microcytic pattern (e.g. iron deficiency, thalassaemia trait).'
    : mcv > 100 ? 'Low Hb with high MCV: macrocytic pattern (e.g. B12 or folate deficiency).'
    : 'Low Hb with normal MCV: normocytic pattern (e.g. acute blood loss, chronic disease).';
  return (
    <div>
      <label className="field">Sex
        <select value={sex} onChange={(e) => setSex(e.target.value === 'F' ? 'F' : 'M')}><option value="M">Male</option><option value="F">Female</option></select>
      </label>
      <div className="g2">
        {(['hb', 'rbc', 'hct', 'wbc', 'plt'] as const).map((k) => (
          <label key={k} className="field">{{ hb: 'Hb (g/dL)', rbc: 'RBC (x10^12/L)', hct: 'Hct (%)', wbc: 'WBC (x10^9/L)', plt: 'Platelets (x10^9/L)' }[k]}
            <input inputMode="decimal" value={v[k]} onChange={on(k)} />
          </label>
        ))}
      </div>
      <table className="tbl"><tbody>
        {rows.map(([n, val, ref, t]) => <tr key={n}><td>{n}</td><td><b>{val}</b></td><td className="muted">{ref}</td><td><Tag t={t} /></td></tr>)}
      </tbody></table>
      {hint && <p className="panel">{hint}</p>}
      <p className="muted">Typical adult ranges. Use your laboratory's own reference ranges.</p>
    </div>
  );
}

/* ---------- Codon translation ---------- */
const AA = 'FFLLSSSSYY**CC*WLLLLPPPPHHQQRRRRIIIMTTTTNNKKSSRRVVVVAAAADDEEGGGG';
const B = 'TCAG';
const NAME: Record<string, string> = { A: 'Ala', R: 'Arg', N: 'Asn', D: 'Asp', C: 'Cys', Q: 'Gln', E: 'Glu', G: 'Gly', H: 'His', I: 'Ile', L: 'Leu', K: 'Lys', M: 'Met', F: 'Phe', P: 'Pro', S: 'Ser', T: 'Thr', W: 'Trp', Y: 'Tyr', V: 'Val', '*': 'Stop' };

export function CodonSim() {
  const [dna, setDna] = useState('ATGGCCTTTAAATGA');
  const start = dna.indexOf('ATG');
  const codons: { c: string; aa: string }[] = [];
  if (start >= 0) {
    for (let i = start; i + 3 <= dna.length; i += 3) {
      const c = dna.slice(i, i + 3);
      const aa = AA[16 * B.indexOf(c[0]) + 4 * B.indexOf(c[1]) + B.indexOf(c[2])];
      codons.push({ c, aa });
      if (aa === '*') break;
    }
  }
  return (
    <div>
      <label className="field">DNA coding strand (A, T, G, C only)
        <input value={dna} onChange={(e) => setDna(e.target.value.toUpperCase().replace(/[^ATGC]/g, '').slice(0, 120))} autoCapitalize="characters" spellCheck={false} />
      </label>
      <p className="muted">mRNA</p>
      <p className="mono">{dna.replace(/T/g, 'U') || '-'}</p>
      <p className="muted">Codons from the first AUG</p>
      {start < 0 ? <p className="panel">No ATG start codon found yet.</p> : (
        <div className="codons">
          {codons.map((x, i) => <span key={i} className={`cod${x.aa === '*' ? ' stop' : ''}`}>{x.c.replace(/T/g, 'U')} = {NAME[x.aa]}</span>)}
        </div>
      )}
    </div>
  );
}

/* ---------- Punnett square ---------- */
const GENO = ['AA', 'Aa', 'aa'];
export function PunnettSim() {
  const [p1, setP1] = useState('Aa');
  const [p2, setP2] = useState('Aa');
  const cell = (a: string, b: string) => (a === b ? a + b : 'Aa');
  const cells = [0, 1].flatMap((i) => [0, 1].map((j) => cell(p1[i], p2[j])));
  const n = (g: string) => cells.filter((c) => c === g).length;
  const dom = n('AA') + n('Aa');
  const pick = (set: (s: string) => void) => (e: ChangeEvent<HTMLSelectElement>) => set(GENO.includes(e.target.value) ? e.target.value : 'Aa');
  return (
    <div>
      <div className="g2">
        <label className="field">Parent 1<select value={p1} onChange={pick(setP1)}>{GENO.map((g) => <option key={g}>{g}</option>)}</select></label>
        <label className="field">Parent 2<select value={p2} onChange={pick(setP2)}>{GENO.map((g) => <option key={g}>{g}</option>)}</select></label>
      </div>
      <div className="pun">
        <div />{[0, 1].map((j) => <div key={j}><b>{p2[j]}</b></div>)}
        {[0, 1].map((i) => [<div key={'h' + i}><b>{p1[i]}</b></div>, ...[0, 1].map((j) => <div key={i + '' + j}>{cell(p1[i], p2[j])}</div>)])}
      </div>
      <p className="panel">Genotypes: AA {n('AA')} : Aa {n('Aa')} : aa {n('aa')}<br />Phenotypes: dominant {dom} : recessive {4 - dom}</p>
    </div>
  );
}

/* ---------- Diagnostic test 2x2 ---------- */
const int = (s: string) => { const n = parseInt(s, 10); return Number.isFinite(n) && n >= 0 ? n : 0; };
const pc = (a: number, b: number) => (b > 0 ? ((a / b) * 100).toFixed(1) + '%' : '-');
export function DiagnosticSim() {
  const [t, setT] = useState({ tp: '90', fp: '20', fn: '10', tn: '180' });
  const on = (k: keyof typeof t) => (e: ChangeEvent<HTMLInputElement>) => setT((p) => ({ ...p, [k]: e.target.value.replace(/\D/g, '').slice(0, 6) }));
  const [tp, fp, fn, tn] = [int(t.tp), int(t.fp), int(t.fn), int(t.tn)];
  return (
    <div>
      <div className="g2">
        {([['tp', 'True positive'], ['fp', 'False positive'], ['fn', 'False negative'], ['tn', 'True negative']] as const).map(([k, l]) => (
          <label key={k} className="field">{l}<input inputMode="numeric" value={t[k]} onChange={on(k)} /></label>
        ))}
      </div>
      <table className="tbl"><tbody>
        <tr><td>Sensitivity</td><td><b>{pc(tp, tp + fn)}</b></td></tr>
        <tr><td>Specificity</td><td><b>{pc(tn, tn + fp)}</b></td></tr>
        <tr><td>PPV</td><td><b>{pc(tp, tp + fp)}</b></td></tr>
        <tr><td>NPV</td><td><b>{pc(tn, tn + fn)}</b></td></tr>
        <tr><td>Accuracy</td><td><b>{pc(tp + tn, tp + fp + fn + tn)}</b></td></tr>
      </tbody></table>
      <p className="muted">PPV and NPV change with disease prevalence. Sensitivity and specificity do not.</p>
    </div>
  );
}

/* ---------- Action potential ---------- */
export function ActionPotentialSim() {
  const [s, setS] = useState(10);
  const mv = -70 + s;
  const fires = mv >= -55;
  return (
    <div>
      <label className="field">Stimulus: +{s} mV above resting
        <input type="range" min={0} max={40} value={s} onChange={(e) => setS(Math.min(40, Math.max(0, Number(e.target.value) || 0)))} />
      </label>
      <p className="muted">Membrane potential: {mv} mV (threshold -55 mV)</p>
      <progress max={130} value={mv + 90} aria-label="Membrane potential" />
      <p className="panel">{fires
        ? 'Threshold reached. Na+ channels open, the neuron fires an all-or-none action potential (peak about +30 mV), then K+ channels repolarise it.'
        : 'Below threshold. Only a small graded change: no action potential fires.'}</p>
    </div>
  );
}
