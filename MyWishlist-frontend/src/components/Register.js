import React, { useState } from 'react';
import axios from 'axios';
import './AuthForm.css'; // Hum iske liye ek common CSS file banayenge

const API_URL = 'http://localhost:8080/api/auth';

function Register() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [message, setMessage] = useState(''); // Success ya error message dikhane ke liye

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            // Register API ko call karein
            const payload = { username, password };
            const response = await axios.post(`${API_URL}/register`, payload);

            // Success message set karein
            setMessage(response.data); 
            setUsername('');
            setPassword('');
        } catch (error) {
            // Error message set karein
            if (error.response) {
                setMessage(error.response.data);
            } else {
                setMessage('Error: Could not connect to server');
            }
        }
    };

    return (
        <div className="auth-container">
            <form className="auth-form" onSubmit={handleSubmit}>
                <h2>Register</h2>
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
                <button type="submit">Register</button>

                {/* Message display karein */}
                {message && <p className="message">{message}</p>}
            </form>
        </div>
    );
}

export default Register;