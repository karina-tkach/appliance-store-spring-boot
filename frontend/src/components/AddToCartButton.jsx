import {ShoppingCart, PackageCheck} from "lucide-react";
import React, {useState} from "react";
import {useAuth} from "../contexts/AuthContext.jsx";
import {useNavigate} from "react-router-dom";
import api from "../api/api.js";
import {useCart} from "../contexts/CartContext.jsx";
import {useTranslation} from "react-i18next";

export default function AddToCartButton ({text = null, appliance}) {
    const {user} = useAuth();
    const { cart, refreshCart } = useCart();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const { t } = useTranslation();

    const inCart = cart?.cartRowSet?.some(row => row.applianceId === appliance.id) ?? false;

    const handleClick = async (e) => {
        e.preventDefault();
        e.stopPropagation();

        if (!user) {
            navigate("/login");
            return;
        }

        if (loading) return;

        try {
            setLoading(true);

            if (inCart) {
                await api.delete(`/cart/items/${appliance.id}`);
            } else {
                await api.post(`/cart/items/${appliance.id}`);
            }
            await refreshCart();
        } finally {
            setLoading(false);
        }
    };

    return (
        <button
            onClick={handleClick}
            disabled={loading || appliance.quantityAvailable === 0}
            className={`relative z-50 flex text-lg items-center justify-between gap-3 cursor-pointer
                py-2 px-3 rounded-md text-white transition disabled:bg-gray-600 disabled:cursor-default
                ${inCart ? "bg-green-600 hover:bg-green-600/80"
                : "bg-[#1e2c75] hover:bg-[#1e2c75]/80"}`}
        >

            {inCart ? (
                <> {text && <span>{t("addedToCart")}</span>}
                <PackageCheck className="w-8 h-8" />
                </>
            ) : (
                <>
                {text && <span>{text}</span>}
                <ShoppingCart className="w-8 h-8" />
                </>
            )}
        </button>
    );
}