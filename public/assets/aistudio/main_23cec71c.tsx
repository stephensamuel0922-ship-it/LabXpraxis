import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import '@fontsource-variable/inter'; // self-hosted: no third-party request, works offline
import './index.css';
import App from './App';
import { ErrorBoundary } from './components/ui';
import { ProgressProvider } from './hooks/useProgress';

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <ErrorBoundary>
      <BrowserRouter>
        <ProgressProvider>
          <App />
        </ProgressProvider>
      </BrowserRouter>
    </ErrorBoundary>
  </React.StrictMode>,
);
