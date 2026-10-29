import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import './home-source.css'
import './home-react-overrides.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
