import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { APP } from '../config';

export type LegalKey = 'about' | 'foundation' | 'privacy' | 'terms' | 'contact';

const PAGES: Record<LegalKey, { title: string; body: ReactNode }> = {
  about: {
    title: `About ${APP.name}`,
    body: (<>
      <p>{APP.name} is an offline-first virtual laboratory for Medical Laboratory Science students, created by {APP.founder}.</p>
      <p>Our mission is simple: put core practicals in hematology, microbiology, parasitology, chemistry and histopathology on any phone, so learning continues after a single download, with no data bundle needed.</p>
    </>),
  },
  foundation: {
    title: 'Foundation story',
    body: (<>
      <p>In South Sudan, many MLS students train with few working laboratories, limited equipment and unreliable internet. Practical learning is often delayed or missed.</p>
      <p>{APP.name} began as a response to that gap: a way to rehearse procedures, understand principles and test knowledge before and alongside supervised bench work, on low-cost phones, entirely offline.</p>
    </>),
  },
  privacy: {
    title: 'Privacy',
    body: (<>
      <p>{APP.name} works 100% offline after the first load and collects zero data.</p>
      <p>There are no accounts, no analytics, no tracking, no cookies, no ads and no third-party scripts or fonts.</p>
      <p>The only thing stored is which labs you have completed, in your browser's localStorage on your own device. Clear your browser's site data to remove it.</p>
      <p>When you first download the app, the hosting provider may keep standard technical server logs. {APP.name} does not receive or use them.</p>
    </>),
  },
  terms: {
    title: 'Terms of use',
    body: (<>
      <p>{APP.name} is for educational use only. It is not a replacement for supervised laboratory training.</p>
      <p>Do not use it for clinical diagnosis or patient-care decisions. Always follow your institution's safety rules and your supervisor's instructions.</p>
      <p>Content is provided as is and may be updated at any time.</p>
    </>),
  },
  contact: {
    title: 'Contact',
    body: (<>
      <p>Email: <a href={`mailto:${APP.email}`}>{APP.email}</a></p>
      <p>{APP.founder}<br />{APP.university}, Juba, South Sudan</p>
    </>),
  },
};

export default function Legal({ page }: { page: LegalKey }) {
  const p = PAGES[page];
  return (
    <div className="page prose">
      <Link to="/" className="back">← All labs</Link>
      <h1 className="h1">{p.title}</h1>
      {p.body}
    </div>
  );
}
