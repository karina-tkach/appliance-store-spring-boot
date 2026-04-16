import api, {setAccessToken, clearAccessToken} from "./api.js";
import {jwtDecode} from "jwt-decode";

export const decodeUser = token => {
    const decoded = jwtDecode(token);
    return {
        email: decoded.sub,
        name: decoded.name,
        role: decoded.role
    };
};


export const login = async (data) => {
    const res = await api.post("/auth/login", data);
    setAccessToken(res.data.accessToken);
    return decodeUser(res.data.accessToken);
};

export const register = async data => {
    const res = await api.post("/auth/register", data);
    setAccessToken(res.data.accessToken);
    return decodeUser(res.data.accessToken);
};

export const logout = async () => {
    await api.post("/auth/logout");
    clearAccessToken();
};
