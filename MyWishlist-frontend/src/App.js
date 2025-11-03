import React from 'react';
import { Routes, Route, Link } from 'react-router-dom';
import './App.css'; 

import Wishlist from './components/Wishlist';
import Register from './components/Register';
import Login from './components/Login'; // Naya import

function App() {
  return (
    <div className="App">
      <h1>My Wishlist</h1>

      <nav>
        <Link to="/">Home</Link> | <Link to="/login">Login</Link> | <Link to="/register">Register</Link>
      </nav>

      <Routes>
        <Route path="/" element={<Wishlist />} />
        <Route path="/register" element={<Register />} />
        <Route path="/login" element={<Login />} /> {/* Naya route */}
      </Routes>
    </div>
  );
}

export default App;