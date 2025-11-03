import axios from 'axios';

// 1. Ek naya axios instance banayein
const apiClient = axios.create({
    baseURL: 'http://localhost:8080/api', // Saare requests ka base URL
});

// 2. Ek "Interceptor" banayein
// Yeh function har request ke bhejte waqt run hoga
apiClient.interceptors.request.use(
    (config) => {
        // 3. Token ko localStorage se padho
        const token = localStorage.getItem('token');

        // 4. Agar token hai, toh usse header mein add karo
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        // Request error hone par
        return Promise.reject(error);
    }
);

export default apiClient;