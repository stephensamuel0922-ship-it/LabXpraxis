import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { experiments, qaFor } from '../data/experiments';
import QAList from '../components/QAList';
import { simulations } from '../simulations';
import { useProgress } from '../hooks/useProgress';
import { SafeImg } from '../components/ui';
import type { Experiment } from '../types';

const TABS = ['Aim', 'Principle', 'Procedure', 'Interactive Simulation', 'Quiz', 'Q&A'] as const;
type Tab = (typeof TABS)[number];

function Stepper({ steps }: { steps: string[] }) {
  const [i, setI] = useState(0);
  if (!steps.length) return <p className="muted">No procedure steps yet.</p>;
  return (
    <div>
      <p className="muted">Step {i + 1} of {steps.length}</p>
      <progress max={steps.length} value={i + 1} aria-label="Simulation progress" />
      <div className="panel">{steps[i]}</div>
      <div className="row">
        <button className="btn btn-ghost" disabled={i === 0} onClick={() => setI(i - 1)}>Back</button>
        <button className="btn" disabled={i === steps.length - 1} onClick={() => setI(i + 1)}>Next step</button>
      </div>
    </div>
  );
}

function Quiz({ exp }: { exp: Experiment }) {
  const { markDone } = useProgress();
  const [ans, setAns] = useState<(number | null)[]>(() => exp.quiz.map(() => null));
  const answered = ans.length > 0 && ans.every((a) => a !== null);
  const score = ans.filter((a, i) => a === exp.quiz[i].answer).length;
  const pass = answered && score / exp.quiz.length >= 0.7;
  useEffect(() => { if (pass) markDone(exp.id); }, [pass, markDone, exp.id]);
  if (!exp.quiz.length) return <p className="muted">No quiz for this practical yet.</p>;
  return (
    <div>
      {exp.quiz.map((qq, qi) => (
        <fieldset key={qi} className="quiz">
          <legend>{qi + 1}. {qq.q}</legend>
          {qq.options.map((o, oi) => {
            const picked = ans[qi] !== null;
            const cls = picked ? (oi === qq.answer ? ' ok' : ans[qi] === oi ? ' bad' : '') : '';
            return <button key={oi} className={`opt${cls}`} disabled={picked}
              onClick={() => setAns((a) => a.map((v, k) => (k === qi ? oi : v)))}>{o}</button>;
          })}
        </fieldset>
      ))}
      {answered && <p className="panel">Score: {score} / {exp.quiz.length}{pass ? '. Lab marked complete.' : '. Review the procedure and try again.'}</p>}
      {answered && <button className="btn btn-ghost" onClick={() => setAns(exp.quiz.map(() => null))}>Retry quiz</button>}
    </div>
  );
}

export default function ExperimentView() {
  const { id } = useParams();
  const exp = experiments.find((e) => e.id === id);
  const [tab, setTab] = useState<Tab>('Aim');
  const { done, toggle } = useProgress();
  if (!exp) return <div className="page"><p>Experiment not found.</p><Link to="/">Back to labs</Link></div>;
  const Sim = simulations[exp.id];
  const isDone = done.has(exp.id);

  return (
    <div className="page">
      <Link to="/" className="back">← All labs</Link>
      <div className="eyebrow">{exp.category} · {exp.level} · {exp.minutes} min</div>
      <h1 className="h1">{exp.title}</h1>
      <div className="tabs" role="tablist">
        {TABS.map((t) => <button key={t} role="tab" aria-selected={tab === t} className={`tab${tab === t ? ' on' : ''}`} onClick={() => setTab(t)}>{t}</button>)}
      </div>
      <section className="tabpanel" role="tabpanel">
        {tab === 'Aim' && (<>{exp.image && <SafeImg className="hero" src={exp.image} alt={exp.title} />}<p>{exp.aim || 'Aim coming soon.'}</p></>)}
        {tab === 'Principle' && <p>{exp.principle || 'Principle coming soon.'}</p>}
        {tab === 'Procedure' && <ol className="steps">{exp.procedure.map((s, i) => <li key={i}>{s}</li>)}</ol>}
        {tab === 'Interactive Simulation' && (Sim ? <Sim /> : <Stepper steps={exp.procedure} />)}
        {tab === 'Quiz' && <Quiz key={exp.id} exp={exp} />}
        {tab === 'Q&A' && <QAList items={qaFor(exp)} />}
      </section>
      <button className={`btn${isDone ? ' btn-ghost' : ''}`} onClick={() => toggle(exp.id)}>
        {isDone ? 'Completed ✓ (tap to undo)' : 'Mark as complete'}
      </button>
    </div>
  );
}
