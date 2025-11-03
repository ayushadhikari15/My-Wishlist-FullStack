import React from 'react';
import ReactDOM from 'react-dom/client';
// BrowserRouter ko import karein
import { BrowserRouter } from 'react-router-dom'; 
import './index.css';
import App from './App';

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <React.StrictMode>
    {/* Apne App ko <BrowserRouter> ke andar wrap karein */}
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </React.StrictMode>
);