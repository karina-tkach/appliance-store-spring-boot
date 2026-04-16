import React, { createContext, useContext, useEffect, useState } from "react";
import { useAuth } from "./AuthContext.jsx";
import api from "../api/api.js";

const CartContext = createContext();

export const CartProvider = ({ children }) => {
    const { user } = useAuth();
    const [cart, setCart] = useState(null);

    useEffect(() => {
        if (!user) return;

        const fetchCart = async () => {
            try {
                const response = await api.get("/cart");
                setCart(response.data || null);
            } catch (err) {
                console.error(err);
                setCart(null);
            }
        };

        fetchCart();
    }, [user]);

    const refreshCart = async () => {
        if (!user) return;
        try {
            const response = await api.get("/cart");
            setCart(response.data || null);
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <CartContext.Provider value={{ cart, setCart, refreshCart }}>
            {children}
        </CartContext.Provider>
    );
};

export const useCart = () => useContext(CartContext);
