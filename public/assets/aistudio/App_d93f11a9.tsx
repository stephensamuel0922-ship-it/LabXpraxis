import { lazy, Suspense, useEffect } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { Footer, Header } from './components/Layout';
import { PageSkeleton } from './components/ui';
import Home from './pages/Home';

const ExperimentView = lazy(() => import('./pages/ExperimentView'));
const QAPage = lazy(() => import('./pages/QA'));
const Legal = lazy(() => import('./pages/Legal'));

export default function App() {
  const { pathname } = useLocation();
  // The scroller is #scroller (body itself never scrolls), so reset it on navigation
  useEffect(() => { document.getElementById('scroller')?.scrollTo(0, 0); }, [pathname]);
  return (
    <div id="scroller" className="app">
      <Header />
      <main>
        <Suspense fallback={<PageSkeleton />}>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/lab/:id" element={<ExperimentView />} />
            <Route path="/qa" element={<QAPage />} />
            <Route path="/about" element={<Legal page="about" />} />
            <Route path="/foundation" element={<Legal page="foundation" />} />
            <Route path="/privacy" element={<Legal page="privacy" />} />
            <Route path="/terms" element={<Legal page="terms" />} />
            <Route path="/contact" element={<Legal page="contact" />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Suspense>
      </main>
      <Footer />
    </div>
  );
}
