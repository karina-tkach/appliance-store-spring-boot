import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import Pagination from "../components/Pagination";
import {Frown} from "lucide-react";
import api from "../api/api.js";
import ManufacturerCard from "../components/ManufacturerCard.jsx";
import SearchBar from "../components/SearchBar.jsx";
import {useTranslation} from "react-i18next";

export default function ManufacturersPage()
{
    const [manufacturers, setManufacturers] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(9);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [searchQuery, setSearchQuery] = useState("");
    const {t} = useTranslation();

    const fetchManufacturers = async () => {
        let url = `/manufacturers?page=${page}&pageSize=${pageSize}&search=${encodeURIComponent(searchQuery)}`;

        try {
            const response = await api.get(url);
            const data = response.data;
            setManufacturers(data?.data || []);
            setTotalPages(data?.totalPages || 1);

        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            navigate('/error', {
                state: {
                    message: message,
                    code: status
                }
            });
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchManufacturers();
    }, [page, pageSize, navigate]);

    const handleSearch = () => {
        setPage(1);
        fetchManufacturers();
    };

    return (
        <div className="min-h-[82vh] bg-gradient-to-br from-blue-50 to-blue-100">
            <div className="max-w-7xl mx-auto p-6 scroll-target">
                <div className="text-center mb-10">
                    <p className="text-[#1e2c75] text-6xl font-extrabold my-2">{t("manufacturers")}</p>
                    <h2 className="text-3xl font-bold text-[#1e2c75B3] mb-5 scroll-target">{t("manufacturersText")}</h2>
                    <div className="flex justify-center">
                        <SearchBar
                            searchQuery={searchQuery}
                            setSearchQuery={setSearchQuery}
                            onSearch={handleSearch}
                            placeholder={t("searchByName")}
                        />
                    </div>
                </div>

                {loading && (
                        <div className="mx-20">
                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-6">
                                {Array.from({ length: pageSize }).map((_, i) => (
                                    <div className="animate-pulse bg-white rounded-xl h-30 shadow" key={i} />
                                ))}
                            </div>
                        </div>
                )}

                {!loading && manufacturers.length === 0 ? (
                    <div
                        className="max-w-xl mx-auto bg-red-100 shadow-md rounded-2xl p-20 my-20 text-center border border-gray-200">
                        <Frown className="w-20 h-20 text-red-400 mb-6 mx-auto"/>
                        <h2 className="text-3xl font-bold text-gray-700 mb-2">
                            {t("noManufacturers")}
                        </h2>
                        <p className="text-gray-500 text-lg">
                            {t("adjustSearch")}
                        </p>
                    </div>
                ) : (
                    !loading && (
                        <div className="mx-20">
                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-6">
                                {manufacturers.map((manufacturer) => (
                                    <ManufacturerCard key={manufacturer.id} manufacturer={manufacturer}/>
                                ))}
                            </div>

                            <Pagination
                                currentPage={page}
                                totalPages={totalPages}
                                setCurrentPage={setPage}
                                shouldScroll={shouldScroll}
                                setShouldScroll={setShouldScroll}
                            />
                        </div>
                    )
                )}
            </div>
        </div>
    );
}