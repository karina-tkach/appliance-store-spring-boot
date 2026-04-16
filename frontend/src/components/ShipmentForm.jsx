import React, { useEffect, useState } from "react";
import api from "../api/api.js";
import {useNavigate} from "react-router-dom";
import { useForm } from "react-hook-form";
import {useCart} from "../contexts/CartContext.jsx";
import LoadingPage from "../pages/LoadingPage.jsx";
import {useTranslation} from "react-i18next";


export default function ShipmentForm() {
    const [paymentMethod, setPaymentMethod] = useState("CASH_BY_DELIVERY");
    const [loading, setLoading] = useState(true);
    const [readonly, setReadonly] = useState(false);
    const [hasShipment, setHasShipment] = useState(false);
    const [serverError, setServerError] = useState('');
    const [orderError, setOrderError] = useState('');
    const navigate = useNavigate();
    const {refreshCart} = useCart();
    const [isCheckoutLoading, setIsCheckoutLoading] = useState(false);
    const {t} = useTranslation();

    const {
        register,
        handleSubmit,
        reset,
        formState: { errors }
    } = useForm({
        defaultValues: {
            firstName: "",
            lastName: "",
            phoneNumber: "",
            city: "",
            postalCode: "",
            address: ""
        }
    });

    useEffect(() => {
        const fetchShipmentDetails = async () => {
            try {
                const response = await api.get("/shipment-details");
                reset(response.data);
                setReadonly(true);
                setHasShipment(true);
            } catch {
                return null;
            }
            finally {
                setLoading(false);
            }
        };

        fetchShipmentDetails();
    }, [reset]);


    const saveShipment = async (data) => {
        setServerError('');
        try {
            await api.post("/shipment-details", data);
            setReadonly(true);
            setHasShipment(true);
        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            if (status === 400) {
                setServerError(message);
            } else {
                navigate('/error', {
                    state: {
                        message: message,
                        code: status
                    }
                });
            }
        }
    };

    const handleOrder = async () => {
        try {
            setIsCheckoutLoading(true);
            if (paymentMethod === "CASH_BY_DELIVERY") {
                await api.post("/orders");
                navigate("/success");
            }
            else {
                const response = await api.post("/orders/online");
                const data = response.data;
                const { checkoutLink } = data;

                if (!checkoutLink || typeof checkoutLink !== "string") {
                    throw new Error("Invalid or missing checkout link from server.");
                }
                window.location.href = checkoutLink;
            }
        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            if (status === 400 || status === 404) {
                setOrderError(message);
            } else {
                navigate('/error', {
                    state: {
                        message: message,
                        code: status
                    }
                });
            }
        }
        finally {
            setIsCheckoutLoading(false);
            await refreshCart();
        }
    };

    const validationRules = {
        firstName: {
            required: t("shipment.validation.firstNameRequired"),
            minLength: {
                value: 2,
                message: t("shipment.validation.min2")
            },
            maxLength: {
                value: 30,
                message: t("shipment.validation.max30")
            },
            pattern: {
                value: /^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]+(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$/,
                message: t("shipment.validation.invalidFirstName")
            }
        },
        lastName: {
            required: t("shipment.validation.lastNameRequired"),
            minLength: { value: 2, message: t("shipment.validation.min2") },
            maxLength: { value: 30, message: t("shipment.validation.max30") },
            pattern: {
                value: /^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]+(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$/,
                message: t("shipment.validation.invalidLastName")
            }
        },
        phoneNumber: {
            required: t("shipment.validation.phoneRequired"),
            pattern: {
                value: /^(?:\+380|380|0)\d{9}$/,
                message: t("shipment.validation.invalidPhone")
            }
        },
        city: {
            required: t("shipment.validation.cityRequired")
        },
        postalCode: {
            required: t("shipment.validation.postalRequired"),
            pattern: {
                value: /^\d{5}$/,
                message: t("shipment.validation.postalPattern")
            }
        },
        address: {
            required: t("shipment.validation.addressRequired")
        }
    };



    if (loading) {
        return (
            <div className="flex justify-center py-10 text-gray-500">
                {t("shipment.loading")}
            </div>
        );
    }

    if (isCheckoutLoading) {
        return <LoadingPage/>;
    }

    return (
        <form
            onSubmit={handleSubmit(handleOrder)}
            className="max-w-xl my-10 mx-auto bg-white rounded-2xl shadow p-6 space-y-6"
        >
            <h3 className="text-2xl font-extrabold text-[#1e2c75]">
                {t("shipment.title")}
            </h3>

            {serverError && (
                <div className="text-red-700 bg-red-100 border border-red-300 rounded p-3 text-sm">
                    {serverError}
                </div>
            )}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {[
                    ["firstName", t("shipment.firstName")],
                    ["lastName", t("shipment.lastName")],
                    ["phoneNumber", t("shipment.phone")],
                    ["city", t("shipment.city")],
                    ["postalCode", t("shipment.postalCode")]
                ].map(([name, label]) => (
                    <div key={name}>
                        <label className="text-sm text-gray-600">{label}</label>
                        <input
                            disabled={readonly}
                            {...register(name, validationRules[name])}
                            className={`w-full border rounded-lg px-3 py-2 focus:outline-none focus:ring-2
                ${readonly
                                ? "bg-gray-100 text-gray-500"
                                : "focus:ring-blue-500"
                            }`}
                        />
                        {errors[name] && (
                            <p className="text-red-600 text-xs mt-1">
                                {errors[name].message}
                            </p>
                        )}
                    </div>
                ))}
            </div>

            <div>
                <label className="text-sm text-gray-600">{t("shipment.address")}</label>
                <input
                    disabled={readonly}
                    {...register("address", validationRules.address)}
                    className={`w-full border rounded-lg px-3 py-2 focus:outline-none focus:ring-2
            ${readonly
                        ? "bg-gray-100 text-gray-500"
                        : "focus:ring-blue-500"
                    }`}
                />
                {errors.address && (
                    <p className="text-red-600 text-xs mt-1">
                        {errors.address.message}
                    </p>
                )}
            </div>

            <div className="flex gap-3">
                {!hasShipment && (
                    <button
                        type="button"
                        onClick={handleSubmit(data => saveShipment(data))}
                        className="px-4 cursor-pointer py-2 rounded-lg bg-blue-600 text-white hover:bg-blue-700 transition"
                    >
                        {t("shipment.save")}
                    </button>
                )}

                {hasShipment && (
                    <button
                        type="button"
                        onClick={() =>
                            readonly
                                ? setReadonly(false)
                                : handleSubmit(data => saveShipment(data))()
                        }
                        className={`px-4 py-2 cursor-pointer rounded-lg transition ${readonly
                            ? "bg-gray-200 text-gray-700 hover:bg-gray-300"
                            : "bg-blue-600 text-white hover:bg-blue-700"
                        }`}
                    >
                        {readonly ? t("shipment.change") : t("shipment.save")}
                    </button>
                )}
            </div>

            <div className="border-t pt-4 space-y-4">
                <div>
                    <label className="text-sm text-gray-600">{t("shipment.paymentMethod")}</label>
                    <select
                        value={paymentMethod}
                        onChange={e => setPaymentMethod(e.target.value)}
                        className="w-full border rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500"
                    >
                        <option value="CASH_BY_DELIVERY">{t("shipment.cash")}</option>
                        <option value="ONLINE">{t("shipment.online")}</option>
                    </select>
                </div>

                {orderError && (
                    <div className="text-red-700 bg-red-100 border border-red-300 rounded p-3 text-sm">
                        {orderError}
                    </div>
                )}

                <button
                    type="submit"
                    className="w-full cursor-pointer py-3 rounded-xl bg-green-600 text-white text-lg font-medium hover:bg-green-700 transition"
                >
                    {t("shipment.order")}
                </button>
            </div>
        </form>
    );
}
