import React, {useEffect, useState} from "react";
import {useNavigate, useParams} from "react-router-dom";
import {
    ArrowLeft
} from "lucide-react";
import api from "../api/api.js";
import AddToCartButton from "../components/AddToCartButton.jsx";
import {useTranslation} from "react-i18next";

export default function ApplianceDetailsPage() {
    const [appliance, setAppliance] = useState([]);
    const navigate = useNavigate();
    const {id} = useParams();
    const [showFullDescription, setShowFullDescription] = useState(false);
    const [loading, setLoading] = useState(false);
    const {t} = useTranslation();

    useEffect(() => {
        if (appliance?.name) {
            const targetSection = document.querySelector(".scroll-target");
            if (targetSection) {
                targetSection.scrollIntoView({behavior: "smooth"});
            }
        }
    }, [appliance]);

    useEffect(() => {
        const fetchAppliance = async () => {
            let url = `/appliances/${id}`;
            setLoading(true);
            try {
                const response = await api.get(url);
                const data = response.data;
                setAppliance(data || []);

            } catch (err) {
                const status = err.response?.status || 500;
                const message = err.response?.data?.message || t("errorText");
                navigate('/error', {
                    state: {
                        message: message,
                        code: status
                    }
                });
            }
            finally {
                setLoading(false);
            }
        };

        fetchAppliance();
    }, [id, navigate]);

    if (loading) {
        return (
            <div className="min-h-screen bg-gradient-to-b from-blue-50 to-blue-100 py-10 px-4">
                <div className="max-w-5xl mx-auto bg-white rounded-2xl shadow-lg overflow-hidden border border-blue-200 animate-pulse">
                    <div className="p-4">
                        <div className="w-10 h-10 rounded-full bg-gray-300"></div>
                    </div>

                    <div className="px-8 pb-10">
                        <div className="h-10 bg-gray-300 rounded mb-6 mx-auto w-1/2"></div>

                        <div className="flex gap-7">
                            <div className="w-[50%] h-90 bg-gray-300 rounded-xl shadow-md"></div>
                            <div className="w-[50%] space-y-4">
                                <div className="h-12 bg-gray-300 rounded w-1/2"></div>
                                <div className="h-12 bg-gray-300 rounded w-1/4"></div>

                                <div className="space-y-2 mt-5">
                                    <div className="h-6 bg-gray-300 rounded w-full"></div>
                                    <div className="h-6 bg-gray-300 rounded w-full"></div>
                                    <div className="h-6 bg-gray-300 rounded w-full"></div>
                                    <div className="h-6 bg-gray-300 rounded w-full"></div>
                                </div>
                            </div>
                        </div>

                        <div className="mx-10 mt-10 space-y-2">
                            <div className="h-8 bg-gray-300 rounded w-1/3"></div>
                            <div className="h-4 bg-gray-300 rounded w-full"></div>
                            <div className="h-4 bg-gray-300 rounded w-full"></div>
                            <div className="h-4 bg-gray-300 rounded w-5/6"></div>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gradient-to-b from-blue-50 to-blue-100 py-10 px-4 scroll-target">
            <div className="max-w-5xl mx-auto bg-white rounded-2xl shadow-lg overflow-hidden border border-blue-200">
                <div className="p-4">
                    <button
                        onClick={() => navigate(-1)}
                        className="w-10 h-10 rounded-full cursor-pointer bg-blue-100 text-blue-700 hover:bg-blue-200 transition flex items-center justify-center shadow"
                        title="Back"
                    >
                        <ArrowLeft className="w-5 h-5"/>
                    </button>
                </div>

                <div className="px-8 pb-10">
                    <h1 className="text-4xl text-center font-extrabold text-[#1e2c75] mb-6 font-serif leading-snug">
                        {appliance.name}
                    </h1>

                    <div className="flex items-center justify-between gap-7">
                    {appliance.imageUrl && (
                        <img
                            src={`${appliance.imageUrl}`}
                            alt={appliance.name}
                            className="w-[50%] max-h-90 object-cover rounded-xl shadow-md border"
                        />
                    )}
                        <div className="w-[50%]">
                            <div className="flex items-center justify-between gap-7">
                                <h1 className="text-5xl text-center font-extrabold text-[#1e2c75] font-serif leading-snug">
                                    ₴ {appliance.price}
                                </h1>
                                <AddToCartButton appliance ={appliance} text={t("addToCart")}/>
                            </div>
                            <div className="overflow-hidden rounded-lg border border-blue-900/40 shadow-sm m-5">
                                <table
                                    className="w-full table-fixed border-collapse bg-white text-left text-md text-gray-600">

                                    <colgroup>
                                        <col className="min-w-[30%]"/>
                                        <col className="min-w-[70%]"/>
                                    </colgroup>

                                    <thead className="bg-gray-50">
                                    <tr>
                                        <th colSpan="2"
                                            className="px-6 py-4 text-center text-lg font-bold uppercase tracking-wider text-gray-900 border-b border-gray-200">
                                            {t("shortSpecification")}
                                        </th>
                                    </tr>
                                    </thead>

                                    <tbody className="divide-y divide-gray-300 border-t border-gray-100">
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.category")}</th>
                                        <td className="px-5 py-2">{appliance.category}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.modelCode")}</th>
                                        <td className="px-5 py-2">{appliance.modelCode}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.manufacturer")}</th>
                                        <td className="px-5 py-2">{appliance.manufacturer?.name}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.powerType")}</th>
                                        <td className="px-5 py-2">{appliance.powerType}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.power")}</th>
                                        <td className="px-5 py-2">{appliance.power}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.characteristic")}</th>
                                        <td className="px-5 py-2">{appliance.characteristic}</td>
                                    </tr>
                                    <tr className="hover:bg-gray-50 divide-x divide-gray-300">
                                        <th className="px-5 py-2 font-medium text-gray-900">{t("appliance.quantity")}</th>
                                        <td className="px-5 py-2">{appliance.quantityAvailable}</td>
                                    </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <div className="mx-10">
                        <h1 className="text-3xl font-extrabold text-[#1e2c75] mb-5 leading-snug">
                            {t("appliance.description")}
                        </h1>
                        <div className="text-gray-700 text-lg">
                            <p>
                                {showFullDescription
                                    ? appliance.description
                                    : `${appliance.description?.slice(0, 150)}${appliance.description?.length > 150 ? "..." : ""}`}
                            </p>
                            {appliance.description?.length > 150 && (
                                <button
                                    onClick={() => setShowFullDescription(!showFullDescription)}
                                    className="text-blue-700 mt-1 underlinetext-sm"
                                >
                                    {showFullDescription ? t("showLess") : t("showMore")}
                                </button>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}