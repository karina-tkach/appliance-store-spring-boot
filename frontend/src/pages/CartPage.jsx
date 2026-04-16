import React from "react";
import {Link} from "react-router-dom";
import {Frown, Minus, Plus, X} from "lucide-react";
import api from "../api/api.js";
import {useCart} from "../contexts/CartContext.jsx";
import ShipmentForm from "../components/ShipmentForm.jsx";
import LoadingPage from "./LoadingPage.jsx";
import {useTranslation} from "react-i18next";

export default function CartPage() {
    const { cart, refreshCart } = useCart();
    const {t} = useTranslation();


    if(!cart) return <LoadingPage/>;
    if (cart.cartRowSet.length === 0)
        return (
    <div className="flex items-center mx-20">
        <div className="w-full p-6 space-y-4 my-5">
            <h1 className="text-4xl text-[#1e2c75] font-extrabold">{t("userCart.title")}</h1>
            <div
                className="max-w-xl mx-auto bg-red-100 shadow-md rounded-2xl p-20 my-20 text-center border border-gray-200">
                <Frown className="w-20 h-20 text-red-400 mb-6 mx-auto"/>
                <h2 className="text-3xl font-bold text-gray-700 mb-2">
                    {t("userCart.empty")}
                </h2>
                <p className="text-gray-500 text-lg flex flex-col items-center gap-5">
                    {t("userCart.text")}
                    <Link className="bg-[#1e2c75] text-white py-3 px-6 rounded-lg hover:bg-blue-800 transition"  to="/appliances">{t("userCart.button")}</Link>
                </p>
            </div>
        </div>
    </div>);

    const updateQuantity = async (applianceId, quantity) => {
        if (quantity < 1) return;

        try {
            await api.patch(`/cart/items/${applianceId}?quantity=${quantity}`);
        }
        catch (err) {
            alert(err.response.data.message);
            await refreshCart();
        }
        await refreshCart();
    };

    const removeItem = async (applianceId) => {
        await api.delete(`/cart/items/${applianceId}`);
        await refreshCart();
    };

    return (
        <div className="flex items-start mx-20">
        <div className="w-[60%] p-6 space-y-4 my-5">
            <h1 className="text-4xl text-[#1e2c75] font-extrabold">{t("userCart.title")}</h1>

            {cart.cartRowSet.map(row => (
                <Link key={row.id} to={`/appliances/${row.applianceId}`} className="flex items-center justify-between p-4 border border-blue-900 rounded-lg
                               cursor-pointer hover:bg-gray-200">
                    <div className="flex items-center justify-between gap-5">
                        {row.applianceImage && (
                        <img
                            src={`${row.applianceImage}`}
                            alt={row.applianceName}
                            className="max-h-25 object-cover rounded-xl shadow-md border border-blue-900"
                        />
                    )}
                    <div className="flex flex-col text-2xl">
                        <span className="font-semibold text-wrap wrap-break-word">{row.applianceName}</span>
                        <span className="text-lg text-gray-500">
                            ₴{row.price}
                        </span>
                    </div>
                    </div>

                    <div className="flex items-center justify-between gap-7 text-lg">
                    <div
                        className="flex items-center gap-2"
                        onClick={e => {
                            e.preventDefault();
                            e.stopPropagation();}}
                    >
                        <button
                            onClick={() =>
                                updateQuantity(row.applianceId, row.quantity - 1)
                            }
                            disabled={row.quantity === 1}
                        className="cursor-pointer disabled:cursor-default hover:bg-gray-300 rounded-xl disabled:text-red-600">
                            <Minus />
                        </button>

                        <input
                            type="number"
                            min={1}
                            value={row.quantity}
                            onChange={e =>
                                updateQuantity(
                                    row.applianceId,
                                    Number(e.target.value)
                                )}
                            onBlur={e =>
                                updateQuantity(
                                    row.applianceId,
                                    Number(e.target.value)
                                )
                            }
                            onKeyDown={e => {
                                if (e.key === "Enter") {
                                    updateQuantity(
                                        row.applianceId,
                                        Number(e.target.value)
                                    );
                                }
                            }}
                            className="w-14 text-center border rounded"
                        />

                        <button
                            onClick={() =>
                                updateQuantity(row.applianceId, row.quantity + 1)
                            }
                            disabled={row.quantity === row.quantityAvailable}
                            className="cursor-pointer disabled:cursor-default hover:bg-gray-300 rounded-xl disabled:text-red-600">
                            <Plus />
                        </button>
                    </div>

                    <div className="font-semibold">
                        ₴{row.totalAmount}
                    </div>

                    <button
                        onClick={(e) => {
                            e.preventDefault();
                            e.stopPropagation();
                            removeItem(row.applianceId);
                        }}
                        className="bg-red-600 p-1 rounded-lg text-white cursor-pointer hover:bg-red-700"
                    >
                        <X />
                    </button>
                    </div>
                </Link>
            ))}

            <div className="text-right text-2xl font-bold pt-4">
                {t("order.total")}:  ₴{cart.totalCartAmount}
            </div>
        </div>
        <div className="w-[40%]">
        <ShipmentForm/>
        </div>
        </div>

    );
}
