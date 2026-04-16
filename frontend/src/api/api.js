import axios from "axios";

const API_BASE_URL = '/api';
export const ACCESS_TOKEN_KEY = "accessToken";

export const setAccessToken = token => {
    localStorage.setItem(ACCESS_TOKEN_KEY, token);
};

export const getAccessToken = () => {
    return localStorage.getItem(ACCESS_TOKEN_KEY);
};

export const clearAccessToken = () => {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
};

const api = axios.create({
    baseURL: API_BASE_URL,
    withCredentials: true,
});

api.interceptors.request.use((config) => {
        const token = getAccessToken();
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error));

api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config;

        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true;

            if (originalRequest.url.includes("/auth/login") || originalRequest.url.includes("/auth/register") || originalRequest.url.includes("/auth/refresh")) {
                return Promise.reject(error);
            }

            try {
                const res = await api.post("/auth/refresh");
                const newToken = res.data.accessToken;

                setAccessToken(newToken);
                originalRequest.headers.Authorization = `Bearer ${newToken}`;

                return api(originalRequest);
            } catch {
                await api.post("/auth/logout");
                clearAccessToken();
                window.location.href = '/login';
                return Promise.reject(error);
            }
        }

        return Promise.reject(error);
    }
);

export default api;
