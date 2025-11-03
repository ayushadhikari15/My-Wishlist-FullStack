import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './AuthForm.css';

const API_URL = 'http://localhost:8080/api/auth';

function Login() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [message, setMessage] = useState('');
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        try {
            // Step 1: Login API ko call karein
            const payload = { username, password };
            const response = await axios.post(`${API_URL}/login`, payload);
            
            // Step 2: Response se token nikaalein (response.data.token)
            const token = response.data.token;

            // Step 3: Token ko browser ki localStorage mein save karein
            localStorage.setItem('token', token); 
            
            // Step 4: Login ke baad user ko home page (wishlist) par bhej dein
            navigate('/');
            // window.location.reload(); // Reload hata diya gaya hai

        } catch (error) {
            // Agar backend se 401 error aaya
            setMessage('Invalid username or password');
        }
    };

    return (
        <div className="auth-container">
            <form className="auth-form" onSubmit={handleSubmit}>
                <h2>Login</h2>
                <div className="form-group">
                    <label htmlFor="username">Username</label>
                    <input
                        type="text"
                        id="username"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        required
                    />
                </div>
                <div className="form-group">
                    <label htmlFor="password">Password</label>
                    <input
                        type="password"
                        id="password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                    />
                </div>
                <button type="submit">Login</button>
                
                {message && <p className="message">{message}</p>}
            </form>
        </div>
    );
}

export default Login;